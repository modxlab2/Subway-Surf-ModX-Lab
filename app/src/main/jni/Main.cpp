// Main.cpp
#include "Includes.h"
#include "Includes/Logger.h"
#include "Includes/obfuscate.h"
#include "Includes/Utils.h"
#include "Includes/Strings.h"
#include "Includes/Macros.h"
#include "KittyMemory/MemoryPatch.h"
#include "AutoHook/AutoHook.h"

#include <chrono>
#include <atomic>
#include <cmath>
#include <cstdio>
#include <cstdarg>
#include <cstring>
#include <ctime>
#include <pthread.h>
#include <unistd.h>
#include <string>
#include <vector>
#include <android/log.h>

#include <signal.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <fcntl.h>
#include <dlfcn.h>
#include <unwind.h>

#include "Chams.h"
#include "SecurityGuard.hpp"

#define LIB OBFUSCATE("libil2cpp.so")
#define LOG_TAG "MODXLAB"

// ================================================================
//  BOOT STEP
// ================================================================
static std::atomic<int> g_BootStep{0};
static const char* bootStepName(int s) {
    static const char* names[] = {
        "0-constructor","1-logging","2-crash-handler","3-hack-thread",
        "4-lib-loaded","5-module-base","6-phase1","7-phase2a",
        "8-phase2b","9-phase2c","10-phase3","11-phase4",
        "12-phase7","13-render","14-complete"
    };
    return (s >= 0 && s < 15) ? names[s] : "?";
}

// ================================================================
//  FILE HANDLES
// ================================================================
static int               g_LogFd   = -1;
static int               g_CrashFd = -1;
static std::atomic<bool> g_LogReady{false};
static std::string       g_LogDir;
static std::string       g_PackageName;
static std::string       g_StartupFlagPath;
static std::string       g_SafeModePath;

// ================================================================
//  ASYNC-SAFE HELPERS
// ================================================================
static inline void safeWriteStr(int fd, const char* s) {
    if (fd < 0 || !s) return;
    size_t len = strlen(s);
    while (len > 0) {
        ssize_t n = write(fd, s, len);
        if (n <= 0) break;
        s += n; len -= (size_t)n;
    }
}

static void safeHexToStr(unsigned long val, char* buf, int bufsz) {
    if (bufsz < 4) { buf[0] = 0; return; }
    char tmp[20]; int n = 0;
    if (val == 0) tmp[n++] = '0';
    while (val > 0 && n < (int)sizeof(tmp)) {
        int d = val & 0xF;
        tmp[n++] = (char)(d < 10 ? '0' + d : 'a' + d - 10);
        val >>= 4;
    }
    int k = 0;
    if (k < bufsz - 3) { buf[k++] = '0'; buf[k++] = 'x'; }
    while (n > 0 && k < bufsz - 1) buf[k++] = tmp[--n];
    buf[k] = 0;
}

// ================================================================
//  LOGGER
// ================================================================
static void logWrite(const char* level, const char* fmt, ...) {
    char buf[1024];
    int pos = 0;
    time_t now = time(nullptr);
    struct tm tmv; localtime_r(&now, &tmv);
    pos += snprintf(buf + pos, sizeof(buf) - pos, "[%02d:%02d:%02d][%s][%lx] ",
                    tmv.tm_hour, tmv.tm_min, tmv.tm_sec, level,
                    (unsigned long)pthread_self());
    va_list ap; va_start(ap, fmt);
    pos += vsnprintf(buf + pos, sizeof(buf) - pos, fmt, ap);
    va_end(ap);
    if (pos < (int)sizeof(buf) - 1) { buf[pos++] = '\n'; buf[pos] = '\0'; }
    else { buf[sizeof(buf) - 2] = '\n'; buf[sizeof(buf) - 1] = '\0'; }
    __android_log_write(ANDROID_LOG_INFO, LOG_TAG, buf);
    if (g_LogReady.load() && g_LogFd >= 0) safeWriteStr(g_LogFd, buf);
}
#define LOGI(...) logWrite("I", __VA_ARGS__)
#define LOGW(...) logWrite("W", __VA_ARGS__)
#define LOGE(...) logWrite("E", __VA_ARGS__)

// ================================================================
//  PATH HELPERS
// ================================================================
static std::string getPackageName() {
    char buf[256] = {0};
    int fd = open("/proc/self/cmdline", O_RDONLY);
    if (fd >= 0) { ssize_t n = read(fd, buf, sizeof(buf) - 1); (void)n; close(fd); }
    std::string s(buf);
    size_t p = s.find('\0'); if (p != std::string::npos) s = s.substr(0, p);
    p = s.find(':'); if (p != std::string::npos) s = s.substr(0, p);
    return s;
}
static bool ensureDir(const std::string& p) {
    struct stat st;
    if (stat(p.c_str(), &st) == 0) return S_ISDIR(st.st_mode);
    return mkdir(p.c_str(), 0777) == 0;
}
static std::string findLogDir() {
    g_PackageName = getPackageName();
    std::vector<std::string> cands;
    if (!g_PackageName.empty()) {
        cands.push_back("/sdcard/Android/data/" + g_PackageName + "/files/ModXLab");
        cands.push_back("/storage/emulated/0/Android/data/" + g_PackageName + "/files/ModXLab");
    }
    cands.push_back("/sdcard/Documents/ModXLab");
    cands.push_back("/storage/emulated/0/Documents/ModXLab");
    for (const auto& c : cands) {
        if (!ensureDir(c)) continue;
        std::string test = c + "/.w";
        int fd = open(test.c_str(), O_WRONLY | O_CREAT | O_TRUNC, 0666);
        if (fd >= 0) { close(fd); unlink(test.c_str()); return c; }
    }
    return "";
}

// ================================================================
//  CRASH HANDLER
// ================================================================
struct SavedHandler { struct sigaction prev; bool has_prev; };
static SavedHandler g_Saved[5];
static const int g_SigList[5] = { SIGSEGV, SIGABRT, SIGBUS, SIGILL, SIGFPE };

static const char* sigName(int s) {
    switch (s) {
        case SIGSEGV: return "SIGSEGV";
        case SIGABRT: return "SIGABRT";
        case SIGBUS:  return "SIGBUS";
        case SIGILL:  return "SIGILL";
        case SIGFPE:  return "SIGFPE";
        default:      return "SIG-?-";
    }
}

static void crashHandler(int sig, siginfo_t* info, void* ctx) {
    for (int i = 0; i < 5; i++) signal(g_SigList[i], SIG_DFL);
    alarm(3);

    const char* hdr = "\n\n========================================\nNATIVE CRASH DETECTED\n========================================\n";
    safeWriteStr(g_CrashFd, hdr);
    safeWriteStr(g_LogFd,   hdr);

    char buf[256];
    safeWriteStr(g_CrashFd, "Signal  : "); safeWriteStr(g_CrashFd, sigName(sig)); safeWriteStr(g_CrashFd, "\n");
    safeWriteStr(g_LogFd,   "Signal  : "); safeWriteStr(g_LogFd,   sigName(sig)); safeWriteStr(g_LogFd,   "\n");
    safeWriteStr(g_CrashFd, "Step    : "); safeWriteStr(g_CrashFd, bootStepName(g_BootStep.load())); safeWriteStr(g_CrashFd, "\n");
    safeWriteStr(g_LogFd,   "Step    : "); safeWriteStr(g_LogFd,   bootStepName(g_BootStep.load())); safeWriteStr(g_LogFd,   "\n");

    if (info) {
        char hex[24]; safeHexToStr((unsigned long)info->si_addr, hex, sizeof(hex));
        safeWriteStr(g_CrashFd, "Fault   : "); safeWriteStr(g_CrashFd, hex); safeWriteStr(g_CrashFd, "\n");
        safeWriteStr(g_LogFd,   "Fault   : "); safeWriteStr(g_LogFd,   hex); safeWriteStr(g_LogFd,   "\n");
    }
    if (g_CrashFd >= 0) fsync(g_CrashFd);
    if (g_LogFd   >= 0) fsync(g_LogFd);

    {
        void* bt[64];
        struct State { void** cur; void** end; } st = { bt, bt + 64 };
        _Unwind_Backtrace([](struct _Unwind_Context* c, void* a) -> _Unwind_Reason_Code {
            auto* s = static_cast<State*>(a);
            uintptr_t pc = _Unwind_GetIP(c);
            if (pc) { if (s->cur == s->end) return _URC_END_OF_STACK; *(s->cur++) = (void*)pc; }
            return _URC_NO_REASON;
        }, &st);

        int cnt = (int)(st.cur - bt);
        safeWriteStr(g_CrashFd, "--- Backtrace ---\n");
        safeWriteStr(g_LogFd,   "--- Backtrace ---\n");
        for (int i = 0; i < cnt; i++) {
            Dl_info dl; int n = 0;
            if (dladdr(bt[i], &dl) && dl.dli_fname) {
                unsigned long off = (unsigned long)bt[i] - (unsigned long)dl.dli_fbase;
                char offHex[24]; safeHexToStr(off, offHex, sizeof(offHex));
                n = snprintf(buf, sizeof(buf), "  #%02d %s+%s\n", i, dl.dli_fname, offHex);
            } else {
                char hex[24]; safeHexToStr((unsigned long)bt[i], hex, sizeof(hex));
                n = snprintf(buf, sizeof(buf), "  #%02d %s\n", i, hex);
            }
            (void)n;
            safeWriteStr(g_CrashFd, buf);
            safeWriteStr(g_LogFd,   buf);
        }
        if (g_CrashFd >= 0) fsync(g_CrashFd);
        if (g_LogFd   >= 0) fsync(g_LogFd);
    }

    alarm(0);
    for (int i = 0; i < 5; i++) {
        if (g_SigList[i] == sig && g_Saved[i].has_prev) {
            struct sigaction& prev = g_Saved[i].prev;
            if (prev.sa_sigaction && prev.sa_sigaction != crashHandler) {
                prev.sa_sigaction(sig, info, ctx);
                return;
            } else if (prev.sa_handler && prev.sa_handler != SIG_DFL && prev.sa_handler != SIG_IGN) {
                prev.sa_handler(sig);
                return;
            }
        }
    }
    raise(sig);
}

static void installCrashHandler() {
    static char s_altStack[64 * 1024];
    stack_t ss; ss.ss_sp = s_altStack; ss.ss_size = sizeof(s_altStack); ss.ss_flags = 0;
    sigaltstack(&ss, nullptr);

    for (int i = 0; i < 5; i++) {
        struct sigaction sa;
        memset(&sa, 0, sizeof(sa));
        sa.sa_flags = SA_SIGINFO | SA_ONSTACK | SA_RESTART;
        sa.sa_sigaction = crashHandler;
        sigemptyset(&sa.sa_mask);
        struct sigaction prev;
        if (sigaction(g_SigList[i], nullptr, &prev) == 0) {
            g_Saved[i].prev = prev;
            g_Saved[i].has_prev = (prev.sa_sigaction || prev.sa_handler);
        } else {
            g_Saved[i].has_prev = false;
        }
        sigaction(g_SigList[i], &sa, nullptr);
    }
}

// ================================================================
//  INIT LOGGING
// ================================================================
static void initLogging() {
    g_LogDir = findLogDir();
    if (g_LogDir.empty()) return;
    
    std::string mainPath  = g_LogDir + "/modxlab.log";
    std::string crashPath = g_LogDir + "/modxlab_crash.log";

    g_LogFd   = open(mainPath.c_str(),  O_WRONLY | O_CREAT | O_APPEND | O_SYNC, 0666);
    g_CrashFd = open(crashPath.c_str(), O_WRONLY | O_CREAT | O_APPEND | O_SYNC, 0666);

    if (g_LogFd >= 0) {
        g_LogReady.store(true);
        safeWriteStr(g_LogFd, "\n\n========================================\nModXLab Session Start\n========================================\n");
    }
    g_StartupFlagPath = g_LogDir + "/startup_pending";
    g_SafeModePath    = g_LogDir + "/SAFE_MODE";

    LOGI("Package : %s", g_PackageName.c_str());
    LOGI("Log dir : %s", g_LogDir.c_str());
    LOGI("PID     : %d", (int)getpid());
}

// ================================================================
//  SAFE MODE FILES
// ================================================================
static bool fileExists(const std::string& p) { return !p.empty() && access(p.c_str(), F_OK) == 0; }
static bool previousStartupCrashed() { return fileExists(g_StartupFlagPath); }
static bool safeModeFileExists()     { return fileExists(g_SafeModePath); }
static void markStartupPending() {
    if (g_StartupFlagPath.empty()) return;
    int fd = open(g_StartupFlagPath.c_str(), O_WRONLY | O_CREAT | O_TRUNC, 0666);
    if (fd >= 0) { (void)!write(fd, "1", 1); close(fd); }
}
static void markStartupComplete() { if (!g_StartupFlagPath.empty()) unlink(g_StartupFlagPath.c_str()); }
static bool skipHookFile(const std::string& hookName) {
    if (g_LogDir.empty()) return false;
    return fileExists(g_LogDir + "/SKIP_" + hookName);
}

// ================================================================
//  PROLOGUE SAFETY CHECK
// ================================================================
static const char* checkFunctionSafety(void* addr) {
    if (!addr) return "null-addr";
    uint32_t* code = (uint32_t*)addr;
    uint32_t w0 = code[0], w1 = code[1], w2 = code[2], w3 = code[3];

    if (w0 == 0xD65F03C0) return "empty-function (RET at insn 0)";
    if (w1 == 0xD65F03C0) return "tiny-function (RET at insn 1)";
    if (w2 == 0xD65F03C0) return "tiny-function (RET at insn 2)";
    if (w3 == 0xD65F03C0) return "tiny-function (RET at insn 3)";

    for (int i = 0; i < 4; i++) {
        uint32_t w = code[i];
        if ((w & 0x7C000000) == 0x14000000) return "B in prologue";
        if ((w & 0x7C000000) == 0x94000000) return "BL in prologue";
        if ((w & 0xFFFF0000) == 0xD61F0000) return "BR in prologue";
        if ((w & 0xFFFF0000) == 0xD63F0000) return "BLR in prologue";
    }
    return nullptr;
}

// ================================================================
//  FEATURE FLAGS
// ================================================================
static std::atomic<int>  g_JumpLimit        {0};
static std::atomic<int>  g_JumpHeight       {0};
static std::atomic<bool> g_AutoRevive       {false};
static std::atomic<int>  g_PowerDuration    {0};   
static std::atomic<bool> g_FastLaneChange   {false};
static std::atomic<int>  g_ScoreMultiplier  {0};
static std::atomic<bool> g_UnlimitedCoins   {false};
static std::atomic<bool> g_NoCollision      {false};
static std::atomic<bool> g_UnlimitedShop    {false};
static std::atomic<bool> g_NoImpact         {false};
static std::atomic<bool> g_NoWall           {false};   
static std::atomic<bool> g_NoGravity        {false};
static std::atomic<bool> g_FreezeCharacter  {false};
static std::atomic<int>  g_CharacterSpeed   {0};
static std::atomic<int>  g_AirJumpHeight    {0};
static std::atomic<int>  g_CameraMode       {0};
static std::atomic<bool> g_HideJetpack      {false};
static std::atomic<bool> g_HidePogostick    {false};
static std::atomic<bool> g_HideMagnet       {false};
static std::atomic<bool> g_HideHoverboard   {false};
static std::atomic<bool> g_StopTrains       {false};
static std::atomic<int>  g_AddCoinsBonus    {0};
static std::atomic<int>  g_AddKeysBonus     {0};
static std::atomic<int>  g_AddScoreBonus    {0};
static std::atomic<bool> g_UnlimitedPowerTime  {false};   
static std::atomic<bool> g_UnlimitedJetpackTime{false};   
static std::atomic<bool> g_ReviveReward     {false};
static std::atomic<bool> g_FreezeCoins      {false};
static std::atomic<bool> g_FreezeScore      {false};
static std::atomic<int>  g_PlayerSizePercent{100};

static constexpr int kPlayerSizeMinPct = 50;
static constexpr int kPlayerSizeMaxPct = 200;

static inline int clampPlayerSizePercent(int v) {
    if (v < kPlayerSizeMinPct) return kPlayerSizeMinPct;
    if (v > kPlayerSizeMaxPct) return kPlayerSizeMaxPct;
    return v;
}

// ================================================================
//  HOOK MACROS
// ================================================================
#define TRACE_CALL(tag) \
    static std::atomic<int> _tc{0}; \
    int _myCall = _tc.fetch_add(1, std::memory_order_relaxed) + 1; \
    if (_myCall <= 3) LOGI("[ENTER] %s #%d", tag, _myCall)

#define TRACE_EXIT(tag) \
    if (_myCall <= 3) LOGI("[EXIT ] %s #%d", tag, _myCall)

#define HOOK_CHECK(className, methodName, addr, replace, orig) do { \
    if (skipHookFile(methodName)) { \
        LOGW("[HOOK SKIPFILE] %s.%s", className, methodName); \
        break; \
    } \
    { \
        uint32_t* _c = (uint32_t*)(addr); \
        LOGI("[HOOK TRY]  %s.%s @ %p  [%08x %08x %08x %08x]", \
             className, methodName, (void*)(addr), _c[0], _c[1], _c[2], _c[3]); \
    } \
    { \
        const char* _why = checkFunctionSafety((void*)(addr)); \
        if (_why) { \
            LOGE("[HOOK UNSAFE] %s.%s — %s, skipping", className, methodName, _why); \
            break; \
        } \
    } \
    HOOK_AU((void*)(addr), (void*)(replace), (orig)); \
    if ((orig) != nullptr) { \
        LOGI("[HOOK OK]   %s.%s", className, methodName); \
    } else { \
        LOGE("[HOOK FAIL] %s.%s — original pointer is null", className, methodName); \
    } \
} while(0)

// ================================================================
//  ORIGINAL POINTERS
// ================================================================
static int   (*old_get_JumpLimit)(void*)                      = nullptr;
static float (*old_get_JumpHeight)(void*)                     = nullptr;
static bool  (*old_IsAutoReviveEnabled)(void*)                = nullptr;
static float (*old_GetDuration)(void*, int)                   = nullptr;
static float (*old_get_LaneChangeDuration)(void*)             = nullptr;
static int   (*old_get_BaseMultiplierSum)(void*)              = nullptr;
static int   (*old_GetCurrency)(void*, int)                   = nullptr;
static bool  (*old_get_detectCollisions)(void*)               = nullptr;

static void   (*old_ApplyGravity)(void*)                      = nullptr;
static float  (*old_get_MinSpeed)(void*)                      = nullptr;
static float  (*old_get_MaxSpeed)(void*)                      = nullptr;
static void   (*old_UpdateMovement)(void*)                    = nullptr;
static float  (*old_get_AirJumpHeight)(void*)                 = nullptr;
static bool   (*old_CameraApply)(void*, void*)                = nullptr;
static void   (*old_NotifySideImpact)(void*, int, void*, void*)= nullptr;
static bool   (*old_CheckFrontalImpact)(void*, void*)         = nullptr;
static bool   (*old_CheckSideImpact)(void*, void*)            = nullptr;

static void   (*old_ShowFlight)(void*, bool, int)             = nullptr;
static void   (*old_ShowPogostick)(void*, bool)               = nullptr;
static void   (*old_ShowMagnet)(void*, bool)                  = nullptr;
static void   (*old_ShowHoverboard)(void*, bool)              = nullptr;
static void   (*old_Displace)(void*)                          = nullptr;
static void   (*old_Addcoins)(void*, int)                     = nullptr;
static void   (*old_AddKeys)(void*, int)                      = nullptr;
static void   (*old_AddPoints)(void*, double)                 = nullptr;
static void   (*old_UpdatePowers)(void*)                      = nullptr;
static void   (*old_MainUpdatePowers)(void*)                  = nullptr;
static void   (*old_FinishFlight)(void*)                      = nullptr;
static void   (*old_OnRevivedWithCurrency)(void*)             = nullptr;
static void   (*old_MockRevivedWithCurrency)(void*)           = nullptr;
static void   (*old_HandleCoinsPickedUp)(void*)               = nullptr;
static void   (*old_HandlePointsEarned)(void*)                = nullptr;

// ================================================================
//  PLAYER SIZE — strictly name-based IL2CPP pointers & hooks
// ================================================================
struct NativeVec3 {
    float x;
    float y;
    float z;
};

static DWORD  g_Off_Obj_CachedPtr  = 0;
static DWORD  g_Off_CGC_Info       = 0;
static DWORD  g_Off_CI_IsAssigned  = 0;

static void* (*fn_Component_get_transform)(void*)                               = nullptr;
static void  (*fn_Transform_get_localScale_Injected)(void*, NativeVec3*)        = nullptr;
static void  (*fn_Transform_set_localScale_Injected)(void*, const NativeVec3*)  = nullptr;
static int   (*fn_Time_get_frameCount)()                                        = nullptr;

static void* (*fn_MCS_get_MainCharacter)(void*)       = nullptr;
static bool  (*fn_CI_get_IsMainCharacter)(void*)      = nullptr;
static void* (*fn_CI_get_Motor)(void*)                = nullptr;
static void* (*fn_CI_get_Graphics)(void*)             = nullptr;
static void* (*fn_CGC_get_ModelGraphics)(void*)       = nullptr;

static void* g_CharacterInfoSystemType = nullptr;

static std::atomic<bool>  g_PlayerSizeDisabled    {false};
static std::atomic<bool>  g_PlayerSizeSyncActive  {false};

static std::atomic<void*> g_MainCharacterSystem {nullptr};
static std::atomic<void*> g_MainCharacterInfo   {nullptr};
static std::atomic<void*> g_MainMotor           {nullptr};
static std::atomic<void*> g_MainGraphicsCtrl    {nullptr};
static std::atomic<void*> g_MainModelGraphics   {nullptr};
static std::atomic<void*> g_ScaleTargetTransform{nullptr};

static NativeVec3 g_ScaleBaseLocalScale    {1.0f, 1.0f, 1.0f};
static bool       g_HasCustomScaleApplied  = false;
static bool       g_LoggedPlayerScaleApply = false;
static bool       g_LoggedPlayerScaleReset = false;
static int        g_LastScaleSyncFrame     = -1;
static int64_t    g_LastScaleSyncTimeNs    = 0;

static void   (*old_MCS_Setup)(void*)                         = nullptr;
static void   (*old_MCS_RegisterCharacter)(void*, void*, int*)= nullptr;
static void   (*old_MCS_RemoveCharacter)(void*, void*)        = nullptr;
static void   (*old_CI_OnDestroy)(void*)                      = nullptr;
static void   (*old_CGC_ReparentGraphics)(void*)              = nullptr;
static void   (*old_CGC_AssignCharacterOutfit)(void*, void*, int) = nullptr;
static void   (*old_CGC_OnStartRunTransition)(void*)          = nullptr;
static void   (*old_CGC_OnRevive)(void*)                      = nullptr;
static void   (*old_CG_Update)(void*)                         = nullptr;

// ================================================================
//  AD REMOVE — SYBO.Ads.AdManager.HasAdAvailable
// ================================================================
static bool   (*old_HasAdAvailable)(void*, int)               = nullptr;

// ================================================================
//  get_IsIAP — MEMORY PATCH
// ================================================================
static void*             g_IsIAPAddr = nullptr;
static uint8_t           g_IsIAPOriginal[16] = {0};
static std::atomic<bool> g_IsIAPOrigSaved{false};

static void bytesToHex(const uint8_t* bytes, size_t len, char* out) {
    static const char hex[] = "0123456789ABCDEF";
    for (size_t i = 0; i < len; i++) {
        out[i*2]     = hex[(bytes[i] >> 4) & 0xF];
        out[i*2 + 1] = hex[bytes[i] & 0xF];
    }
    out[len*2] = '\0';
}

static void applyIsIAPPatch(bool enable) {
    if (!g_IsIAPAddr) return;
    if (!g_IsIAPOrigSaved.load()) return;

    const uintptr_t patchAddr = (uintptr_t)g_IsIAPAddr;

    if (enable) {
        MemoryPatch patch = MemoryPatch::createWithHex(
                patchAddr, std::string("00008052C0035FD6"));
        if (patch.isValid()) patch.Modify();
    } else {
        char hex[33];
        bytesToHex(g_IsIAPOriginal, 16, hex);
        MemoryPatch patch = MemoryPatch::createWithHex(
                patchAddr, std::string(hex));
        if (patch.isValid()) patch.Modify();
    }
}

// ================================================================
//  HOOK IMPLEMENTATIONS
// ================================================================
static int new_get_JumpLimit(void* s) {
    int v = g_JumpLimit.load();
    if (v > 0) return v;
    return old_get_JumpLimit ? old_get_JumpLimit(s) : 0;
}

// ★ Jump Height: slider value 0 = use game default (30).
//   slider value N > 0 = game value (N + 30).
//   Simple Mode sets g_JumpHeight = 5 → game 35 (slider displays 35).
static float new_get_JumpHeight(void* s) {
    int v = g_JumpHeight.load();
    if (v > 0) return (float)(v + 30);
    return old_get_JumpHeight ? old_get_JumpHeight(s) : 0.0f;
}
static float new_get_LaneChangeDuration(void* s) {
    if (g_FastLaneChange.load()) return 0.0f;
    return old_get_LaneChangeDuration ? old_get_LaneChangeDuration(s) : 0.0f;
}
static bool new_IsAutoReviveEnabled(void* s) {
    if (g_AutoRevive.load()) return true;
    return old_IsAutoReviveEnabled ? old_IsAutoReviveEnabled(s) : false;
}
static float new_GetDuration(void* s, int level) {
    int v = g_PowerDuration.load();
    if (v > 0) return (float)v;
    return old_GetDuration ? old_GetDuration(s, level) : 0.0f;
}
static int new_get_BaseMultiplierSum(void* s) {
    int v = g_ScoreMultiplier.load();
    if (v > 0) return v;
    return old_get_BaseMultiplierSum ? old_get_BaseMultiplierSum(s) : 0;
}
static int new_GetCurrency(void* s, int t) {
    if (g_UnlimitedCoins.load()) return 99999999;
    return old_GetCurrency ? old_GetCurrency(s, t) : 0;
}
static bool new_get_detectCollisions(void* s) {
    if (g_NoWall.load()) return false;
    return old_get_detectCollisions ? old_get_detectCollisions(s) : true;
}
static bool new_CheckFrontalImpact(void* s, void* hit) {
    if (g_NoCollision.load()) return false;
    return old_CheckFrontalImpact ? old_CheckFrontalImpact(s, hit) : true;
}
static bool new_CheckSideImpact(void* s, void* hit) {
    if (g_NoCollision.load()) return false;
    return old_CheckSideImpact ? old_CheckSideImpact(s, hit) : true;
}
static void new_NotifySideImpact(void* s, int h, void* e, void* ent) {
    if (g_NoImpact.load()) return;
    if (old_NotifySideImpact) old_NotifySideImpact(s, h, e, ent);
}
static void new_ApplyGravity(void* s) {
    if (g_NoGravity.load()) return;
    if (old_ApplyGravity) old_ApplyGravity(s);
}
static float new_get_MinSpeed(void* s) {
    int v = g_CharacterSpeed.load();
    if (v > 0) return (float)v;
    return old_get_MinSpeed ? old_get_MinSpeed(s) : 0.0f;
}
static float new_get_MaxSpeed(void* s) {
    int v = g_CharacterSpeed.load();
    if (v > 0) return (float)v;
    return old_get_MaxSpeed ? old_get_MaxSpeed(s) : 0.0f;
}
static inline bool isValidPtr(void* p) {
    return reinterpret_cast<uintptr_t>(p) >= 0x10000;
}

static inline bool isValidCachedPtrOffset(DWORD off) {
    return off >= 0x8 && off <= 0x20;
}

static inline bool isUnityObjAlive(void* obj) {
    if (!isValidPtr(obj) || !isValidCachedPtrOffset(g_Off_Obj_CachedPtr)) return false;
    void* cachedPtr = *reinterpret_cast<void**>(reinterpret_cast<uintptr_t>(obj) + g_Off_Obj_CachedPtr);
    return isValidPtr(cachedPtr);
}

static inline bool isValidScaleVec(const NativeVec3& v) {
    return std::isfinite(v.x) && std::isfinite(v.y) && std::isfinite(v.z)
        && v.x > 0.01f && v.y > 0.01f && v.z > 0.01f
        && v.x < 50.0f && v.y < 50.0f && v.z < 50.0f;
}

static void clearScaleTargetState() {
    g_ScaleTargetTransform.store(nullptr);
    g_ScaleBaseLocalScale   = {1.0f, 1.0f, 1.0f};
    g_HasCustomScaleApplied = false;
}

static void clearTrackedLocalPlayer() {
    g_MainCharacterInfo.store(nullptr);
    g_MainMotor.store(nullptr);
    g_MainGraphicsCtrl.store(nullptr);
    g_MainModelGraphics.store(nullptr);
    clearScaleTargetState();
    g_LastScaleSyncFrame = -1;
}

static void disablePlayerSize(const char* reason) {
    if (!g_PlayerSizeDisabled.exchange(true)) {
        LOGW("[PlayerSize] disabled: %s", reason ? reason : "unknown");
    }
    clearTrackedLocalPlayer();
    g_MainCharacterSystem.store(nullptr);
    g_PlayerSizePercent.store(100);
}

static bool isMainCharacterInfoInstance(void* info) {
    if (g_PlayerSizeDisabled.load() || !isUnityObjAlive(info)) return false;
    if (info == g_MainCharacterInfo.load()) return true;

    if (fn_CI_get_IsMainCharacter) {
        bool assigned = true;
        if (g_Off_CI_IsAssigned > 0) {
            assigned = *reinterpret_cast<bool*>(reinterpret_cast<uintptr_t>(info) + g_Off_CI_IsAssigned);
        }
        if (assigned && fn_CI_get_IsMainCharacter(info)) return true;
    }
    return false;
}

static void refreshLocalPlayerFromInfo(void* info) {
    if (g_PlayerSizeDisabled.load() || !isUnityObjAlive(info)) return;

    void* prevInfo = g_MainCharacterInfo.load();
    if (prevInfo != info) {
        clearScaleTargetState();
        g_MainMotor.store(nullptr);
        g_MainGraphicsCtrl.store(nullptr);
        g_MainModelGraphics.store(nullptr);
    }
    g_MainCharacterInfo.store(info);

    void* motor = fn_CI_get_Motor ? fn_CI_get_Motor(info) : nullptr;
    if (isUnityObjAlive(motor)) g_MainMotor.store(motor);

    void* gc = fn_CI_get_Graphics ? fn_CI_get_Graphics(info) : nullptr;
    void* mg = nullptr;
    if (isUnityObjAlive(gc)) {
        if (gc != g_MainGraphicsCtrl.load()) clearScaleTargetState();
        g_MainGraphicsCtrl.store(gc);
        if (fn_CGC_get_ModelGraphics) {
            mg = fn_CGC_get_ModelGraphics(gc);
            if (isUnityObjAlive(mg)) {
                if (mg != g_MainModelGraphics.load()) clearScaleTargetState();
                g_MainModelGraphics.store(mg);
            } else {
                mg = nullptr;
                g_MainModelGraphics.store(nullptr);
            }
        }
    }

    if (prevInfo != info) {
        LOGI("[PlayerSize] Discovered main player: info=%p motor=%p ctrl=%p mg=%p",
             info, motor, gc, mg);
    }
}

static bool refreshLocalPlayerFromGraphicsCtrl(void* ctrl) {
    if (g_PlayerSizeDisabled.load() || !isUnityObjAlive(ctrl)) return false;

    void* info = nullptr;
    if (g_Off_CGC_Info > 0) {
        info = *reinterpret_cast<void**>(reinterpret_cast<uintptr_t>(ctrl) + g_Off_CGC_Info);
        if (info != nullptr && !isUnityObjAlive(info)) info = nullptr;
    }

    void* trackedGc = g_MainGraphicsCtrl.load();
    bool isLocal = (isUnityObjAlive(trackedGc) && ctrl == trackedGc) || isMainCharacterInfoInstance(info);
    if (!isLocal) return false;

    void* prevInfo = g_MainCharacterInfo.load();
    if (isUnityObjAlive(info)) {
        g_MainCharacterInfo.store(info);
        if (fn_CI_get_Motor) {
            void* motor = fn_CI_get_Motor(info);
            if (isUnityObjAlive(motor)) g_MainMotor.store(motor);
        }
    }

    if (ctrl != trackedGc) {
        clearScaleTargetState();
    }
    g_MainGraphicsCtrl.store(ctrl);

    void* mg = nullptr;
    if (fn_CGC_get_ModelGraphics) {
        mg = fn_CGC_get_ModelGraphics(ctrl);
        if (isUnityObjAlive(mg)) {
            if (mg != g_MainModelGraphics.load()) clearScaleTargetState();
            g_MainModelGraphics.store(mg);
        } else {
            mg = nullptr;
            g_MainModelGraphics.store(nullptr);
            clearScaleTargetState();
        }
    }

    if (isUnityObjAlive(info) && prevInfo != info) {
        LOGI("[PlayerSize] Discovered main player via CGC: info=%p ctrl=%p mg=%p",
             info, ctrl, mg);
    }
    return true;
}

struct PlayerSizeSyncGuard {
    std::atomic<bool>& flag;
    bool acquired;
    explicit PlayerSizeSyncGuard(std::atomic<bool>& f) : flag(f) {
        bool expected = false;
        acquired = flag.compare_exchange_strong(expected, true, std::memory_order_acq_rel);
    }
    ~PlayerSizeSyncGuard() {
        if (acquired) flag.store(false, std::memory_order_release);
    }
};

static inline int64_t monotonicNowNs() {
    struct timespec ts{};
    clock_gettime(CLOCK_MONOTONIC, &ts);
    return static_cast<int64_t>(ts.tv_sec) * 1000000000LL + static_cast<int64_t>(ts.tv_nsec);
}

static void syncLocalPlayerScale(bool force = false) {
    if (g_PlayerSizeDisabled.load()) return;

    PlayerSizeSyncGuard guard(g_PlayerSizeSyncActive);
    if (!guard.acquired) return;

    if (!isValidCachedPtrOffset(g_Off_Obj_CachedPtr) ||
        !fn_Component_get_transform ||
        !fn_Transform_get_localScale_Injected ||
        !fn_Transform_set_localScale_Injected) {
        disablePlayerSize("missing core transform APIs or invalid m_CachedPtr offset");
        return;
    }

    if (!force) {
        if (fn_Time_get_frameCount) {
            int frame = fn_Time_get_frameCount();
            if (frame == g_LastScaleSyncFrame) return;
            g_LastScaleSyncFrame = frame;
        } else {
            int64_t nowNs = monotonicNowNs();
            if (nowNs - g_LastScaleSyncTimeNs < 12000000LL) return;
            g_LastScaleSyncTimeNs = nowNs;
        }
    }

    void* info = g_MainCharacterInfo.load();
    if (info != nullptr && !isUnityObjAlive(info)) {
        clearTrackedLocalPlayer();
        return;
    }

    void* gc = g_MainGraphicsCtrl.load();
    if (gc != nullptr && !isUnityObjAlive(gc)) {
        g_MainGraphicsCtrl.store(nullptr);
        g_MainModelGraphics.store(nullptr);
        clearScaleTargetState();
        gc = nullptr;
    }

    void* mg = g_MainModelGraphics.load();
    if (mg != nullptr && !isUnityObjAlive(mg)) {
        g_MainModelGraphics.store(nullptr);
        clearScaleTargetState();
        mg = nullptr;
    }

    if (!mg && isUnityObjAlive(gc) && fn_CGC_get_ModelGraphics) {
        void* candidate = fn_CGC_get_ModelGraphics(gc);
        if (isUnityObjAlive(candidate)) {
            mg = candidate;
            g_MainModelGraphics.store(mg);
        }
    }

    if (!isUnityObjAlive(mg)) return;

    void* tr = fn_Component_get_transform(mg);
    if (!isUnityObjAlive(tr)) {
        clearScaleTargetState();
        return;
    }

    int pct = clampPlayerSizePercent(g_PlayerSizePercent.load());

    if (tr != g_ScaleTargetTransform.load()) {
        NativeVec3 cur{1.0f, 1.0f, 1.0f};
        fn_Transform_get_localScale_Injected(tr, &cur);
        if (!isValidScaleVec(cur)) cur = {1.0f, 1.0f, 1.0f};
        g_ScaleTargetTransform.store(tr);
        g_ScaleBaseLocalScale   = cur;
        g_HasCustomScaleApplied = false;
    }

    static std::atomic<int> s_SyncDiagCount{0};
    int diagIdx = s_SyncDiagCount.load(std::memory_order_relaxed);
    if (diagIdx < 3) {
        int n = s_SyncDiagCount.fetch_add(1, std::memory_order_relaxed) + 1;
        if (n <= 3) {
            LOGI("[PlayerSize] sync #%d pct=%d sys=%p info=%p ctrl=%p mg=%p tr=%p base=(%.2f,%.2f,%.2f)",
                 n, pct, g_MainCharacterSystem.load(), info, gc, mg, tr,
                 g_ScaleBaseLocalScale.x, g_ScaleBaseLocalScale.y, g_ScaleBaseLocalScale.z);
        }
    }

    if (pct == 100) {
        if (g_HasCustomScaleApplied && isUnityObjAlive(tr)) {
            NativeVec3 cur{1.0f, 1.0f, 1.0f};
            fn_Transform_get_localScale_Injected(tr, &cur);
            if (fabsf(cur.x - g_ScaleBaseLocalScale.x) > 1e-4f ||
                fabsf(cur.y - g_ScaleBaseLocalScale.y) > 1e-4f ||
                fabsf(cur.z - g_ScaleBaseLocalScale.z) > 1e-4f) {
                fn_Transform_set_localScale_Injected(tr, &g_ScaleBaseLocalScale);
            }
            g_HasCustomScaleApplied = false;
            if (!g_LoggedPlayerScaleReset) {
                g_LoggedPlayerScaleReset = true;
                LOGI("[PlayerSize] Restored base scale (%.2f, %.2f, %.2f)",
                     g_ScaleBaseLocalScale.x, g_ScaleBaseLocalScale.y, g_ScaleBaseLocalScale.z);
            }
        }
        return;
    }

    const float factor = static_cast<float>(pct) / 100.0f;
    const NativeVec3 target{
        g_ScaleBaseLocalScale.x * factor,
        g_ScaleBaseLocalScale.y * factor,
        g_ScaleBaseLocalScale.z * factor
    };
    if (!isValidScaleVec(target) || !isUnityObjAlive(tr)) return;

    NativeVec3 cur{1.0f, 1.0f, 1.0f};
    fn_Transform_get_localScale_Injected(tr, &cur);
    if (!g_HasCustomScaleApplied ||
        fabsf(cur.x - target.x) > 1e-4f ||
        fabsf(cur.y - target.y) > 1e-4f ||
        fabsf(cur.z - target.z) > 1e-4f) {
        fn_Transform_set_localScale_Injected(tr, &target);
        g_HasCustomScaleApplied = true;
        if (!g_LoggedPlayerScaleApply) {
            g_LoggedPlayerScaleApply = true;
            LOGI("[PlayerSize] Applied %d%% (%.2fx) -> (%.2f, %.2f, %.2f)",
                 pct, factor, target.x, target.y, target.z);
        }
    }
}

static void new_UpdateMovement(void* s) {
    if (!g_PlayerSizeDisabled.load() && isValidPtr(s)) {
        void* mainMotor = g_MainMotor.load();
        if (mainMotor != nullptr && !isUnityObjAlive(mainMotor)) {
            g_MainMotor.store(nullptr);
            mainMotor = nullptr;
        }
        if (s == mainMotor && isUnityObjAlive(s)) {
            syncLocalPlayerScale(false);
        }
    }
    if (g_FreezeCharacter.load()) return;
    if (old_UpdateMovement) old_UpdateMovement(s);
}
static float new_get_AirJumpHeight(void* s) {
    int v = g_AirJumpHeight.load();
    if (v > 0) return (float)v;
    return old_get_AirJumpHeight ? old_get_AirJumpHeight(s) : 0.0f;
}
static bool new_CameraApply(void* s, void* c) {
    int m = g_CameraMode.load();
    if (m == 1) return true;
    if (m == 2) return false;
    return old_CameraApply ? old_CameraApply(s, c) : false;
}
static void new_ShowFlight(void* s, bool sh, int m) {
    if (g_HideJetpack.load()) return;
    if (old_ShowFlight) old_ShowFlight(s, sh, m);
}
static void new_ShowPogostick(void* s, bool sh) {
    if (g_HidePogostick.load()) return;
    if (old_ShowPogostick) old_ShowPogostick(s, sh);
}
static void new_ShowMagnet(void* s, bool sh) {
    if (g_HideMagnet.load()) return;
    if (old_ShowMagnet) old_ShowMagnet(s, sh);
}
static void new_ShowHoverboard(void* s, bool rb) {
    if (g_HideHoverboard.load()) return;
    if (old_ShowHoverboard) old_ShowHoverboard(s, rb);
}
static void new_Displace(void* s) {
    if (g_StopTrains.load()) return;
    if (old_Displace) old_Displace(s);
}
static void new_Addcoins(void* s, int c) {
    int b = g_AddCoinsBonus.load();
    if (old_Addcoins) old_Addcoins(s, b > 0 ? c + b : c);
}
static void new_AddKeys(void* s, int k) {
    int b = g_AddKeysBonus.load();
    if (old_AddKeys) old_AddKeys(s, b > 0 ? k + b : k);
}
static void new_AddPoints(void* s, double p) {
    int b = g_AddScoreBonus.load();
    if (old_AddPoints) old_AddPoints(s, b > 0 ? p + (double)b : p);
}
static void new_UpdatePowers(void* s) {
    if (g_UnlimitedPowerTime.load()) return;
    if (old_UpdatePowers) old_UpdatePowers(s);
}
static void new_MainUpdatePowers(void* s) {
    if (g_UnlimitedPowerTime.load()) return;
    if (old_MainUpdatePowers) old_MainUpdatePowers(s);
}
static void new_FinishFlight(void* s) {
    if (g_UnlimitedJetpackTime.load()) return;
    if (old_FinishFlight) old_FinishFlight(s);
}
static void new_OnRevivedWithCurrency(void* s) {
    if (old_OnRevivedWithCurrency) old_OnRevivedWithCurrency(s);
}
static void new_MockRevivedWithCurrency(void* s) {
    if (old_MockRevivedWithCurrency) old_MockRevivedWithCurrency(s);
}
static void new_HandleCoinsPickedUp(void* s) {
    if (g_FreezeCoins.load()) return;
    if (old_HandleCoinsPickedUp) old_HandleCoinsPickedUp(s);
}
static void new_HandlePointsEarned(void* s) {
    if (g_FreezeScore.load()) return;
    if (old_HandlePointsEarned) old_HandlePointsEarned(s);
}

static void new_MCS_Setup(void* sys) {
    if (old_MCS_Setup) old_MCS_Setup(sys);
    if (g_PlayerSizeDisabled.load() || !isValidPtr(sys)) return;
    g_MainCharacterSystem.store(sys);
    if (fn_MCS_get_MainCharacter) {
        void* info = fn_MCS_get_MainCharacter(sys);
        if (isUnityObjAlive(info)) refreshLocalPlayerFromInfo(info);
    }
    syncLocalPlayerScale(true);
}

static void new_MCS_RegisterCharacter(void* sys, void* info, int* outId) {
    if (old_MCS_RegisterCharacter) old_MCS_RegisterCharacter(sys, info, outId);
    if (g_PlayerSizeDisabled.load() || !isValidPtr(sys)) return;
    g_MainCharacterSystem.store(sys);
    void* mainInfo = fn_MCS_get_MainCharacter ? fn_MCS_get_MainCharacter(sys) : nullptr;
    if (isUnityObjAlive(mainInfo)) {
        refreshLocalPlayerFromInfo(mainInfo);
    } else if (outId && *outId == 0 && isUnityObjAlive(info)) {
        refreshLocalPlayerFromInfo(info);
    }
    syncLocalPlayerScale(true);
}

static void new_MCS_RemoveCharacter(void* sys, void* info) {
    if (!g_PlayerSizeDisabled.load() && isValidPtr(info)) {
        if (info == g_MainCharacterInfo.load()) {
            clearTrackedLocalPlayer();
        }
    }
    if (old_MCS_RemoveCharacter) old_MCS_RemoveCharacter(sys, info);
}

static void new_CI_OnDestroy(void* info) {
    if (!g_PlayerSizeDisabled.load() && isValidPtr(info)) {
        if (info == g_MainCharacterInfo.load()) {
            clearTrackedLocalPlayer();
        }
    }
    if (old_CI_OnDestroy) old_CI_OnDestroy(info);
}

static void new_CGC_ReparentGraphics(void* ctrl) {
    if (old_CGC_ReparentGraphics) old_CGC_ReparentGraphics(ctrl);
    if (!g_PlayerSizeDisabled.load() && refreshLocalPlayerFromGraphicsCtrl(ctrl)) {
        syncLocalPlayerScale(true);
    }
}

static void new_CGC_AssignCharacterOutfit(void* ctrl, void* outfit, int mode) {
    if (old_CGC_AssignCharacterOutfit) old_CGC_AssignCharacterOutfit(ctrl, outfit, mode);
    if (!g_PlayerSizeDisabled.load() && refreshLocalPlayerFromGraphicsCtrl(ctrl)) {
        syncLocalPlayerScale(true);
    }
}

static void new_CGC_OnStartRunTransition(void* ctrl) {
    if (old_CGC_OnStartRunTransition) old_CGC_OnStartRunTransition(ctrl);
    if (!g_PlayerSizeDisabled.load() && refreshLocalPlayerFromGraphicsCtrl(ctrl)) {
        syncLocalPlayerScale(true);
    }
}

static void new_CGC_OnRevive(void* ctrl) {
    if (old_CGC_OnRevive) old_CGC_OnRevive(ctrl);
    if (!g_PlayerSizeDisabled.load() && refreshLocalPlayerFromGraphicsCtrl(ctrl)) {
        syncLocalPlayerScale(true);
    }
}

static void new_CG_Update(void* cg) {
    if (old_CG_Update) old_CG_Update(cg);
    if (g_PlayerSizeDisabled.load() || !isValidPtr(cg)) return;
    void* trackedMg = g_MainModelGraphics.load();
    if (trackedMg != nullptr && !isUnityObjAlive(trackedMg)) {
        g_MainModelGraphics.store(nullptr);
        clearScaleTargetState();
        return;
    }
    if (cg == trackedMg && isUnityObjAlive(cg)) {
        syncLocalPlayerScale(false);
    }
}

// ★ AD REMOVE: always return false — no ads available
static bool new_HasAdAvailable(void* s, int adUnit) {
    (void)s; (void)adUnit;
    return false;
}

// ================================================================
//  LOCKDOWN RESET & HEARTBEAT
// ================================================================
static void resetAllFeaturesOnLockdown() {
    g_JumpLimit.store(0);
    g_JumpHeight.store(0);
    g_AutoRevive.store(false);
    g_PowerDuration.store(0);
    g_FastLaneChange.store(false);
    g_ScoreMultiplier.store(0);
    g_UnlimitedCoins.store(false);
    g_NoCollision.store(false);
    g_NoImpact.store(false);
    g_NoWall.store(false);
    g_NoGravity.store(false);
    g_FreezeCharacter.store(false);
    g_CharacterSpeed.store(0);
    g_AirJumpHeight.store(0);
    g_PlayerSizePercent.store(100);
    g_CameraMode.store(0);
    g_HideJetpack.store(false);
    g_HidePogostick.store(false);
    g_HideMagnet.store(false);
    g_HideHoverboard.store(false);
    g_StopTrains.store(false);
    g_AddCoinsBonus.store(0);
    g_AddKeysBonus.store(0);
    g_AddScoreBonus.store(0);
    g_UnlimitedPowerTime.store(false);
    g_UnlimitedJetpackTime.store(false);
    g_ReviveReward.store(false);
    g_FreezeCoins.store(false);
    g_FreezeScore.store(false);
    g_ChamsEnabled = false;
    enableRainbow = false;
    if (g_UnlimitedShop.exchange(false)) {
        applyIsIAPPatch(false);
    }
}

static void* heartbeat_thread(void*) {
    int n = 0;
    int failStreak = 0;
    while (true) {
        sleep(20); n++;
        if (n == 1) markStartupComplete();
        if (!SecurityGuard::periodicReverify() || !SecurityGuard::isReadyForHooks()) {
            failStreak++;
            if (failStreak >= 3) {
                resetAllFeaturesOnLockdown();
                _exit(1);
            }
        } else {
            failStreak = 0;
        }
    }
    return nullptr;
}

static void installPhase1() {
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.RunnerCore.Character"), OBFUSCATE("CharacterMotorAbilities"));
        if (C && C->thisclass) {
            DWORD o1 = C->GetMethodOffsetByName(OBFUSCATE("get_JumpLimit"),0);
            DWORD o2 = C->GetMethodOffsetByName(OBFUSCATE("get_JumpHeight"),0);
            DWORD o3 = C->GetMethodOffsetByName(OBFUSCATE("get_LaneChangeDuration"),0);
            if (o1) HOOK_CHECK("CharacterMotorAbilities","get_JumpLimit",o1,(void*)new_get_JumpLimit,old_get_JumpLimit);
            if (o2) HOOK_CHECK("CharacterMotorAbilities","get_JumpHeight",o2,(void*)new_get_JumpHeight,old_get_JumpHeight);
            if (o3) HOOK_CHECK("CharacterMotorAbilities","get_LaneChangeDuration",o3,(void*)new_get_LaneChangeDuration,old_get_LaneChangeDuration);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("StumbleBehaviour"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("IsAutoReviveEnabled"),0);
            if (o) HOOK_CHECK("StumbleBehaviour","IsAutoReviveEnabled",o,(void*)new_IsAutoReviveEnabled,old_IsAutoReviveEnabled);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.RunnerCore.Powers"), OBFUSCATE("PowerConfig"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("GetDuration"),1);
            if (o) HOOK_CHECK("PowerConfig","GetDuration",o,(void*)new_GetDuration,old_GetDuration);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("ScoreMultiplierManager"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("get_BaseMultiplierSum"),0);
            if (o) HOOK_CHECK("ScoreMultiplierManager","get_BaseMultiplierSum",o,(void*)new_get_BaseMultiplierSum,old_get_BaseMultiplierSum);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("UnityEngine"), OBFUSCATE("CharacterController"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("get_detectCollisions"),0);
            if (o) HOOK_CHECK("CharacterController","get_detectCollisions",o,(void*)new_get_detectCollisions,old_get_detectCollisions);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway.Core.ProfileData"), OBFUSCATE("WalletModel"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("GetCurrency"),1);
            if (o) HOOK_CHECK("WalletModel","GetCurrency",o,(void*)new_GetCurrency,old_GetCurrency);
        }
    }
}

static void installPhase2() {
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway.Core.CommonData"), OBFUSCATE("Currency"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("get_IsIAP"), 0);
            if (o) {
                g_IsIAPAddr = (void*)(uintptr_t)o;
                memcpy(g_IsIAPOriginal, g_IsIAPAddr, 16);
                g_IsIAPOrigSaved.store(true);
                if (g_UnlimitedShop.load()) applyIsIAPPatch(true);
            }
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.RunnerCore.Character"), OBFUSCATE("CharacterMotor"));
        if (C && C->thisclass) {
            DWORD o1 = C->GetMethodOffsetByName(OBFUSCATE("ApplyGravity"),0);
            DWORD o2 = C->GetMethodOffsetByName(OBFUSCATE("UpdateMovement"),0);
            DWORD o3 = C->GetMethodOffsetByName(OBFUSCATE("NotifySideImpact"),3);
            DWORD o4 = C->GetMethodOffsetByName(OBFUSCATE("CheckFrontalImpact"),1);
            DWORD o5 = C->GetMethodOffsetByName(OBFUSCATE("CheckSideImpact"),1);

            if (o1) HOOK_CHECK("CharacterMotor","ApplyGravity",o1,(void*)new_ApplyGravity,old_ApplyGravity);
            if (o2) HOOK_CHECK("CharacterMotor","UpdateMovement",o2,(void*)new_UpdateMovement,old_UpdateMovement);
            if (o3) HOOK_CHECK("CharacterMotor","NotifySideImpact",o3,(void*)new_NotifySideImpact,old_NotifySideImpact);
            if (o4) HOOK_CHECK("CharacterMotor","CheckFrontalImpact",o4,(void*)new_CheckFrontalImpact,old_CheckFrontalImpact);
            if (o5) HOOK_CHECK("CharacterMotor","CheckSideImpact",o5,(void*)new_CheckSideImpact,old_CheckSideImpact);
        }
    }
}

static void installPhase3() {
    auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("CameraGroundedModifier"));
    if (C && C->thisclass) {
        DWORD o = C->GetMethodOffsetByName(OBFUSCATE("Apply"),1);
        if (o) HOOK_CHECK("CameraGroundedModifier","Apply",o,(void*)new_CameraApply,old_CameraApply);
    }
}

static void installPhase4() {
    auto C = new LoadClass(OBFUSCATE("SYBO.RunnerCore.Character"), OBFUSCATE("CharacterMotorAbilities"));
    if (C && C->thisclass) {
        DWORD o1 = C->GetMethodOffsetByName(OBFUSCATE("get_MinSpeed"),0);
        DWORD o2 = C->GetMethodOffsetByName(OBFUSCATE("get_MaxSpeed"),0);
        DWORD o3 = C->GetMethodOffsetByName(OBFUSCATE("get_AirJumpHeight"),0);
        if (o1) HOOK_CHECK("CharacterMotorAbilities","get_MinSpeed",o1,(void*)new_get_MinSpeed,old_get_MinSpeed);
        if (o2) HOOK_CHECK("CharacterMotorAbilities","get_MaxSpeed",o2,(void*)new_get_MaxSpeed,old_get_MaxSpeed);
        if (o3) HOOK_CHECK("CharacterMotorAbilities","get_AirJumpHeight",o3,(void*)new_get_AirJumpHeight,old_get_AirJumpHeight);
    }
}

static void installPhase5() {
    auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("CharacterPropsController"));
    if (!C || !C->thisclass) return;

    { DWORD o = C->GetMethodOffsetByName(OBFUSCATE("ShowFlight"),2);
      if (o) HOOK_CHECK("CharacterPropsController","ShowFlight",o,(void*)new_ShowFlight,old_ShowFlight);
      usleep(100*1000); }
    { DWORD o = C->GetMethodOffsetByName(OBFUSCATE("ShowPogostick"),1);
      if (o) HOOK_CHECK("CharacterPropsController","ShowPogostick",o,(void*)new_ShowPogostick,old_ShowPogostick);
      usleep(100*1000); }
    { DWORD o = C->GetMethodOffsetByName(OBFUSCATE("ShowMagnet"),1);
      if (o) HOOK_CHECK("CharacterPropsController","ShowMagnet",o,(void*)new_ShowMagnet,old_ShowMagnet);
      usleep(100*1000); }
    { DWORD o = C->GetMethodOffsetByName(OBFUSCATE("ShowHoverboard"),1);
      if (o) HOOK_CHECK("CharacterPropsController","ShowHoverboard",o,(void*)new_ShowHoverboard,old_ShowHoverboard);
      usleep(100*1000); }
}

static void installPhase6() {
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("MovingTrain"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("Displace"),0);
            if (o) HOOK_CHECK("MovingTrain","Displace",o,(void*)new_Displace,old_Displace);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("RunSessionData"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("Addcoins"),1);
            if (!o) o = C->GetMethodOffsetByName(OBFUSCATE("AddCoins"),1);
            if (o) HOOK_CHECK("RunSessionData","Addcoins",o,(void*)new_Addcoins,old_Addcoins);
            o = C->GetMethodOffsetByName(OBFUSCATE("AddKeys"),1);
            if (o) HOOK_CHECK("RunSessionData","AddKeys",o,(void*)new_AddKeys,old_AddKeys);
            o = C->GetMethodOffsetByName(OBFUSCATE("AddPoints"),1);
            if (o) HOOK_CHECK("RunSessionData","AddPoints",o,(void*)new_AddPoints,old_AddPoints);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("CharacterPower"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("UpdatePowers"),0);
            if (o) HOOK_CHECK("CharacterPower","UpdatePowers",o,(void*)new_UpdatePowers,old_UpdatePowers);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway.Systems"), OBFUSCATE("MainPowerSystem"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("UpdatePowers"),0);
            if (o) HOOK_CHECK("MainPowerSystem","UpdatePowers",o,(void*)new_MainUpdatePowers,old_MainUpdatePowers);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.RunnerCore.Character"), OBFUSCATE("FlyingState"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("FinishFlight"),0);
            if (o) HOOK_CHECK("FlyingState","FinishFlight",o,(void*)new_FinishFlight,old_FinishFlight);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway.Systems"), OBFUSCATE("MainReviveSystem"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("OnRevivedWithCurrency"),0);
            if (o) HOOK_CHECK("MainReviveSystem","OnRevivedWithCurrency",o,(void*)new_OnRevivedWithCurrency,old_OnRevivedWithCurrency);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway.Systems.Mocks"), OBFUSCATE("MockReviveSystem"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("OnRevivedWithCurrency"),0);
            if (o) HOOK_CHECK("MockReviveSystem","OnRevivedWithCurrency",o,(void*)new_MockRevivedWithCurrency,old_MockRevivedWithCurrency);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("GameScreenCoinCounter"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("HandleOnCoinsPickedUp"),0);
            if (o) HOOK_CHECK("GameScreenCoinCounter","HandleOnCoinsPickedUp",o,(void*)new_HandleCoinsPickedUp,old_HandleCoinsPickedUp);
        }
    }
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("GameScreenScoreCounter"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("HandleOnPointsEarned"),0);
            if (o) HOOK_CHECK("GameScreenScoreCounter","HandleOnPointsEarned",o,(void*)new_HandlePointsEarned,old_HandlePointsEarned);
        }
    }
    // ★ AD REMOVE — SYBO.Ads.AdManager.HasAdAvailable → always false
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Ads"), OBFUSCATE("AdManager"));
        if (C && C->thisclass) {
            DWORD o = C->GetMethodOffsetByName(OBFUSCATE("HasAdAvailable"), 1);
            if (o) HOOK_CHECK("AdManager","HasAdAvailable",o,(void*)new_HasAdAvailable,old_HasAdAvailable);
        }
    }
}

static void installPhase7() {
    // 1. UnityEngine.Object: m_CachedPtr field for liveness check (must be in 0x8..0x20)
    {
        auto C = new LoadClass(OBFUSCATE("UnityEngine"), OBFUSCATE("Object"));
        Il2CppClass1* klass = C ? C->thisclass : nullptr;
        if (klass) {
            g_Off_Obj_CachedPtr = C->GetFieldOffset(OBFUSCATE("m_CachedPtr"));
        }
        LOGI("[PlayerSize] Init UnityEngine.Object=%p m_CachedPtr=0x%lx",
             (void*)klass, (unsigned long)g_Off_Obj_CachedPtr);
        if (!klass || !isValidCachedPtrOffset(g_Off_Obj_CachedPtr)) {
            disablePlayerSize("UnityEngine.Object missing or invalid m_CachedPtr offset");
            return;
        }
    }

    // 2. UnityEngine.Component: get_transform()
    {
        auto C = new LoadClass(OBFUSCATE("UnityEngine"), OBFUSCATE("Component"));
        Il2CppClass1* klass = C ? C->thisclass : nullptr;
        if (klass) {
            DWORD oTr = C->GetMethodOffsetByName(OBFUSCATE("get_transform"), 0);
            if (oTr) fn_Component_get_transform = reinterpret_cast<void* (*)(void*)>(static_cast<uintptr_t>(oTr));
        }
        LOGI("[PlayerSize] Init UnityEngine.Component=%p get_transform=%p",
             (void*)klass, (void*)fn_Component_get_transform);
        if (!klass || !fn_Component_get_transform) {
            disablePlayerSize("Component.get_transform missing");
            return;
        }
    }

    // 3. UnityEngine.Transform: get_localScale_Injected(out Vector3) & set_localScale_Injected(ref Vector3)
    {
        auto C = new LoadClass(OBFUSCATE("UnityEngine"), OBFUSCATE("Transform"));
        Il2CppClass1* klass = C ? C->thisclass : nullptr;
        if (klass) {
            DWORD oGet = C->GetMethodOffsetByName(OBFUSCATE("get_localScale_Injected"), 1);
            DWORD oSet = C->GetMethodOffsetByName(OBFUSCATE("set_localScale_Injected"), 1);
            if (oGet) fn_Transform_get_localScale_Injected = reinterpret_cast<void (*)(void*, NativeVec3*)>(static_cast<uintptr_t>(oGet));
            if (oSet) fn_Transform_set_localScale_Injected = reinterpret_cast<void (*)(void*, const NativeVec3*)>(static_cast<uintptr_t>(oSet));
        }
        LOGI("[PlayerSize] Init UnityEngine.Transform=%p get_localScale_Injected=%p set_localScale_Injected=%p",
             (void*)klass, (void*)fn_Transform_get_localScale_Injected, (void*)fn_Transform_set_localScale_Injected);
        if (!klass || !fn_Transform_get_localScale_Injected || !fn_Transform_set_localScale_Injected) {
            disablePlayerSize("Transform localScale_Injected APIs missing");
            return;
        }
    }

    // 4. UnityEngine.Time: get_frameCount() for once-per-frame rate limiting
    {
        auto C = new LoadClass(OBFUSCATE("UnityEngine"), OBFUSCATE("Time"));
        Il2CppClass1* klass = C ? C->thisclass : nullptr;
        if (klass) {
            DWORD oFrm = C->GetMethodOffsetByName(OBFUSCATE("get_frameCount"), 0);
            if (oFrm) fn_Time_get_frameCount = reinterpret_cast<int (*)()>(static_cast<uintptr_t>(oFrm));
        }
        LOGI("[PlayerSize] Init UnityEngine.Time=%p get_frameCount=%p",
             (void*)klass, (void*)fn_Time_get_frameCount);
    }

    // 5. SYBO.Subway.CharacterInfo helpers + System.Type via il2cpp_class_get_type + OnDestroy
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("CharacterInfo"));
        Il2CppClass1* klass = C ? C->thisclass : nullptr;
        DWORD oDst = 0;
        if (klass) {
            g_Off_CI_IsAssigned = C->GetFieldOffset(OBFUSCATE("_isCharacterIdAssigned"));
            DWORD oMain = C->GetMethodOffsetByName(OBFUSCATE("get_IsMainCharacter"), 0);
            DWORD oMot  = C->GetMethodOffsetByName(OBFUSCATE("get_Motor"), 0);
            DWORD oGfx  = C->GetMethodOffsetByName(OBFUSCATE("get_Graphics"), 0);
            oDst        = C->GetMethodOffsetByName(OBFUSCATE("OnDestroy"), 0);
            if (oMain) fn_CI_get_IsMainCharacter = reinterpret_cast<bool (*)(void*)>(static_cast<uintptr_t>(oMain));
            if (oMot)  fn_CI_get_Motor           = reinterpret_cast<void* (*)(void*)>(static_cast<uintptr_t>(oMot));
            if (oGfx)  fn_CI_get_Graphics        = reinterpret_cast<void* (*)(void*)>(static_cast<uintptr_t>(oGfx));

            void* h = dlopen(OBFUSCATE("libil2cpp.so"), 4);
            if (h) {
                using class_get_type_t = const Il2CppType1* (*)(Il2CppClass1*);
                using type_get_obj_t   = void* (*)(const Il2CppType1*);
                auto fn_class_get_type = reinterpret_cast<class_get_type_t>(dlsym(h, OBFUSCATE("il2cpp_class_get_type")));
                auto fn_type_get_obj   = reinterpret_cast<type_get_obj_t>(dlsym(h, OBFUSCATE("il2cpp_type_get_object")));
                if (fn_class_get_type && fn_type_get_obj) {
                    const Il2CppType1* ciType = fn_class_get_type(klass);
                    if (ciType) {
                        g_CharacterInfoSystemType = fn_type_get_obj(ciType);
                    }
                }
            }
        }
        LOGI("[PlayerSize] Init CharacterInfo=%p _isCharacterIdAssigned=0x%lx get_IsMain=%p get_Motor=%p get_Gfx=%p OnDestroy=%p sysType=%p",
             (void*)klass, (unsigned long)g_Off_CI_IsAssigned,
             (void*)fn_CI_get_IsMainCharacter, (void*)fn_CI_get_Motor,
             (void*)fn_CI_get_Graphics, (void*)(uintptr_t)oDst, g_CharacterInfoSystemType);
        if (!klass || !fn_CI_get_IsMainCharacter || !fn_CI_get_Graphics || !g_CharacterInfoSystemType) {
            disablePlayerSize("CharacterInfo resolution failed");
            return;
        }
        if (oDst) HOOK_CHECK("CharacterInfo", "OnDestroy", oDst, (void*)new_CI_OnDestroy, old_CI_OnDestroy);
    }

    // 6. SYBO.Subway.Systems.MainCharacterSystem: Setup, RegisterCharacter, RemoveCharacter, get_MainCharacter
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway.Systems"), OBFUSCATE("MainCharacterSystem"));
        Il2CppClass1* klass = C ? C->thisclass : nullptr;
        DWORD oSet = 0, oReg = 0, oRem = 0;
        if (klass) {
            DWORD oGet = C->GetMethodOffsetByName(OBFUSCATE("get_MainCharacter"), 0);
            oSet       = C->GetMethodOffsetByName(OBFUSCATE("Setup"), 0);
            oReg       = C->GetMethodOffsetByName(OBFUSCATE("RegisterCharacter"), 2);
            oRem       = C->GetMethodOffsetByName(OBFUSCATE("RemoveCharacter"), 1);
            if (oGet) fn_MCS_get_MainCharacter = reinterpret_cast<void* (*)(void*)>(static_cast<uintptr_t>(oGet));
        }
        LOGI("[PlayerSize] Init MainCharacterSystem=%p get_MainCharacter=%p Setup=%p Register=%p Remove=%p",
             (void*)klass, (void*)fn_MCS_get_MainCharacter,
             (void*)(uintptr_t)oSet, (void*)(uintptr_t)oReg, (void*)(uintptr_t)oRem);
        if (!klass || !fn_MCS_get_MainCharacter || (!oSet && !oReg)) {
            disablePlayerSize("MainCharacterSystem APIs missing");
            return;
        }
        if (oSet) HOOK_CHECK("MainCharacterSystem", "Setup", oSet, (void*)new_MCS_Setup, old_MCS_Setup);
        if (oReg) HOOK_CHECK("MainCharacterSystem", "RegisterCharacter", oReg, (void*)new_MCS_RegisterCharacter, old_MCS_RegisterCharacter);
        if (oRem) HOOK_CHECK("MainCharacterSystem", "RemoveCharacter", oRem, (void*)new_MCS_RemoveCharacter, old_MCS_RemoveCharacter);
    }

    // 7. SYBO.Subway.CharacterGraphicsController: _info, get_ModelGraphics, lifecycle hooks
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("CharacterGraphicsController"));
        Il2CppClass1* klass = C ? C->thisclass : nullptr;
        DWORD oRep = 0, oAss = 0, oStr = 0, oRev = 0;
        if (klass) {
            g_Off_CGC_Info = C->GetFieldOffset(OBFUSCATE("_info"));
            DWORD oMod = C->GetMethodOffsetByName(OBFUSCATE("get_ModelGraphics"), 0);
            oRep       = C->GetMethodOffsetByName(OBFUSCATE("ReparentGraphics"), 0);
            oAss       = C->GetMethodOffsetByName(OBFUSCATE("AssignCharacterOutfit"), 2);
            oStr       = C->GetMethodOffsetByName(OBFUSCATE("OnStartRunTransition"), 0);
            oRev       = C->GetMethodOffsetByName(OBFUSCATE("OnRevive"), 0);
            if (oMod) fn_CGC_get_ModelGraphics = reinterpret_cast<void* (*)(void*)>(static_cast<uintptr_t>(oMod));
        }
        LOGI("[PlayerSize] Init CharacterGraphicsController=%p _info=0x%lx get_ModelGraphics=%p Reparent=%p Outfit=%p StartRun=%p Revive=%p",
             (void*)klass, (unsigned long)g_Off_CGC_Info, (void*)fn_CGC_get_ModelGraphics,
             (void*)(uintptr_t)oRep, (void*)(uintptr_t)oAss,
             (void*)(uintptr_t)oStr, (void*)(uintptr_t)oRev);
        if (!klass || g_Off_CGC_Info == 0 || !fn_CGC_get_ModelGraphics) {
            disablePlayerSize("CharacterGraphicsController APIs missing");
            return;
        }
        if (oRep) HOOK_CHECK("CharacterGraphicsController", "ReparentGraphics", oRep, (void*)new_CGC_ReparentGraphics, old_CGC_ReparentGraphics);
        if (oAss) HOOK_CHECK("CharacterGraphicsController", "AssignCharacterOutfit", oAss, (void*)new_CGC_AssignCharacterOutfit, old_CGC_AssignCharacterOutfit);
        if (oStr) HOOK_CHECK("CharacterGraphicsController", "OnStartRunTransition", oStr, (void*)new_CGC_OnStartRunTransition, old_CGC_OnStartRunTransition);
        if (oRev) HOOK_CHECK("CharacterGraphicsController", "OnRevive", oRev, (void*)new_CGC_OnRevive, old_CGC_OnRevive);
    }

    // 8. SYBO.Subway.CharacterGraphics: per-frame Update hook (covers lobby idle + paused + active runs)
    {
        auto C = new LoadClass(OBFUSCATE("SYBO.Subway"), OBFUSCATE("CharacterGraphics"));
        Il2CppClass1* klass = C ? C->thisclass : nullptr;
        DWORD oUpd = 0;
        if (klass) {
            oUpd = C->GetMethodOffsetByName(OBFUSCATE("Update"), 0);
        }
        LOGI("[PlayerSize] Init CharacterGraphics=%p Update=%p",
             (void*)klass, (void*)(uintptr_t)oUpd);
        if (!klass || !oUpd) {
            disablePlayerSize("CharacterGraphics.Update missing");
            return;
        }
        HOOK_CHECK("CharacterGraphics", "Update", oUpd, (void*)new_CG_Update, old_CG_Update);
    }

    LOGI("[PlayerSize] Initialized OK");
}

void* hack_thread(void*) {
    g_BootStep = 3;
    while (!isLibraryLoaded(LIB)) sleep(1);
    sleep(2);

    while (!SecurityGuard::isReadyForHooks()) {
        sleep(1);
    }
    g_BootStep = 4;

    g_BootStep = 5;
    if (safeModeFileExists()) { g_BootStep = 14; return nullptr; }
    if (previousStartupCrashed()) { unlink(g_StartupFlagPath.c_str()); g_BootStep = 14; return nullptr; }
    markStartupPending();

    g_BootStep = 6;  installPhase1(); usleep(500*1000);
    g_BootStep = 7;  installPhase2(); usleep(500*1000);
    g_BootStep = 8;  installPhase3(); usleep(500*1000);
    g_BootStep = 9;  installPhase4(); usleep(500*1000);
    g_BootStep = 10; installPhase5(); usleep(500*1000);
    g_BootStep = 11; installPhase6(); usleep(500*1000);
    g_BootStep = 12; installPhase7(); usleep(200*1000);

    if (!SecurityGuard::isReadyForHooks()) {
        resetAllFeaturesOnLockdown();
        markStartupComplete();
        _exit(1);
    }

    g_BootStep = 13;
    RenderHook();

    pthread_t hb;
    pthread_create(&hb, nullptr, heartbeat_thread, nullptr);

    g_BootStep = 14;
    LOGI("ALL HOOKS INSTALLED — startup complete.");
    return nullptr;
}

// ================================================================
//  FEATURE LIST — REORDERED as requested
// ================================================================
jobjectArray GetFeatureList(JNIEnv* env, jobject) {
    if (!SecurityGuard::verifyPathFeatureGate(env)) {
        return (jobjectArray) env->NewObjectArray(0, env->FindClass(OBFUSCATE("java/lang/String")), env->NewStringUTF(""));
    }
    jobjectArray ret;
    const char* features[] = {
        // ===== MAIN TAB =====
        OBFUSCATE("800_ButtonOnOff_Simple Mode"),
        OBFUSCATE("801_ButtonOnOff_Max Mode"),
        OBFUSCATE("802_ButtonOnOff_Ultra Max Mode"),
        OBFUSCATE("803_ButtonOnOff_Reset All Features"),
        OBFUSCATE("992_SmallTextView_<br><br><font color='#3DDB87'><b>Simple Mode</b></font> = Auto Revive + Extra Coins + Unlimited Coins + Free Shipping + Jump 35<br><br><font color='#3DDB87'><b>Max Mode</b></font> = Simple + God Mode, Max Jump, Infinite Powerup, Fast Lane<br><br><font color='#3DDB87'><b>Ultra Max Mode</b></font> = Max + Chams, No Gravity, Follow Camera, Wall Hack, No Impact, Extra Score, Extra Key, Freeze Train"),

        // ===== 2. SHOP =====
        OBFUSCATE("Category_Shop"),
        OBFUSCATE("110_Toggle_Unlimited Coins"),
        OBFUSCATE("150_Toggle_Free Shipping"),
        OBFUSCATE("151_SeekBar_Extra Coins_0_9999"),
        OBFUSCATE("152_SeekBar_Extra Keys_0_9999"),
        OBFUSCATE("153_SeekBar_Extra Score_0_9999"),
        OBFUSCATE("154_Toggle_Revive Reward"),

        // ===== 3. SAFETY =====
        OBFUSCATE("Category_Safety"),
        OBFUSCATE("108_Toggle_God Mode"),
        OBFUSCATE("132_Toggle_No Impact"),
        OBFUSCATE("131_Toggle_Wall Hack"),
        OBFUSCATE("996_SmallTextView_⚠ Enable Wall Hack before game starts"),
        OBFUSCATE("104_Toggle_Auto Revive"),

        // ===== 4. PLAYER =====
        OBFUSCATE("Category_Player"),
        OBFUSCATE("102_SeekBar_Max Jumps_0_999"),
        OBFUSCATE("103_SeekBar_Jump Height_0_200"),
        OBFUSCATE("130_Toggle_Low Gravity"),
        OBFUSCATE("993_SmallTextView_<font color='#8D8F99'>⚠ Use 'Follow Camera' for better view. </font><font color='#3DDB87'><u>Click here</u></font>"),
        OBFUSCATE("133_Toggle_Freeze Player"),
        OBFUSCATE("134_SeekBar_Air Jump_0_200"),
        OBFUSCATE("160_SeekBar_Player Speed_0_200"),
        OBFUSCATE("162_SeekBar_Player Size_50_200_100"),

        // ===== 5. POWER =====
        OBFUSCATE("Category_Power"),
        OBFUSCATE("140_Toggle_Infinite Powerup"),
        OBFUSCATE("145_SeekBar_Power Duration_0_999"),
        OBFUSCATE("141_Toggle_Infinite Jetpack"),
        OBFUSCATE("106_Toggle_Fast Lane"),
        OBFUSCATE("135_Toggle_Hide Jetpack"),
        OBFUSCATE("136_Toggle_Hide Pogo"),
        OBFUSCATE("137_Toggle_Hide Magnet"),
        OBFUSCATE("138_Toggle_Hide Board"),

        // ===== 6. SCORE =====
        OBFUSCATE("Category_Score"),
        OBFUSCATE("107_SeekBar_Score Boost_0_999"),
        OBFUSCATE("143_Toggle_Freeze Coins"),
        OBFUSCATE("144_Toggle_Freeze Score"),

        // ===== 7. CAMERA =====
        OBFUSCATE("Category_Camera"),
        OBFUSCATE("161_Spinner_Camera Mode_Normal,Follow Camera,Stop Follow Camera"),

        // ===== 8. WORLD =====
        OBFUSCATE("Category_World"),
        OBFUSCATE("142_Toggle_Freeze Trains"),

        // ===== 9. CHAMS =====
        OBFUSCATE("Category_Chams"),
        OBFUSCATE("119_Toggle_Enable Chams"),
        OBFUSCATE("126_Spinner_Shader Target_Trains Only,All Objects"),
        OBFUSCATE("125_Spinner_Color Preset_Green Blue,Neon Red,Cyan Pink"),
        OBFUSCATE("121_Toggle_Rainbow Visible"),
    };
    int n = (int)(sizeof(features)/sizeof(features[0]));
    ret = (jobjectArray) env->NewObjectArray(n, env->FindClass(OBFUSCATE("java/lang/String")), env->NewStringUTF(""));
    for (int i = 0; i < n; i++) env->SetObjectArrayElement(ret, i, env->NewStringUTF(features[i]));
    return ret;
}

// ================================================================
//  FEATURE CHANGES — with updated MODE logic
// ================================================================
void Changes(JNIEnv* env, jclass, jobject ctx, jint featNum, jstring, jint value, jlong, jboolean boolean, jstring) {
    if (!SecurityGuard::verifyPathToggle(env, ctx, featNum)) {
        resetAllFeaturesOnLockdown();
        return;
    }
    switch (featNum) {
        case 102: g_JumpLimit.store(value);        break;
        case 103: g_JumpHeight.store(value);       break;
        case 104: g_AutoRevive.store(boolean);     break;
        case 106: g_FastLaneChange.store(boolean); break;
        case 107: g_ScoreMultiplier.store(value);  break;
        case 108: g_NoCollision.store(boolean);    break;
        case 110: g_UnlimitedCoins.store(boolean); break;
        case 130: g_NoGravity.store(boolean);            break;
        case 131: g_NoWall.store(boolean);               break;
        case 132: g_NoImpact.store(boolean);             break;
        case 133: g_FreezeCharacter.store(boolean);      break;
        case 134: g_AirJumpHeight.store(value);          break;
        case 135: g_HideJetpack.store(boolean);          break;
        case 136: g_HidePogostick.store(boolean);        break;
        case 137: g_HideMagnet.store(boolean);           break;
        case 138: g_HideHoverboard.store(boolean);       break;
        case 140: g_UnlimitedPowerTime.store(boolean);   break;
        case 141: g_UnlimitedJetpackTime.store(boolean); break;
        case 142: g_StopTrains.store(boolean);           break;
        case 143: g_FreezeCoins.store(boolean);          break;
        case 144: g_FreezeScore.store(boolean);          break;
        case 145: g_PowerDuration.store(value);          break;
        case 150: g_UnlimitedShop.store(boolean); applyIsIAPPatch(boolean); break;
        case 151: g_AddCoinsBonus.store(value);          break;
        case 152: g_AddKeysBonus.store(value);           break;
        case 153: g_AddScoreBonus.store(value);          break;
        case 154: g_ReviveReward.store(boolean);         break;
        case 160: g_CharacterSpeed.store(value);         break;
        case 161: g_CameraMode.store(value);             break;
        case 162: g_PlayerSizePercent.store(clampPlayerSizePercent(value)); break;
        case 119: g_ChamsEnabled = boolean;     break;
        case 125: setColorPreset(value);        break;
        case 126: setShaderPreset(value);       break;
        case 121: enableRainbow = boolean;      break;

        // ============================================================
        // SIMPLE MODE (800)
        //   Auto Revive + Extra Coins + Unlimited Coins + Free Shipping
        //   + Jump Height 35 (internally 5, hook adds +30)
        // ============================================================
        case 800: {
            g_AutoRevive.store(boolean);
            g_UnlimitedCoins.store(boolean);
            g_UnlimitedShop.store(boolean);
            if (boolean) {
                applyIsIAPPatch(true);
                g_JumpHeight.store(5);       // slider displays 35, game = 35
                g_AddCoinsBonus.store(9999); // Extra Coins
            } else {
                applyIsIAPPatch(false);
                g_JumpHeight.store(0);
                g_AddCoinsBonus.store(0);
            }
        } break;

        // ============================================================
        // MAX MODE (801) = Simple + God Mode + Max Jump + Infinite Powerup + Fast Lane
        // ============================================================
        case 801: {
            g_AutoRevive.store(boolean);
            g_UnlimitedCoins.store(boolean);
            g_UnlimitedShop.store(boolean);
            g_NoCollision.store(boolean);
            g_FastLaneChange.store(boolean);
            g_UnlimitedPowerTime.store(boolean);
            if (boolean) {
                applyIsIAPPatch(true);
                g_JumpHeight.store(5);         // game 35
                g_AddCoinsBonus.store(9999);
                g_JumpLimit.store(999);        // Max Jumps
                g_PowerDuration.store(999);    // Infinite Powerup duration
            } else {
                applyIsIAPPatch(false);
                g_JumpHeight.store(0);
                g_AddCoinsBonus.store(0);
                g_JumpLimit.store(0);
                g_PowerDuration.store(0);
            }
        } break;

        // ============================================================
        // ULTRA MAX MODE (802) = Max + Chams, No Gravity, Follow Camera,
        //                        Wall Hack, No Impact, Extra Score, Extra Key, Freeze Train
        // ============================================================
        case 802: {
            g_AutoRevive.store(boolean);
            g_UnlimitedCoins.store(boolean);
            g_UnlimitedShop.store(boolean);
            g_NoCollision.store(boolean);
            g_FastLaneChange.store(boolean);
            g_UnlimitedPowerTime.store(boolean);
            g_NoGravity.store(boolean);
            g_NoWall.store(boolean);
            g_NoImpact.store(boolean);
            g_StopTrains.store(boolean);
            g_ChamsEnabled = boolean;
            g_CameraMode.store(boolean ? 1 : 0);
            if (boolean) {
                applyIsIAPPatch(true);
                g_JumpHeight.store(5);        // game 35
                g_AddCoinsBonus.store(9999);
                g_JumpLimit.store(999);
                g_PowerDuration.store(999);
                g_AddScoreBonus.store(9999);
                g_AddKeysBonus.store(9999);
            } else {
                applyIsIAPPatch(false);
                g_JumpHeight.store(0);
                g_AddCoinsBonus.store(0);
                g_JumpLimit.store(0);
                g_PowerDuration.store(0);
                g_AddScoreBonus.store(0);
                g_AddKeysBonus.store(0);
            }
        } break;

        // ============================================================
        // RESET ALL (803)
        // ============================================================
        case 803: {
            g_AutoRevive.store(false); g_FastLaneChange.store(false);
            g_UnlimitedCoins.store(false); g_NoCollision.store(false);
            g_JumpLimit.store(0); g_JumpHeight.store(0);
            g_PowerDuration.store(0); g_ScoreMultiplier.store(0);
            g_NoImpact.store(false); g_NoGravity.store(false);
            g_FreezeCharacter.store(false);
            g_CharacterSpeed.store(0); g_AirJumpHeight.store(0);
            g_PlayerSizePercent.store(100);
            g_CameraMode.store(0);
            g_NoWall.store(false); g_HideJetpack.store(false);
            g_HidePogostick.store(false); g_HideMagnet.store(false);
            g_HideHoverboard.store(false); g_StopTrains.store(false);
            g_AddCoinsBonus.store(0); g_AddKeysBonus.store(0);
            g_AddScoreBonus.store(0);
            g_UnlimitedPowerTime.store(false);
            g_UnlimitedJetpackTime.store(false);
            g_ReviveReward.store(false); g_FreezeCoins.store(false);
            g_FreezeScore.store(false);
            g_ChamsEnabled = false;
            if (g_UnlimitedShop.load()) {
                g_UnlimitedShop.store(false);
                applyIsIAPPatch(false);
            }
        } break;

        default: break;
    }
}

extern "C" JNIEXPORT void JNICALL Java_com_android_support_Menu_Draw(JNIEnv*, jclass, jobject, jobject) { }
extern "C" JNIEXPORT void JNICALL Java_com_android_support_Menu_SetTeleportTargetNorm(JNIEnv*, jclass, jfloat, jfloat) { }
extern "C" JNIEXPORT jboolean JNICALL Java_com_android_support_Menu_GetTeleportEnabled(JNIEnv*, jclass) { return JNI_FALSE; }
extern "C" JNIEXPORT jboolean JNICALL Java_com_android_support_Menu_IsSmoothTeleportActive(JNIEnv*, jclass) { return JNI_FALSE; }
extern "C" JNIEXPORT void JNICALL Java_com_android_support_Main_setNativeCrashDir(JNIEnv*, jclass, jstring) { }

__attribute__((constructor))
void lib_main() {
    g_BootStep = 0;
    initLogging();
    g_BootStep = 2;
    installCrashHandler();
    SecurityGuard::registerLockdownCallback(resetAllFeaturesOnLockdown);
    pthread_t ptid;
    pthread_create(&ptid, NULL, hack_thread, NULL);
}