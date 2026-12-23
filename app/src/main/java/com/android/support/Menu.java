//Please don't replace listeners with lambda!

package com.android.support;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.text.Editable;
import android.text.Html;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.DigitsKeyListener;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.view.ViewParent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import android.os.Looper;

import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS;

public class Menu {

    public static final String TAG = "Mod_Menu";

    // ---- ModX Lab Website Dark Palette Tokens ----
    int COLOR_ACCENT      = ModxTheme.ACCENT;
    int COLOR_ACCENT_2    = ModxTheme.ACCENT_PRESS;
    int COLOR_ACCENT_3    = ModxTheme.ACCENT_HOVER;
    int COLOR_SUCCESS     = ModxTheme.SUCCESS;
    int COLOR_DANGER      = ModxTheme.DANGER;

    int COLOR_BG_TOP      = ModxTheme.PAGE;
    int COLOR_BG_BOTTOM   = ModxTheme.PAGE;
    int COLOR_CARD        = ModxTheme.CARD;
    int COLOR_CARD_HI     = ModxTheme.CARD_HOVER;
    int COLOR_CARD_BORDER = ModxTheme.LINE;
    int COLOR_TRACK       = ModxTheme.CONTROL;
    int COLOR_SLIDER_TRACK = ModxTheme.CONTROL_STROKE;
    int COLOR_TEXT_MUTED  = ModxTheme.MUTED;
    int BTN_GRAD_1        = ModxTheme.ACCENT;
    int BTN_GRAD_2        = ModxTheme.ACCENT_PRESS;

    // Legacy refs
    int TEXT_COLOR            = ModxTheme.ACCENT;
    int TEXT_COLOR_2          = ModxTheme.FG;
    int BTN_COLOR             = ModxTheme.ACCENT;
    int MENU_BG_COLOR         = ModxTheme.PAGE;
    int MENU_FEATURE_BG_COLOR = ModxTheme.CARD;
    int BORDER_COLOR          = ModxTheme.LINE;

    int ToggleON  = ModxTheme.ACCENT;
    int ToggleOFF = ModxTheme.MUTED;
    int BtnON     = ModxTheme.ACCENT;
    int BtnOFF    = ModxTheme.MUTED;
    int CategoryBG    = ModxTheme.SURFACE;
    int SeekBarColor  = ModxTheme.ACCENT;
    int SeekBarProgressColor = ModxTheme.ACCENT;
    int CheckBoxColor = ModxTheme.ACCENT;
    int RadioColor    = ModxTheme.ACCENT;
    int CollapseColor = ModxTheme.CARD;
    String NumberTxtColor = ModxTheme.hex6(ModxTheme.ACCENT);

    // ---- Default menu / window dimensions ----
    private static final int   POS_X       = 5;
    private static final int   POS_Y       = 100;
    private static final int   MENU_WIDTH  = 272;
    private static final int   MENU_HEIGHT = 352;
    private static final float MENU_CORNER = ModxTheme.RADIUS_DP;
    private static final float ICON_SIZE   = 65f;
    private static final float ICON_ALPHA  = 1f;

    // ---- Crisp card frame ----
    private static final int   BORDER_DP = 1;
    private static final float ICON_CORNER_FRACTION = 0.26f;

    // ---- Responsive / resize settings ----
    private static final boolean SHOW_TAB_ICONS = true;      // false = text-only tabs
    private static final int   MIN_MENU_WIDTH_DP  = 160;
    private static final int   MIN_MENU_HEIGHT_DP = 180;
    private static final float MIN_SCALE_FACTOR = 0.62f;
    private static final float MAX_SCALE_FACTOR = 1.15f;

    private ResizeGripView resizeHandle;
    private ModxTheme.MenuScaleTokens currentTokens = null;
    private float currentScale = 1.0f;
    private boolean compactMode = false;
    private int lastSidebarW = -1;
    private int lastScaledW = -1;
    private int lastScaledH = -1;
    private boolean lastScaledLoggedIn = false;

    RelativeLayout mCollapsed, mRootContainer;
    LinearLayout   mExpanded, mCollapse;
    WindowManager             mWindowManager;
    WindowManager.LayoutParams vmParams;
    ImageView  startimage;
    FrameLayout rootFrame;
    FrameLayout menuFrame;

    private FrameLayout sidebarFrame;
    private LinearLayout sidebarLayout;
    private FrameLayout contentStage;
    private LinearLayout contentLayout;
    private ScrollView sidebarScroll;
    private ScrollView contentScrollView;
    private HashMap<String, LinearLayout> categoryViewsMap;
    private ArrayList<String> categoryNames;
    private final ArrayList<String> defaultCategoryOrder = new ArrayList<String>();
    private LinearLayout mainContainer;
    
    // Header views — hidden on login screen, shown after login
    private View mHeaderView = null;
    private View mShimmerView = null;
    private TitanicTextView mTitleView = null;
    private Titanic mTitleTitanic = null;
    private View mTitleDot = null;
    private FrameLayout mSettingsBox = null;
    private ImageView mSettingsIcon = null;
    private View mShimmerViewRef = null;
    private float mCurrentHueF = 162f;
    private TextView mSubTitleView = null;
    private LinearLayout mMinimizeBtn = null;
    private ImageView mMinimizeIcon = null;
    private TextView mMinimizeLabel = null;
    private LinearLayout mHideBtn = null;
    private ImageView mHideIcon = null;
    private TextView mHideLabel = null;
    private View mHideHoldProgress = null;
    private TextView mMenuToastView = null;
    private Runnable mMenuToastHideRunnable = null;
    private int mColorPickerOriginalColor = 0;

    // ===== Feature A: Tab & Item reorder (long-press + drag) =====
    private static final int ITEM_DRAG_GROUP_FIXED   = 0;
    private static final int ITEM_DRAG_GROUP_MODE    = 1;
    private static final int ITEM_DRAG_GROUP_FEATURE = 2;

    private static final class ItemDragMeta {
        final int featNum;
        final int dragGroup;
        final String tabName;

        ItemDragMeta(int featNum, int dragGroup, String tabName) {
            this.featNum = featNum;
            this.dragGroup = dragGroup;
            this.tabName = tabName;
        }
    }

    private ImageView mResetTabOrderIcon = null;
    private DragReorderController tabReorderController = null;
    private DragReorderController itemReorderController = null;
    private final HashMap<View, ItemDragMeta> mItemDragMetaMap = new HashMap<View, ItemDragMeta>();
    private final WeakHashMap<View, Boolean> mDragIgnoredViews = new WeakHashMap<View, Boolean>();
    private final HashMap<String, ArrayList<View>> defaultCategoryItemViews = new HashMap<String, ArrayList<View>>();
    private boolean sidebarWinDragActive = false;
    private float sidebarWinDownRawX = 0f;
    private float sidebarWinDownRawY = 0f;
    private int sidebarWinStartX = 0;
    private int sidebarWinStartY = 0;
    private Runnable sidebarWinDragLongPressRunnable = null;

    // ===== Feature B: Focus mode =====
    private boolean focusMode = false;
    private ValueAnimator focusAnimator = null;
    private int cachedHeaderFullHeight = 0;
    private int cachedFooterFullHeight = 0;
    private FrameLayout mFocusToggleBtn = null;
    private ImageView mFocusToggleIcon = null;
    private LinearLayout mFocusMiniPill = null;
    private View mFocusPillGripWrap = null;
    private ImageView mFocusPillGripIcon = null;
    private View.OnTouchListener mFocusPillDragListener = null;
    private FrameLayout mFocusPillExitBtn = null;
    private ImageView mFocusPillExitIcon = null;
    private FrameLayout mFocusPillMinBtn = null;
    private ImageView mFocusPillMinIcon = null;
    private FrameLayout mFocusPillHideBtn = null;
    private ImageView mFocusPillHideIcon = null;
    private View mFocusPillHideProgress = null;
    private FocusTopFadeView mFocusTopFade = null;
    private FrameLayout mFocusLogoBox = null;
    private TitanicTextView mFocusLogoView = null;
    private Titanic mFocusLogoTitanic = null;
    private Typeface mFocusLogoTypeface = null;
    private boolean mFocusLogoTypefaceLoaded = false;
    private CoachMarkOverlay mCoachOverlay = null;
    private Runnable mCoachAutoStartRunnable = null;
    private ImageView mShowTutorialIcon = null;
    private MultiTouchDelegate mFocusPillTouchDelegate = null;
    private int mLastAppliedFocusTopInset = -1;
    private final Rect mFocusPillTmpRect = new Rect();
    private View mFirstCardSafeTarget = null;
    private int mFirstCardSafeAddedR = 0;

    // ===== Feature C: Reset All immediate + 8s UNDO snackbar =====
    private static final long UNDO_TIMEOUT_MS = 8000L;
    private UndoSnackbarLayout mUndoSnackbar = null;
    private TextView mUndoMsgView = null;
    private TextView mUndoBtnView = null;
    private View mUndoProgressView = null;
    private MenuResetSnapshot mPendingResetUndo = null;
    private Runnable mUndoTimeoutRunnable = null;

    // ===== Teleport Pad touch overlay =====
    private View tpPadView = null;
    private WindowManager tpPadWindowManager = null;
    private WindowManager.LayoutParams tpPadParams = null;

    public static Menu instance = null;
    public static native boolean IsSmoothTeleportActive();

    private Typeface fontRegular;
    private Typeface fontMedium;
    private Typeface fontBold;

    // base (unscaled) text size + padding for every scaled TextView
    private final WeakHashMap<TextView, float[]> textBase = new WeakHashMap<TextView, float[]>();
    private final ArrayList<TabHolder> tabHolders = new ArrayList<TabHolder>();
    private final ArrayList<ArrayAdapter<String>> spinnerAdapters = new ArrayList<ArrayAdapter<String>>();
    // ================================================================
    // Mode Preset Specification (matches Main.cpp cases 800 / 801 / 802)
    // Edit this single table to customize Simple / Max / Ultra Max.
    // Max is a strict superset of Simple; Ultra Max is a strict superset of Max.
    // ================================================================
    private static final int MODE_SIMPLE = 800;
    private static final int MODE_MAX    = 801;
    private static final int MODE_ULTRA  = 802;
    private static final int MODE_RESET  = 803;

    private static final int PRESET_TOGGLE  = 1;
    private static final int PRESET_SEEKBAR = 2;
    private static final int PRESET_SPINNER = 3;
    private static final int PRESET_COLOR   = 4;

    private static final class PresetItem {
        final int featNum;
        final int type;
        final int onValue;
        final int offValue;

        PresetItem(int featNum, int type, int onValue, int offValue) {
            this.featNum  = featNum;
            this.type     = type;
            this.onValue  = onValue;
            this.offValue = offValue;
        }
    }

    private static final PresetItem[] SIMPLE_PRESET_ITEMS = new PresetItem[] {
        new PresetItem(104, PRESET_TOGGLE,  1,    0), // Auto Revive
        new PresetItem(110, PRESET_TOGGLE,  1,    0), // Unlimited Coins
        new PresetItem(150, PRESET_TOGGLE,  1,    0), // Free Shipping
        new PresetItem(103, PRESET_SEEKBAR, 5,    0), // Jump Height (displays 35)
        new PresetItem(151, PRESET_SEEKBAR, 9999, 0)  // Extra Coins
    };

    private static final PresetItem[] MAX_EXTRA_ITEMS = new PresetItem[] {
        new PresetItem(108, PRESET_TOGGLE,  1,   0), // God Mode
        new PresetItem(106, PRESET_TOGGLE,  1,   0), // Fast Lane
        new PresetItem(140, PRESET_TOGGLE,  1,   0), // Infinite Powerup
        new PresetItem(102, PRESET_SEEKBAR, 999, 0), // Max Jumps
        new PresetItem(145, PRESET_SEEKBAR, 999, 0)  // Power Duration
    };

    private static final PresetItem[] ULTRA_EXTRA_ITEMS = new PresetItem[] {
        new PresetItem(130, PRESET_TOGGLE,  1,    0), // Low Gravity
        new PresetItem(131, PRESET_TOGGLE,  1,    0), // Wall Hack
        new PresetItem(132, PRESET_TOGGLE,  1,    0), // No Impact
        new PresetItem(142, PRESET_TOGGLE,  1,    0), // Freeze Trains
        new PresetItem(119, PRESET_TOGGLE,  1,    0), // Enable Chams
        new PresetItem(161, PRESET_SPINNER, 1,    0), // Camera Mode -> Follow Camera (1)
        new PresetItem(152, PRESET_SEEKBAR, 9999, 0), // Extra Keys
        new PresetItem(153, PRESET_SEEKBAR, 9999, 0)  // Extra Score
    };

    private static PresetItem[] concatPresetItems(PresetItem[]... groups) {
        int total = 0;
        for (PresetItem[] g : groups) total += g.length;
        PresetItem[] out = new PresetItem[total];
        int idx = 0;
        for (PresetItem[] g : groups) {
            System.arraycopy(g, 0, out, idx, g.length);
            idx += g.length;
        }
        return out;
    }

    private static LinkedHashMap<Integer, PresetItem[]> buildModePresets() {
        LinkedHashMap<Integer, PresetItem[]> map = new LinkedHashMap<Integer, PresetItem[]>();
        map.put(MODE_SIMPLE, SIMPLE_PRESET_ITEMS);
        map.put(MODE_MAX,    concatPresetItems(SIMPLE_PRESET_ITEMS, MAX_EXTRA_ITEMS));
        map.put(MODE_ULTRA,  concatPresetItems(SIMPLE_PRESET_ITEMS, MAX_EXTRA_ITEMS, ULTRA_EXTRA_ITEMS));
        return map;
    }

    private static final LinkedHashMap<Integer, PresetItem[]> MODE_PRESETS = buildModePresets();
    private static final int[] MODE_FEATNUMS = { MODE_SIMPLE, MODE_MAX, MODE_ULTRA };

    private static boolean isResetByNative803(int featNum) {
        switch (featNum) {
            case 102: case 103: case 104: case 106: case 107: case 108:
            case 110: case 119: case 130: case 131: case 132: case 133:
            case 134: case 135: case 136: case 137: case 138: case 140:
            case 141: case 142: case 143: case 144: case 145: case 150:
            case 151: case 152: case 153: case 154: case 160: case 161:
            case 162:
                return true;
            default:
                return false;
        }
    }

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private int mProgrammaticDepth = 0;

    private boolean isProgrammaticUpdate() {
        return mProgrammaticDepth > 0;
    }

    private void beginProgrammaticUpdate() {
        mProgrammaticDepth++;
    }

    private void endProgrammaticUpdate() {
        if (mProgrammaticDepth > 0) {
            mProgrammaticDepth--;
        }
    }

    private Runnable showMenuRunnable = null;
    private Runnable subGuardRunnable = null;
    private int subGuardChecks = 0;
    private boolean mSyncingTpMarkers = false;

    // ===== Mode buttons mutual exclusion =====
    private static class ModeButtonHolder {
        int featNum;
        String name;
        LinearLayout row;
        FrameLayout checkCircle;
        ImageView checkGlyph;
        LinearLayout titleRow;
        TextView titleView;
        TextView summaryView;
        TextView badgeView;
        boolean[] state;
    }
    private final HashMap<Integer, ModeButtonHolder> mModeButtons =
            new HashMap<Integer, ModeButtonHolder>();

    private static class OtherButtonOnOffHolder {
        int featNum;
        String name;
        Button button;
        boolean[] state;
        boolean defaultVal;
    }
    private final HashMap<Integer, OtherButtonOnOffHolder> mOtherButtonOnOffs =
            new HashMap<Integer, OtherButtonOnOffHolder>();

    // ===== Toggle tracking (for Mode & Reset sync) =====
    private static class ToggleHolder {
        int featNum;
        String featName;
        ToggleView toggle;
        GradientDrawable rowBg;
        GradientDrawable pressedBg;
        boolean[] state;
        boolean defaultVal;
    }
    private final HashMap<Integer, ToggleHolder> mToggles =
            new HashMap<Integer, ToggleHolder>();

    // ===== SeekBar tracking (for Mode & Reset sync) =====
    private static class SeekBarHolder {
        int featNum;
        String featName;
        SeekBar seekBar;
        TextView chip;
        SeekTrackDrawable trackDrawable;
        GradientDrawable thumbCore;
        int min;
        int max;
        int defaultVal;
    }
    private final HashMap<Integer, SeekBarHolder> mSeekBars =
            new HashMap<Integer, SeekBarHolder>();

    // ===== Spinner tracking (for Mode & Reset sync) =====
    private static class SpinnerHolder {
        int featNum;
        String featName;
        TextView nameView;
        LinearLayout dropdownList;
        SvgIcon chevIcon;
        String[] items;
        int currentIdx;
    }
    private final HashMap<Integer, SpinnerHolder> mSpinners =
            new HashMap<Integer, SpinnerHolder>();

    // ===== CheckBox / Radio / ColorPicker / Input holders (for Reset & Preset sync) =====
    private static class CheckBoxHolder {
        int featNum;
        String featName;
        CheckBox checkBox;
        GradientDrawable bg;
        GradientDrawable pressedBg;
        boolean defaultVal;
    }
    private final HashMap<Integer, CheckBoxHolder> mCheckBoxes =
            new HashMap<Integer, CheckBoxHolder>();

    private static class RadioGroupHolder {
        int featNum;
        String featName;
        RadioGroup radioGroup;
        TextView titleView;
        String selectedName;
        int currentIndex;
    }
    private final HashMap<Integer, RadioGroupHolder> mRadioGroups =
            new HashMap<Integer, RadioGroupHolder>();

    private static class ColorPickerHolder {
        int featNum;
        String featName;
        LinearLayout row;
        View dotView;
        TextView hexView;
        int defaultColor;
        int currentColor;
    }
    private final HashMap<Integer, ColorPickerHolder> mColorPickers =
            new HashMap<Integer, ColorPickerHolder>();

    private static class InputHolder {
        int featNum;
        String featName;
        Button button;
        String currentValueText = "";
    }
    private final HashMap<Integer, InputHolder> mInputNums   = new HashMap<Integer, InputHolder>();
    private final HashMap<Integer, InputHolder> mInputLNums  = new HashMap<Integer, InputHolder>();
    private final HashMap<Integer, InputHolder> mInputTexts  = new HashMap<Integer, InputHolder>();

    private static class CollapseHolder {
        LinearLayout headRow;
        TextView titleView;
        SvgIcon chevIcon;
    }
    private final ArrayList<TextView> mCategoryViews = new ArrayList<TextView>();
    private final ArrayList<View> mCategoryLines = new ArrayList<View>();
    private final ArrayList<CollapseHolder> mCollapseHolders = new ArrayList<CollapseHolder>();
    private final ArrayList<Button> mLinkButtons = new ArrayList<Button>();
    private LinearLayout mMenuColorRow = null;
    private View mMenuColorDot = null;
    private TextView mMenuColorHex = null;
    private ImageView mResetSizeIcon = null;
    private View mBottomDivider = null;
    private LinearLayout mBottomBar = null;
    private TeleportPadView mMenuTeleportPad = null;
    private final HashMap<Integer, String> mFeatureNamesByNum = new HashMap<Integer, String>();
    private final HashMap<Integer, String[]> mSpinnerOptionsByNum = new HashMap<Integer, String[]>();
    private final ArrayList<TextView> mInfoCardAccentViews = new ArrayList<TextView>();
    private LinearLayout mModeDetailsBodyWrap = null;
    private String mPendingWallHackNote = null;
    private String mPendingPlayerTip = null;
    private AlertDialog activeColorPickerDialog = null;
    private final ArrayList<AlertDialog> activeDialogs = new ArrayList<AlertDialog>();

    boolean stopChecking, overlayRequired;
    Context getContext;

    private int savedWindowFlags = 0;
private boolean windowIsFocusable = false;
private boolean isLoggedIn = false;
private boolean loginOverflowActive = false;
private boolean loginResizingNow = false;
private boolean loginUserResized = false;
private float lastLoginAppliedScale = -1f;
private int lastMenuVisibility = -1;
private int lastLoginViewportH = -1;
private int lastLoginContentH = -1;
private int lastLoginScreenW = -1;
private int lastLoginScreenH = -1;
private int lastLoginVisBottom = -1;
private int lastLoggedLoginDelta = Integer.MIN_VALUE;
private View.OnLayoutChangeListener loginLayoutChangeListener = null;
private android.view.ViewTreeObserver.OnGlobalLayoutListener loginGlobalLayoutListener = null;
private LoginHelper activeLoginHelper = null;
private Runnable loginDragResetter = null;
private View sidebarDivider = null;
private int effectivePosY = POS_Y;
private static final long SESSION_REVERIFY_INTERVAL_MS = 10L * 60L * 1000L;
private static final long SESSION_REVERIFY_RETRY_MS = 2L * 60L * 1000L;
private final Handler sessionVerifyHandler = new Handler(android.os.Looper.getMainLooper());
private String activeSessionToken = "";
private String activeSessionUser = "";
private String activeSessionDeviceId = "";
private boolean sessionReverifyInFlight = false;
private Runnable sessionReverifyRunnable = null;
private int lastRootScreenW = -1;
private int lastRootScreenH = -1;
private android.view.ViewTreeObserver.OnGlobalLayoutListener rootGlobalLayoutListener = null;
private volatile boolean hostInBackground = false;
private boolean iconHiddenByUser = false;
private long lastSessionVerifyElapsedMs = 0L;
    
    native void Init(Context context, TextView title, TextView subTitle);
    native String Icon();
    native String IconWebViewData();
    native String[] GetFeatureList();
    native String[] SettingsList();
    native boolean IsGameLibLoaded();

    
    public static native void SetTeleportTargetNorm(float nx, float ny);
public static native boolean GetTeleportEnabled();


    public Menu(Context context) {
    instance = this;
        getContext = context;
        Preferences.context = context;
        // ★ SavePref state disk থেকে read করে static-এ রাখি — feature build-এর আগেই
Preferences.init(context);

        
        // ==== Load saved theme color (only persisted when Save is ON) ====
        try {
            int savedAccent = Preferences.getMenuAccentColor();
            if (savedAccent != 0) {
                int safe = ensureReadableAccent(savedAccent);
                COLOR_ACCENT   = safe;
                COLOR_ACCENT_2 = ModxTheme.accentPress(safe);
                COLOR_ACCENT_3 = ModxTheme.accentHover(safe);
                TEXT_COLOR = safe;
                BTN_COLOR  = safe;
                BTN_GRAD_1 = safe;
                BTN_GRAD_2 = COLOR_ACCENT_2;
                SeekBarColor = safe;
                SeekBarProgressColor = safe;
                CheckBoxColor = safe;
                RadioColor    = safe;
                ToggleON      = safe;
                BtnON         = safe;
                NumberTxtColor = ModxTheme.hex6(safe);
            }
            mCurrentHueF = getHueFromColor(COLOR_ACCENT);
        } catch (Exception ignored) { }

        fontRegular = ModxTheme.FONT_REGULAR;
        fontMedium  = ModxTheme.FONT_MEDIUM;
        fontBold    = ModxTheme.FONT_SEMIBOLD;

        rootFrame = new FrameLayout(context);
        mRootContainer = new RelativeLayout(context);
        mCollapsed = new RelativeLayout(context);
        iconHiddenByUser = Preferences.isSavedIconHidden(context);

        int orientation = (screenW() > screenH())
                ? Configuration.ORIENTATION_LANDSCAPE
                : Configuration.ORIENTATION_PORTRAIT;

        effectivePosY = POS_Y;
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            effectivePosY = 10;
        }

        int minW = dp(MIN_MENU_WIDTH_DP);
        int minH = dp(MIN_MENU_HEIGHT_DP);
        int maxW = Math.max(minW, screenW() - dp(4));
        int maxH = Math.max(minH, screenH() - dp(4));
        int defaultW = Math.min(dp(MENU_WIDTH), Math.max(minW, screenW() - dp(10)));
        int defaultH = Math.min(dp(MENU_HEIGHT), Math.max(minH, screenH() - effectivePosY - dp(8)));
        boolean savedUserResized = Preferences.isSavedMenuUserResized(context);
        loginUserResized = savedUserResized;
        int initW = savedUserResized
                ? Math.max(minW, Math.min(Preferences.getSavedMenuWidth(context, defaultW), maxW))
                : defaultW;
        int initH = savedUserResized
                ? Math.max(minH, Math.min(Preferences.getSavedMenuHeight(context, defaultH), maxH))
                : defaultH;

        // ---------------- Frame: crisp card border (ModX Lab #131312 + #31302E) ----------------
        menuFrame = new FrameLayout(context);
        boolean startExpanded = Preferences.hasSavedMenuExpanded(context)
                && Preferences.isSavedMenuExpanded(context);
        if (startExpanded) {
            mCollapsed.setVisibility(View.GONE);
            mCollapsed.setAlpha(ICON_ALPHA);
            menuFrame.setVisibility(View.VISIBLE);
            menuFrame.setAlpha(1f);
            menuFrame.setScaleX(1f);
            menuFrame.setScaleY(1f);
        } else {
            mCollapsed.setVisibility(View.VISIBLE);
            mCollapsed.setAlpha(iconHiddenByUser ? 0f : ICON_ALPHA);
            menuFrame.setVisibility(View.GONE);
        }
        menuFrame.setLayoutParams(new RelativeLayout.LayoutParams(initW, initH));
        menuFrame.setClipChildren(false);
        menuFrame.setClipToPadding(false);
        final int inset = dp(BORDER_DP);
        menuFrame.setPadding(inset, inset, inset, inset);
        menuFrame.setBackground(ModxTheme.roundRect(
                context, ModxTheme.PAGE, ModxTheme.LINE, 1f, MENU_CORNER));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            menuFrame.setElevation(dp(2));
        }

        // Re-apply responsive scale whenever the width or height changes
        menuFrame.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    int w = right - left;
                    int h = bottom - top;
                    int oldW = oldRight - oldLeft;
                    int oldH = oldBottom - oldTop;
                    if (w > 0 && h > 0 && (w != oldW || h != oldH)) {
                        menuFrame.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (stopChecking || instance == null || menuFrame == null) return;
                                    applyResponsiveScale(menuFrame.getWidth(), menuFrame.getHeight());
                                }
                            });
                    }
                }
            });

        // ---------------- Menu surface ----------------
        mExpanded = new LinearLayout(context);
        mExpanded.setOrientation(LinearLayout.VERTICAL);
        final float innerRadius = Math.max(0f, dpf(MENU_CORNER) - dp(BORDER_DP));
        GradientDrawable menuBg = new GradientDrawable();
        menuBg.setColor(ModxTheme.PAGE);
        menuBg.setCornerRadius(innerRadius);
        mExpanded.setBackground(menuBg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mExpanded.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), innerRadius);
                    }
                });
            mExpanded.setClipToOutline(true);
        }
        menuFrame.addView(mExpanded, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        // ---------------- Collapsed icon (with animated neon ring) ----------------
        startimage = new ImageView(context);
        int iconPx = (int) TypedValue.applyDimension(1, ICON_SIZE, safeDisplayMetrics(context));
        startimage.setLayoutParams(new FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER));
        startimage.setScaleType(ImageView.ScaleType.FIT_XY);
        byte[] decode = Base64.decode(Icon(), 0);
        startimage.setImageBitmap(BitmapFactory.decodeByteArray(decode, 0, decode.length));
        startimage.setOnTouchListener(onTouchListener());

        final String iconWebData = IconWebViewData();
        WebView wView = null;
        ViewOutlineProvider iconOutline = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            final float iconRadius = iconPx * ICON_CORNER_FRACTION;
            iconOutline = new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), iconRadius);
                }
            };
            startimage.setOutlineProvider(iconOutline);
            startimage.setClipToOutline(true);
        }

        if (iconWebData != null && !iconWebData.isEmpty()) {
            wView = new WebView(context);
            wView.setLayoutParams(new FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                wView.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                        ViewParent parent = view.getParent();
                        if (parent instanceof ViewGroup) {
                            ((ViewGroup) parent).removeView(view);
                        }
                        view.destroy();
                        return true;
                    }
                });
            }
            wView.loadData("<html><head></head><body style=\"margin:0;padding:0\">" + "<img src=\"" + iconWebData + "\" width=\"" + ICON_SIZE + "\" height=\"" + ICON_SIZE + "\"></body></html>", "text/html", "utf-8");
            wView.setBackgroundColor(0x00000000);
            wView.setAlpha(ICON_ALPHA);
            wView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
            wView.setOnTouchListener(onTouchListener());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && iconOutline != null) {
                wView.setOutlineProvider(iconOutline);
                wView.setClipToOutline(true);
            }
        }

        FrameLayout iconHolder = new FrameLayout(context);
        int holderPx = iconPx + dp(22);
        iconHolder.setLayoutParams(new RelativeLayout.LayoutParams(holderPx, holderPx));
        
        iconHolder.setOnTouchListener(onTouchListener());
        mCollapsed.addView(iconHolder);

        // ---------------- Header ----------------
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(ModxTheme.SURFACE);
        header.setMinimumHeight(dp(52));
        header.setPadding(dp(12), dp(9), dp(12), dp(9));
        header.setOnTouchListener(onTouchListener());

        LinearLayout brand = new LinearLayout(context);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        final TitanicTextView title = new TitanicTextView(context);
        title.setTag("no_scale");
        title.setTextSize(17f);
        title.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        title.setTextColor(ModxTheme.FG);
        title.setTypeface(fontBold);
        title.setMaxLines(1);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setIncludeFontPadding(false);
        title.setLayoutParams(new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));

        View titleDot = new View(context);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(ModxTheme.SUCCESS);
        titleDot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(6), dp(6));
        dotLp.setMargins(dp(6), dp(1), 0, 0);
        titleDot.setLayoutParams(dotLp);

        titleRow.addView(title);
        titleRow.addView(titleDot);

        TextView subTitle = new TextView(context);
        subTitle.setTag("no_scale");
        subTitle.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        subTitle.setMarqueeRepeatLimit(-1);
        subTitle.setSingleLine(true);
        subTitle.setSelected(true);
        subTitle.setTextColor(ModxTheme.MUTED);
        subTitle.setTypeface(fontRegular);
        subTitle.setTextSize(10f);
        subTitle.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        subTitle.setIncludeFontPadding(false);
        subTitle.setPadding(0, dp(2), 0, 0);
        subTitle.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

        brand.addView(titleRow);
        brand.addView(subTitle);

        final FrameLayout settingsBox = new FrameLayout(context);
        settingsBox.setBackground(ModxTheme.ghostIconBg(context, COLOR_ACCENT));
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        sbLp.setMargins(dp(8), 0, 0, 0);
        settingsBox.setLayoutParams(sbLp);
        settingsBox.setClickable(true);
        settingsBox.setFocusable(true);
        settingsBox.setContentDescription("Settings");

        final ImageView settings = new ImageView(context);
        settings.setImageDrawable(ModxIcons.settings(COLOR_ACCENT, dp(19)));
        settings.setScaleType(ImageView.ScaleType.FIT_CENTER);
        settings.setLayoutParams(new FrameLayout.LayoutParams(dp(19), dp(19), Gravity.CENTER));
        settingsBox.addView(settings);

        addPressAnim(settingsBox);
        settingsBox.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    settings.animate().rotationBy(90f).setDuration(260)
                            .setInterpolator(new DecelerateInterpolator()).start();
                    selectTabByName("Settings");
                }
            });

        header.addView(brand);
        header.addView(settingsBox);

        View headerLine = makeDivider(false);
        mTitleView = title;
        mTitleTitanic = new Titanic();
        mTitleDot = titleDot;
        mSubTitleView = subTitle;
        mSettingsBox = settingsBox;
        mSettingsIcon = settings;
        mShimmerViewRef = headerLine;

        // ---------------- Body: sidebar + content ----------------
        mainContainer = new LinearLayout(context);
        mainContainer.setOrientation(LinearLayout.HORIZONTAL);
        mainContainer.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f));

        sidebarFrame = new SidebarDragFrameLayout(context);
        sidebarFrame.setLayoutParams(new LinearLayout.LayoutParams(0, MATCH_PARENT));
        sidebarFrame.setVisibility(View.GONE);
        sidebarFrame.setClipChildren(false);
        sidebarFrame.setClipToPadding(false);
        lastSidebarW = 0;

        SlimScrollView sbScroll = new SlimScrollView(context);
        sbScroll.setLayoutParams(new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
        sbScroll.setBackgroundColor(ModxTheme.SURFACE);
        sbScroll.setSolidBgColor(ModxTheme.SURFACE);
        sbScroll.setAccentColor(COLOR_ACCENT);
        sbScroll.setClipChildren(false);
        sbScroll.setClipToPadding(false);
        sbScroll.setSmoothScrollingEnabled(true);
        sbScroll.setVerticalFadingEdgeEnabled(true);
        sbScroll.setFadingEdgeLength(ModxTheme.dp(context, ModxTheme.RAIL_FADE_DP));
        sbScroll.setVisibility(View.GONE);
        sidebarScroll = sbScroll;

        sidebarLayout = new LinearLayout(context);
        sidebarLayout.setOrientation(LinearLayout.VERTICAL);
        int initRailPadH = ModxTheme.dp(context, ModxTheme.RAIL_PAD_H_DP);
        int initRailPadV = ModxTheme.dp(context, ModxTheme.RAIL_PAD_V_DP);
        sidebarLayout.setPadding(initRailPadH, initRailPadV, initRailPadH, initRailPadV);
        sidebarLayout.setClipChildren(false);
        sidebarLayout.setClipToPadding(false);
        sidebarScroll.addView(sidebarLayout, new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        sidebarFrame.addView(sidebarScroll);

        contentStage = new ContentStageFrameLayout(context);
        contentStage.setLayoutParams(new LinearLayout.LayoutParams(0, MATCH_PARENT, 1f));

        SlimScrollView ctScroll = new SlimScrollView(context);
        ctScroll.setLayoutParams(new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
        ctScroll.setFillViewport(true);
        ctScroll.setBackgroundColor(ModxTheme.PAGE);
        ctScroll.setSolidBgColor(ModxTheme.PAGE);
        ctScroll.setAccentColor(COLOR_ACCENT);
        ctScroll.setVerticalFadingEdgeEnabled(true);
        ctScroll.setFadingEdgeLength(dp(12));
        ctScroll.setClipToPadding(false);
        contentScrollView = ctScroll;

        contentLayout = new LinearLayout(context);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setClipToPadding(false);
        contentLayout.setPadding(0, 0, 0, 0);
        contentScrollView.addView(contentLayout);
        contentStage.addView(contentScrollView);

        initDragReorderControllers();
        buildFocusOverlayControls(context);
        buildUndoSnackbar(context);

        mainContainer.addView(sidebarFrame);
        sidebarDivider = makeDivider(true);
        sidebarDivider.setVisibility(View.GONE);
        mainContainer.addView(sidebarDivider);
        mainContainer.addView(contentStage);

        // ---------------- Bottom bar (HIDE/KILL + MINIMIZE — unified raised-gray) ----------------
        LinearLayout bottomBar = new LinearLayout(context);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER_VERTICAL);
        bottomBar.setBackgroundColor(ModxTheme.SURFACE);
        bottomBar.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        bottomBar.setPadding(dp(8), dp(7), dp(8), dp(7));

        FrameLayout hideContainer = new FrameLayout(context);
        LinearLayout.LayoutParams hideLp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        hideLp.setMargins(0, 0, dp(6), 0);
        hideContainer.setLayoutParams(hideLp);

        final LinearLayout hideBtn = new LinearLayout(context);
        hideBtn.setOrientation(LinearLayout.HORIZONTAL);
        hideBtn.setGravity(Gravity.CENTER);
        hideBtn.setClickable(true);
        hideBtn.setFocusable(true);
        hideBtn.setContentDescription("Hide or hold to kill menu");
        hideBtn.setLayoutParams(new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
        hideBtn.setBackground(ModxTheme.secondaryButtonBg(context));
        hideBtn.setPadding(dp(8), 0, dp(8), 0);

        final ImageView hideIcon = new ImageView(context);
        hideIcon.setImageDrawable(ModxIcons.power(ModxTheme.MUTED, dp(14)));
        hideIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        hiLp.setMargins(0, 0, dp(5), 0);
        hideIcon.setLayoutParams(hiLp);

        final TextView hideLabel = new TextView(context);
        hideLabel.setTag("no_scale");
        hideLabel.setText("HIDE/KILL (Hold)");
        hideLabel.setTextColor(ModxTheme.FG);
        hideLabel.setTextSize(11f);
        hideLabel.setTypeface(fontMedium);
        hideLabel.setSingleLine(true);
        hideLabel.setEllipsize(TextUtils.TruncateAt.END);
        hideLabel.setIncludeFontPadding(false);
        hideLabel.setGravity(Gravity.CENTER);

        hideBtn.addView(hideIcon);
        hideBtn.addView(hideLabel);

        final View hideProgressBar = new View(context);
        FrameLayout.LayoutParams hpLp = new FrameLayout.LayoutParams(MATCH_PARENT, dp(2), Gravity.BOTTOM);
        hpLp.setMargins(dp(3), 0, dp(3), dp(1));
        hideProgressBar.setLayoutParams(hpLp);
        hideProgressBar.setBackgroundColor(COLOR_ACCENT);
        hideProgressBar.setPivotX(0f);
        hideProgressBar.setScaleX(0f);
        hideProgressBar.setAlpha(0f);
        mHideHoldProgress = hideProgressBar;

        hideBtn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        view.animate().scaleX(0.98f).scaleY(0.98f).setDuration(120)
                                .setInterpolator(new DecelerateInterpolator()).start();
                        hideProgressBar.animate().cancel();
                        hideProgressBar.setScaleX(0f);
                        hideProgressBar.setAlpha(1f);
                        hideProgressBar.animate().scaleX(1f)
                                .setDuration(ViewConfiguration.getLongPressTimeout())
                                .setInterpolator(new LinearInterpolator()).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        view.animate().scaleX(1f).scaleY(1f).setDuration(120)
                                .setInterpolator(new DecelerateInterpolator()).start();
                        hideProgressBar.animate().cancel();
                        hideProgressBar.animate().alpha(0f).setDuration(120).start();
                        break;
                }
                return false;
            }
        });

        hideBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    ModxTheme.hapticTap(view);
                    collapseMenu(0f);
                    Toast.makeText(view.getContext(), "Icon hidden", Toast.LENGTH_SHORT).show();
                }
            });
        hideBtn.setOnLongClickListener(new View.OnLongClickListener() {
                public boolean onLongClick(View view) {
                    ModxTheme.hapticTap(view);
                    Toast.makeText(view.getContext(), "Menu killed", Toast.LENGTH_LONG).show();
                    cleanupMenuResources("menu_hide_kill");
                    return false;
                }
            });

        hideContainer.addView(hideBtn);
        hideContainer.addView(hideProgressBar);

        final LinearLayout closeBtn = new LinearLayout(context);
        closeBtn.setOrientation(LinearLayout.HORIZONTAL);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        closeBtn.setContentDescription("Minimize menu");
        closeBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        closeBtn.setBackground(ModxTheme.secondaryButtonBg(context));
        closeBtn.setPadding(dp(8), 0, dp(8), 0);

        final ImageView minIcon = new ImageView(context);
        minIcon.setImageDrawable(ModxIcons.minimize(ModxTheme.MUTED, dp(14)));
        minIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams miLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        miLp.setMargins(0, 0, dp(5), 0);
        minIcon.setLayoutParams(miLp);

        final TextView minLabel = new TextView(context);
        minLabel.setTag("no_scale");
        minLabel.setText("MINIMIZE");
        minLabel.setTextColor(ModxTheme.FG);
        minLabel.setTextSize(11f);
        minLabel.setTypeface(fontMedium);
        minLabel.setSingleLine(true);
        minLabel.setEllipsize(TextUtils.TruncateAt.END);
        minLabel.setIncludeFontPadding(false);
        minLabel.setGravity(Gravity.CENTER);

        closeBtn.addView(minIcon);
        closeBtn.addView(minLabel);
        addPressAnim(closeBtn);
        closeBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    ModxTheme.hapticTap(view);
                    collapseMenu(ICON_ALPHA);
                }
            });

        bottomBar.addView(hideContainer);
        bottomBar.addView(closeBtn);

        mHideBtn       = hideBtn;
        mHideIcon      = hideIcon;
        mHideLabel     = hideLabel;
        mMinimizeBtn   = closeBtn;
        mMinimizeIcon  = minIcon;
        mMinimizeLabel = minLabel;
        mHeaderView    = header;
        mShimmerView   = headerLine;
        mBottomBar     = bottomBar;
        mExpanded.addView(header);
        mExpanded.addView(headerLine);
        mExpanded.addView(mainContainer);
        mBottomDivider = makeDivider(false);
        mExpanded.addView(mBottomDivider);
        mExpanded.addView(bottomBar);
        updateBottomDividerVisibility();

        mRootContainer.addView(mCollapsed);
        mRootContainer.addView(menuFrame);

        if (wView != null) {
            iconHolder.addView(wView);
        } else {
            iconHolder.addView(startimage);
        }

        categoryViewsMap = new HashMap<String, LinearLayout>();
        categoryNames = new ArrayList<String>();

        // ---------------- In-menu snackbar pill ----------------
        TextView toastTv = new TextView(context);
        toastTv.setTag("no_scale");
        toastTv.setTextColor(ModxTheme.FG);
        toastTv.setTextSize(11f);
        toastTv.setTypeface(fontMedium);
        toastTv.setGravity(Gravity.CENTER);
        toastTv.setMaxLines(2);
        toastTv.setEllipsize(TextUtils.TruncateAt.END);
        toastTv.setIncludeFontPadding(false);
        toastTv.setPadding(dp(12), dp(7), dp(12), dp(7));
        toastTv.setBackground(ModxTheme.pillBadgeBg(context, ModxTheme.CARD, ModxTheme.LINE_STRONG));
        toastTv.setVisibility(View.GONE);
        toastTv.setAlpha(0f);
        FrameLayout.LayoutParams tLp = new FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT);
        tLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        tLp.setMargins(dp(16), 0, dp(16), dp(56));
        toastTv.setLayoutParams(tLp);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            toastTv.setElevation(dp(6));
        }
        mMenuToastView = toastTv;
        menuFrame.addView(toastTv);

        // ---------------- Resize handle (22dp touch target, compact 3-dot corner grip) ----------------
        resizeHandle = new ResizeGripView(context, innerRadius);
        resizeHandle.setColors(ModxTheme.withAlpha(ModxTheme.SUBTLE, 0x99), COLOR_ACCENT);
        resizeHandle.setContentDescription("Resize menu");
        int hSize = dp(22);
        FrameLayout.LayoutParams rhLp = new FrameLayout.LayoutParams(hSize, hSize);
        rhLp.gravity = Gravity.BOTTOM | Gravity.RIGHT;
        rhLp.setMargins(0, 0, inset, inset);
        resizeHandle.setLayoutParams(rhLp);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            resizeHandle.setElevation(dp(30));
        }
        resizeHandle.setOnTouchListener(resizeTouchListener);
        menuFrame.addView(resizeHandle);

        try {
            boolean canOverlayTp = Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                    || android.provider.Settings.canDrawOverlays(context);
            if (canOverlayTp) {
                tpPadView = new TeleportPadTouchView(context);
                WindowManager tpWm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);

                int tpType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;

                tpPadParams = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    tpType,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                    | WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS,
                    PixelFormat.TRANSPARENT);
                tpPadParams.gravity = Gravity.TOP | Gravity.START;

                int sw = screenW();
                int sh = screenH();
                float dens = safeDisplayMetrics(getContext).density;
                int padW = (int)(220 * dens);
                int padH = (int)(130 * dens);
                tpPadParams.x = sw - padW - dp(20);
                tpPadParams.y = sh - padH - dp(140);

                tpWm.addView(tpPadView, tpPadParams);
                tpPadWindowManager = tpWm;
                tpPadView.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e(TAG, "TPPad add failed: " + e);
        }

        Init(context, title, subTitle);

        title.setText("ModX Lab");
        subTitle.setText("Subway Surf V3.70.2");

        final TextView fSub = subTitle;
        subGuardChecks = 0;
        subGuardRunnable = new Runnable() {
            @Override
            public void run() {
                if (stopChecking || instance == null) return;
                subGuardChecks++;
                try {
                    CharSequence s = fSub.getText();
                    if (s != null && s.toString().contains("Waiting")) {
                        fSub.setText("Subway Surf V3.70.2");
                    }
                } catch (Exception ignored) { }
                if (subGuardChecks < 15 && !stopChecking) {
                    mainHandler.postDelayed(this, 1000L);
                }
            }
        };
        mainHandler.postDelayed(subGuardRunnable, 1000L);
    }

    // ================================================================
    // Small helpers
    // ================================================================
    private void showMenuToast(final String message) {
        if (TextUtils.isEmpty(message) || mMenuToastView == null) return;
        runOnMainThread(new Runnable() {
            @Override
            public void run() {
                if (mMenuToastView == null) return;
                if (mMenuToastHideRunnable != null) {
                    mainHandler.removeCallbacks(mMenuToastHideRunnable);
                }
                applyResizeGripAndToastMetrics(ensureScaleTokens());
                mMenuToastView.animate().cancel();
                mMenuToastView.setText(message);
                mMenuToastView.setBackground(ModxTheme.pillBadgeBg(
                        getContext, ModxTheme.CARD, ModxTheme.accentLine(COLOR_ACCENT)));
                mMenuToastView.setVisibility(View.VISIBLE);
                mMenuToastView.setAlpha(0f);
                mMenuToastView.setTranslationY(dp(6));
                mMenuToastView.animate().alpha(1f).translationY(0f).setDuration(150).start();
                mMenuToastHideRunnable = new Runnable() {
                    @Override
                    public void run() {
                        if (mMenuToastView == null) return;
                        mMenuToastView.animate().alpha(0f).setDuration(180)
                                .withEndAction(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (mMenuToastView != null) {
                                            mMenuToastView.setVisibility(View.GONE);
                                        }
                                    }
                                }).start();
                    }
                };
                mainHandler.postDelayed(mMenuToastHideRunnable, 1800L);
            }
        });
    }

    private int ensureReadableAccent(int rawColor) {
        return ModxTheme.ensureReadableAccent(rawColor);
    }

    private static String hex(int color) {
        return ModxTheme.hex6(color);
    }

    private LinearLayout.LayoutParams rowLp(int l, int t, int r, int b) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        lp.setMargins(dp(l), dp(t), dp(r), dp(b));
        return lp;
    }

    private void flatten(Button b) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            b.setStateListAnimator(null);
        }
    }

    private void addPressAnim(View v) {
        v.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            view.animate().scaleX(0.98f).scaleY(0.98f).setDuration(120)
                                    .setInterpolator(new DecelerateInterpolator()).start();
                            break;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            view.animate().scaleX(1f).scaleY(1f).setDuration(120)
                                    .setInterpolator(new DecelerateInterpolator()).start();
                            break;
                    }
                    return false;
                }
            });
    }

    private void animateStroke(final GradientDrawable g, int from, int to) {
        if (g == null) return;
        ValueAnimator va = ValueAnimator.ofObject(new ArgbEvaluator(), from, to);
        va.setDuration(200);
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    g.setStroke(dp(1), (Integer) a.getAnimatedValue());
                }
            });
        va.start();
    }

    private View makeDivider(boolean vertical) {
        View v = new View(getContext);
        if (vertical) {
            v.setLayoutParams(new LinearLayout.LayoutParams(dp(1), MATCH_PARENT));
        } else {
            v.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, dp(1)));
        }
        v.setBackgroundColor(ModxTheme.LINE);
        return v;
    }

    private int updateBottomDividerVisibility() {
        int vis = (isLoggedIn && !focusMode) ? View.VISIBLE : View.GONE;
        if (mBottomDivider != null && mBottomDivider.getVisibility() != vis) {
            mBottomDivider.setVisibility(vis);
        }
        if (mShimmerView != null && mShimmerView.getVisibility() != vis) {
            mShimmerView.setVisibility(vis);
        }
        if (sidebarDivider != null) {
            int sbVis = isLoggedIn ? View.VISIBLE : View.GONE;
            if (sidebarDivider.getVisibility() != sbVis) {
                sidebarDivider.setVisibility(sbVis);
            }
        }
        return vis;
    }

    private static DisplayMetrics safeDisplayMetrics(Context ctx) {
        DisplayMetrics dm = new DisplayMetrics();
        try {
            if (ctx != null) {
                WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
                if (wm != null && wm.getDefaultDisplay() != null) {
                    wm.getDefaultDisplay().getMetrics(dm);
                    if (dm.widthPixels > 0 && dm.heightPixels > 0 && dm.density > 0f) return dm;
                }
            }
        } catch (Exception ignored) {}
        return Resources.getSystem().getDisplayMetrics();
    }

    private DisplayMetrics displayMetrics() {
        return safeDisplayMetrics(getContext);
    }

    private int screenW() { return displayMetrics().widthPixels; }
    private int screenH() { return displayMetrics().heightPixels; }

    private void updateHeaderWaveState() {
        boolean baseActive = !stopChecking
                && !hostInBackground
                && isLoggedIn
                && rootFrame != null && rootFrame.getVisibility() == View.VISIBLE
                && menuFrame != null && menuFrame.getVisibility() == View.VISIBLE;

        if (mTitleTitanic != null && mTitleView instanceof TitanicTextView) {
            TitanicTextView tv = (TitanicTextView) mTitleView;
            boolean regularSize = (currentTokens == null || currentTokens.sizeClass == ModxTheme.SizeClass.REGULAR);
            boolean shouldRunTitle = baseActive && !focusMode && regularSize;
            if (shouldRunTitle) {
                mTitleTitanic.setPaused(false);
                if (!mTitleTitanic.isRunning()) {
                    mTitleTitanic.start(tv);
                }
            } else {
                mTitleTitanic.setPaused(true);
            }
        }

        if (mFocusLogoTitanic != null && mFocusLogoView != null) {
            boolean shouldRunLogo = baseActive
                    && focusMode
                    && mFocusLogoBox != null
                    && mFocusLogoBox.getVisibility() == View.VISIBLE;
            if (shouldRunLogo) {
                mFocusLogoTitanic.setPaused(false);
                if (!mFocusLogoTitanic.isRunning()) {
                    mFocusLogoTitanic.start(mFocusLogoView);
                }
            } else {
                mFocusLogoTitanic.setPaused(true);
            }
        }
    }

    // ================================================================
    // Expand / collapse with animation
    // ================================================================
    private void expandMenu() {
        cancelAllDrags();
        iconHiddenByUser = false;
        Preferences.setSavedMenuExpanded(getContext, true, false);
        menuFrame.animate().cancel();
        mCollapsed.animate().cancel();
        mCollapsed.setScaleX(1f);
        mCollapsed.setScaleY(1f);
        mCollapsed.setAlpha(ICON_ALPHA);
        mCollapsed.setVisibility(View.GONE);
        menuFrame.setVisibility(View.VISIBLE);
        menuFrame.setPivotX(0f);
        menuFrame.setPivotY(0f);
        menuFrame.setAlpha(0f);
        menuFrame.setScaleX(0.92f);
        menuFrame.setScaleY(0.92f);
        menuFrame.animate()
            .alpha(1f).scaleX(1f).scaleY(1f)
            .setDuration(220)
            .setInterpolator(new DecelerateInterpolator(1.6f))
            .start();
        updateBottomDividerVisibility();
        updateHeaderWaveState();
        menuFrame.post(new Runnable() {
            @Override
            public void run() {
                if (stopChecking || instance == null || menuFrame == null || isViewCollapsed()) return;
                updateBottomDividerVisibility();
                applyResponsiveScale(menuFrame.getWidth(), menuFrame.getHeight());
                if (!isLoggedIn && !loginUserResized) {
                    applyComputedLoginDefaultHeight(false);
                }
                keepInsideScreen();
                if (!isLoggedIn && !windowIsFocusable) {
                    setWindowFocusable(true);
                }
                if (!isLoggedIn && activeLoginHelper != null) {
                    activeLoginHelper.prepareActionModeHost();
                    activeLoginHelper.onHostVisibilityChanged(true);
                }
                if (!isLoggedIn) {
                    updateLoginOverflowScroll(false);
                }
                updateHeaderWaveState();
            }
        });
    }

    private void collapseMenu(final float iconAlpha) {
        cancelAllDrags();
        dismissCoachMarks(false);
        iconHiddenByUser = (iconAlpha <= 0.01f);
        Preferences.setSavedMenuExpanded(getContext, false, iconHiddenByUser);
        updateBottomDividerVisibility();
        Preferences.flush("menu_collapse");
        if (mTitleTitanic != null) {
            mTitleTitanic.setPaused(true);
        }
        if (mFocusLogoTitanic != null) {
            mFocusLogoTitanic.setPaused(true);
        }
        if (activeLoginHelper != null) {
            activeLoginHelper.onHostVisibilityChanged(false);
        }
        setWindowFocusable(false);
        mCollapsed.animate().cancel();
        mCollapsed.setVisibility(View.VISIBLE);
        mCollapsed.setAlpha(iconAlpha);
        mCollapsed.setScaleX(0.75f);
        mCollapsed.setScaleY(0.75f);
        mCollapsed.animate().scaleX(1f).scaleY(1f).setDuration(240)
            .setInterpolator(new DecelerateInterpolator(1.4f))
            .withEndAction(new Runnable() {
                @Override
                public void run() {
                    if (mCollapsed != null) {
                        mCollapsed.setScaleX(1f);
                        mCollapsed.setScaleY(1f);
                        mCollapsed.setAlpha(iconAlpha);
                    }
                }
            })
            .start();

        menuFrame.animate().cancel();
        menuFrame.animate()
            .alpha(0f).scaleX(0.94f).scaleY(0.94f)
            .setDuration(150)
            .setInterpolator(new AccelerateInterpolator())
            .withEndAction(new Runnable() {
                @Override
                public void run() {
                    if (menuFrame != null) {
                        menuFrame.setVisibility(View.GONE);
                        menuFrame.setAlpha(1f);
                        menuFrame.setScaleX(1f);
                        menuFrame.setScaleY(1f);
                    }
                    if (!stopChecking && instance != null) {
                        updateHeaderWaveState();
                    }
                }
            })
            .start();
    }

    // Move the overlay window but keep it inside the screen
    private void moveWindow(int x, int y) {
        if (vmParams == null || mWindowManager == null || rootFrame == null) return;
        int vw = rootFrame.getWidth();
        int vh = rootFrame.getHeight();
        int maxX = Math.max(0, screenW() - vw);
        int maxY = Math.max(0, screenH() - vh);
        vmParams.x = Math.max(0, Math.min(x, maxX));
        vmParams.y = Math.max(0, Math.min(y, maxY));
        try {
            mWindowManager.updateViewLayout(rootFrame, vmParams);
        } catch (Exception e) {
            if (BuildConfig.SEC_DIAG) {
                SecurityNative.diagUi("moveWindow updateViewLayout failed: " + SecurityNative.diagException(e));
            }
        }
    }

    // Shrink / reposition the menu if it is bigger than the current screen (e.g. after rotation)
    private void keepInsideScreen() {
        if (vmParams == null || mWindowManager == null || rootFrame == null) return;
        try {
            int sw = screenW();
            int sh = screenH();
            ViewGroup.LayoutParams lp = menuFrame.getLayoutParams();
            int minW = dp(MIN_MENU_WIDTH_DP);
            int minH = dp(MIN_MENU_HEIGHT_DP);
            int maxW = Math.max(minW, sw - dp(4));
            int maxH = Math.max(minH, sh - dp(4));
            boolean changed = false;
            if (lp.width > maxW) { lp.width = maxW; changed = true; }
            if (lp.height > maxH) { lp.height = maxH; changed = true; }
            if (changed) menuFrame.setLayoutParams(lp);

            int vw = (menuFrame.getVisibility() == View.VISIBLE)
                    ? lp.width
                    : (rootFrame.getWidth() > 0 ? rootFrame.getWidth() : dp(87));
            int vh = (menuFrame.getVisibility() == View.VISIBLE)
                    ? lp.height
                    : (rootFrame.getHeight() > 0 ? rootFrame.getHeight() : dp(87));
            int nx = Math.max(0, Math.min(vmParams.x, Math.max(0, sw - vw)));
            int ny = Math.max(0, Math.min(vmParams.y, Math.max(0, sh - vh)));
            if (changed || nx != vmParams.x || ny != vmParams.y) {
                vmParams.x = nx;
                vmParams.y = ny;
                mWindowManager.updateViewLayout(rootFrame, vmParams);
                Preferences.setSavedMenuPosition(getContext, vmParams.x, vmParams.y);
            }
            if (!isLoggedIn && contentScrollView != null) {
                contentScrollView.post(new Runnable() {
                    @Override
                    public void run() {
                        if (stopChecking || instance == null || isLoggedIn) return;
                        updateLoginOverflowScroll(false);
                    }
                });
            }
        } catch (Exception e) {
            if (BuildConfig.SEC_DIAG) {
                SecurityNative.diagUi("keepInsideScreen updateViewLayout failed: " + SecurityNative.diagException(e));
            }
        }
    }

    // ================================================================
    // Resize grip (32dp touch target, 3-dot diagonal triangle)
    // ================================================================
    private static final class ResizeGripView extends View {
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path dotPath = new Path();
        private final Path clipPath = new Path();
        private final float density;
        private float cornerRadiusPx;
        private int idleColor;
        private int activeColor;
        private boolean active = false;

        ResizeGripView(Context ctx, float cornerRadiusPx) {
            super(ctx);
            this.density = safeDisplayMetrics(ctx).density;
            this.cornerRadiusPx = Math.max(0f, cornerRadiusPx);
            this.idleColor = ModxTheme.withAlpha(ModxTheme.SUBTLE, 0x99);
            this.activeColor = ModxTheme.ACCENT;
            dotPaint.setStyle(Paint.Style.FILL);
            dotPaint.setColor(idleColor);
            setClickable(true);
        }

        void setColors(int idleColor, int activeColor) {
            this.idleColor = idleColor;
            this.activeColor = activeColor;
            dotPaint.setColor(active ? activeColor : idleColor);
            invalidate();
        }

        void setActive(boolean active) {
            if (this.active != active) {
                this.active = active;
                dotPaint.setColor(active ? activeColor : idleColor);
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            int save = canvas.save();
            if (cornerRadiusPx > 0.5f) {
                clipPath.reset();
                float r = cornerRadiusPx;
                clipPath.addRoundRect(
                        new RectF(-r * 2f, -r * 2f, (float) w, (float) h),
                        r, r, Path.Direction.CW);
                canvas.clipPath(clipPath);
            }

            float margin = Math.max(3.5f * density, cornerRadiusPx * 0.45f);
            float spacing = 3.2f * density;
            float dotR = 1.05f * density;
            float rx = w - margin;
            float by = h - margin;

            dotPath.reset();
            dotPath.addCircle(rx, by, dotR, Path.Direction.CW);
            dotPath.addCircle(rx - spacing, by, dotR, Path.Direction.CW);
            dotPath.addCircle(rx, by - spacing, dotR, Path.Direction.CW);
            canvas.drawPath(dotPath, dotPaint);

            canvas.restoreToCount(save);
        }
    }

    // ================================================================
    // Clean toggle switch (ModX Theme — subtle 1.5dp ring, no neon bloom)
    // ================================================================
    private static class ToggleView extends View {
        interface Listener { void onChanged(boolean checked); }

        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final ArgbEvaluator argb = new ArgbEvaluator();
        private final float density;
        private int onColor, onColor2, offColor;
        private boolean checked;
        private float t = 0f;
        private float scale = 1f;
        private ValueAnimator anim;
        private Listener listener;

        ToggleView(Context context, int onColor, int onColor2, int offColor) {
            super(context);
            this.density = safeDisplayMetrics(context).density;
            this.onColor = onColor;
            this.onColor2 = onColor2;
            this.offColor = offColor;
            thumbPaint.setStyle(Paint.Style.FILL);
            trackPaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(1f * density);
        }

        void setColors(int onColor, int onColor2, int offColor) {
            this.onColor = onColor;
            this.onColor2 = onColor2;
            this.offColor = offColor;
            invalidate();
        }

        void setListener(Listener l) { listener = l; }

        void setScale(float s) {
            if (Math.abs(s - scale) > 0.005f) {
                scale = s;
                requestLayout();
                invalidate();
            }
        }

        boolean isChecked() { return checked; }

        void setChecked(boolean value, boolean animate) {
            checked = value;
            float target = value ? 1f : 0f;
            if (anim != null) anim.cancel();
            if (!animate) {
                t = target;
                invalidate();
                return;
            }
            anim = ValueAnimator.ofFloat(t, target);
            anim.setDuration(200);
            anim.setInterpolator(new DecelerateInterpolator(1.4f));
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator a) {
                        t = (Float) a.getAnimatedValue();
                        invalidate();
                    }
                });
            anim.start();
        }

        void toggle() {
            setChecked(!checked, true);
            if (listener != null) listener.onChanged(checked);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(Math.round(50f * scale * density), Math.round(28f * scale * density));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float s = scale * density;
            float trackW = 38f * s;
            float trackH = 21f * s;
            float left = 3f * s;
            float top = (getHeight() - trackH) / 2f;
            float r = trackH / 2f;
            float tc = Math.max(0f, Math.min(1f, t));

            trackPaint.setColor((Integer) argb.evaluate(tc, offColor, onColor));
            rect.set(left, top, left + trackW, top + trackH);
            canvas.drawRoundRect(rect, r, r, trackPaint);

            if (tc < 0.99f) {
                borderPaint.setStrokeWidth(1f * s);
                borderPaint.setColor(ModxTheme.withAlpha(ModxTheme.CONTROL_STROKE, Math.round(255f * (1f - tc))));
                canvas.drawRoundRect(rect, r, r, borderPaint);
            }

            float thumbR = r - 2.8f * s;
            float pos = Math.max(0f, Math.min(1f, tc));
            float cx = left + r + (trackW - 2f * r) * pos;
            float cy = top + r;

            int activeThumb = ModxTheme.onAccent(onColor);
            thumbPaint.setColor((Integer) argb.evaluate(tc, ModxTheme.MUTED, activeThumb));
            canvas.drawCircle(cx, cy, thumbR, thumbPaint);
        }
    }

    // ================================================================
    // Seek bar track: crisp 4dp rounded bar
    // ================================================================
    private static class SeekTrackDrawable extends Drawable {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint progPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float barH;
        private int c1;
        private int c2;

        SeekTrackDrawable(float barH, int trackColor, int c1, int c2) {
            this.barH = barH;
            this.c1 = c1;
            this.c2 = c2;
            trackPaint.setColor(trackColor);
            progPaint.setColor(c1);
        }

        void setColors(int c1, int c2) {
            this.c1 = c1;
            this.c2 = c2;
            progPaint.setColor(c1);
            invalidateSelf();
        }

        @Override
        protected boolean onLevelChange(int level) {
            invalidateSelf();
            return true;
        }

        @Override public int getIntrinsicHeight() { return (int) barH; }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0) return;
            float cy = b.exactCenterY();
            float top = cy - barH / 2f;
            float bottom = cy + barH / 2f;
            float r = barH / 2f;

            rect.set(b.left, top, b.right, bottom);
            canvas.drawRoundRect(rect, r, r, trackPaint);

            float frac = getLevel() / 10000f;
            float right = b.left + b.width() * frac;
            if (right - b.left > 0.5f) {
                rect.set(b.left, top, Math.max(right, b.left + barH), bottom);
                canvas.drawRoundRect(rect, r, r, progPaint);
            }
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter cf) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // ================================================================
    // Slim, themed scroll view (~60% scrollbar alpha + solid fading edge)
    // ================================================================
    private static class SlimScrollView extends ScrollView {
        private static final int ACTIVE_ALPHA = 153;
        private static final int LOGIN_IDLE_ALPHA = 110;
        private static final int IDLE_ALPHA = 0;

        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int accentColor = ModxTheme.ACCENT;
        private int solidBgColor = ModxTheme.PAGE;

        void setAccentColor(int c) {
            this.accentColor = c;
            invalidate();
        }

        void setSolidBgColor(int c) {
            this.solidBgColor = c;
        }

        @Override
        public int getSolidColor() {
            return solidBgColor;
        }
        private final RectF rect = new RectF();
        private final float density;
        private final int touchSlop;
        private int barAlpha = IDLE_ALPHA;
        private boolean scrollingEnabled = true;
        private boolean loginScrollMode = false;
        private float downX, downY;
        private boolean horizontalLock = false;
        private boolean verticalLock = false;
        private Runnable onUserVerticalScrollListener = null;

        void setOnUserVerticalScrollListener(Runnable r) {
            this.onUserVerticalScrollListener = r;
        }

        void setLoginScrollMode(boolean loginMode) {
            this.loginScrollMode = loginMode;
            if (loginMode) {
                if (scrollingEnabled && barAlpha < LOGIN_IDLE_ALPHA) {
                    barAlpha = LOGIN_IDLE_ALPHA;
                }
                invalidate();
            } else {
                horizontalLock = false;
                verticalLock = false;
                if (!scrollingEnabled) {
                    barAlpha = IDLE_ALPHA;
                }
                invalidate();
            }
        }

        void setScrollingEnabled(boolean enabled) {
            if (this.scrollingEnabled == enabled) {
                if (enabled && loginScrollMode && barAlpha < LOGIN_IDLE_ALPHA) {
                    barAlpha = LOGIN_IDLE_ALPHA;
                    invalidate();
                }
                return;
            }
            this.scrollingEnabled = enabled;
            if (!enabled) {
                removeCallbacks(fadeRunnable);
                barAlpha = IDLE_ALPHA;
                if (getScrollX() != 0 || getScrollY() != 0) {
                    super.scrollTo(0, 0);
                }
            } else if (loginScrollMode) {
                barAlpha = Math.max(barAlpha, LOGIN_IDLE_ALPHA);
            }
            invalidate();
        }

        void showScrollbarBriefly() {
            if (scrollingEnabled) {
                flashBar();
            }
        }

        private final Runnable fadeRunnable = new Runnable() {
            @Override
            public void run() {
                int targetIdle = (loginScrollMode && scrollingEnabled) ? LOGIN_IDLE_ALPHA : IDLE_ALPHA;
                barAlpha = Math.max(targetIdle, barAlpha - 25);
                invalidate();
                if (barAlpha > targetIdle) postDelayed(this, 30);
            }
        };

        SlimScrollView(Context context) {
            super(context);
            density = safeDisplayMetrics(context).density;
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            setVerticalScrollBarEnabled(false);
            setHorizontalScrollBarEnabled(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
            setWillNotDraw(false);
        }

        private void flashBar() {
            if (!scrollingEnabled) return;
            barAlpha = ACTIVE_ALPHA;
            removeCallbacks(fadeRunnable);
            postDelayed(fadeRunnable, 700);
            invalidate();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            if (!scrollingEnabled) return false;
            if (loginScrollMode) {
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downX = ev.getX();
                    downY = ev.getY();
                    horizontalLock = false;
                    verticalLock = false;
                } else if (action == MotionEvent.ACTION_MOVE) {
                    if (!horizontalLock && !verticalLock) {
                        float adx = Math.abs(ev.getX() - downX);
                        float ady = Math.abs(ev.getY() - downY);
                        if (adx > touchSlop || ady > touchSlop) {
                            if (adx > ady) {
                                horizontalLock = true;
                                return false;
                            } else {
                                verticalLock = true;
                            }
                        }
                    }
                    if (horizontalLock) {
                        return false;
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    horizontalLock = false;
                    verticalLock = false;
                }
            }
            return super.onInterceptTouchEvent(ev);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (!scrollingEnabled) return false;
            int prevScrollY = getScrollY();
            boolean res = super.onTouchEvent(ev);
            if (loginScrollMode
                    && ev.getActionMasked() == MotionEvent.ACTION_MOVE
                    && getScrollY() != prevScrollY
                    && onUserVerticalScrollListener != null) {
                onUserVerticalScrollListener.run();
            }
            return res;
        }

        @Override
        public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
            if (!scrollingEnabled) return false;
            return super.requestChildRectangleOnScreen(child, rectangle, immediate);
        }

        @Override
        public void scrollTo(int x, int y) {
            if (!scrollingEnabled) {
                if (getScrollX() != 0 || getScrollY() != 0) {
                    super.scrollTo(0, 0);
                }
                return;
            }
            super.scrollTo(x, y);
        }

        @Override
        protected void onScrollChanged(int l, int t, int oldl, int oldt) {
            super.onScrollChanged(l, t, oldl, oldt);
            if (scrollingEnabled && (l != oldl || t != oldt)) flashBar();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(fadeRunnable);
            super.onDetachedFromWindow();
        }

        @Override
        public void draw(Canvas canvas) {
            super.draw(canvas);
            if (!scrollingEnabled || getChildCount() == 0) return;

            final int effectiveAlpha = (loginScrollMode && scrollingEnabled)
                    ? Math.max(barAlpha, LOGIN_IDLE_ALPHA)
                    : barAlpha;
            if (effectiveAlpha <= 0) return;

            final int viewH = getHeight();
            final int contentH = getChildAt(0).getHeight();
            final int range = contentH - viewH;
            if (viewH <= 0 || range <= 0) return;

            final float inset = 4f * density;
            final float trackH = viewH - inset * 2f;
            float thumbH = trackH * viewH / (float) contentH;
            thumbH = Math.max(Math.min(24f * density, trackH), thumbH);

            final float progress = Math.max(0f, Math.min(1f, getScrollY() / (float) range));
            final float w = 3f * density;
            final float right = getScrollX() + getWidth() - 1.5f * density;
            final float left = right - w;
            final float trackTop = getScrollY() + inset;
            final float thumbTop = trackTop + (trackH - thumbH) * progress;
            final float r = w / 2f;

            trackPaint.setColor(ModxTheme.MUTED);
            trackPaint.setAlpha(effectiveAlpha * 24 / 255);
            rect.set(left, trackTop, right, trackTop + trackH);
            canvas.drawRoundRect(rect, r, r, trackPaint);

            thumbPaint.setColor(accentColor);
            thumbPaint.setAlpha(effectiveAlpha);
            rect.set(left, thumbTop, right, thumbTop + thumbH);
            canvas.drawRoundRect(rect, r, r, thumbPaint);
        }
    }

    private static class TabHolder {
        String name;
        FrameLayout root;
        LinearLayout contentRow;
        View indicator;
        ImageView icon;
        Drawable iconDrawable;
        TextView label;
    }

    // ================================================================
    // Resize handle touch listener
    // ================================================================
    private View.OnTouchListener resizeTouchListener = new View.OnTouchListener() {
        private int startW, startH;
        private float startX, startY;
        private boolean hasDraggedResize = false;
        private boolean wasAtBoundX = false;
        private boolean wasAtBoundY = false;
        private long lastTapUpTime = 0L;
        private int resizeSlop = -1;

        private int getResizeSlop(View v) {
            if (resizeSlop < 0) {
                Context ctx = (getContext != null) ? getContext : (v != null ? v.getContext() : null);
                if (ctx != null) {
                    resizeSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
                } else {
                    resizeSlop = dp(8);
                }
            }
            return resizeSlop;
        }

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                        cancelAllDrags();
                        startW = menuFrame.getWidth();
                        startH = menuFrame.getHeight();
                        if (startW <= 0) startW = Menu.this.dp(MENU_WIDTH);
                        if (startH <= 0) startH = Menu.this.dp(MENU_HEIGHT);
                        startX = event.getRawX();
                        startY = event.getRawY();
                        hasDraggedResize = false;
                        wasAtBoundX = false;
                        wasAtBoundY = false;
                        if (!isLoggedIn) {
                            loginResizingNow = true;
                            if (activeLoginHelper != null) {
                                activeLoginHelper.setMenuWindowDragging(true);
                            }
                        }
                        if (resizeHandle != null) {
                            resizeHandle.setActive(true);
                        }
                        return true;
                    }
                case MotionEvent.ACTION_MOVE: {
                        float fdx = event.getRawX() - startX;
                        float fdy = event.getRawY() - startY;
                        int slop = getResizeSlop(v);
                        if (!hasDraggedResize && (Math.abs(fdx) > slop || Math.abs(fdy) > slop)) {
                            hasDraggedResize = true;
                            if (!isLoggedIn) {
                                loginUserResized = true;
                            }
                        }
                        int dx = (int) fdx;
                        int dy = (int) fdy;
                        int rawW = startW + dx;
                        int rawH = startH + dy;

                        int minW = Menu.this.dp(MIN_MENU_WIDTH_DP);
                        int minH = Menu.this.dp(MIN_MENU_HEIGHT_DP);
                        int maxW = Math.max(minW, Menu.this.screenW() - (vmParams != null ? vmParams.x : 0));
                        int maxH = Math.max(minH, Menu.this.screenH() - (vmParams != null ? vmParams.y : 0));
                        int newW = Math.max(minW, Math.min(rawW, maxW));
                        int newH = Math.max(minH, Math.min(rawH, maxH));

                        boolean atX = (rawW <= minW || rawW >= maxW);
                        boolean atY = (rawH <= minH || rawH >= maxH);
                        if ((atX && !wasAtBoundX) || (atY && !wasAtBoundY)) {
                            ModxTheme.hapticTick(v);
                        }
                        wasAtBoundX = atX;
                        wasAtBoundY = atY;

                        ViewGroup.LayoutParams mlp = menuFrame.getLayoutParams();
                        if (mlp.width != newW || mlp.height != newH) {
                            mlp.width  = newW;
                            mlp.height = newH;
                            menuFrame.setLayoutParams(mlp);
                        }

                        if (mWindowManager != null && rootFrame != null && vmParams != null) {
                            try {
                                mWindowManager.updateViewLayout(rootFrame, vmParams);
                            } catch (Exception e) {
                                if (BuildConfig.SEC_DIAG) {
                                    SecurityNative.diagUi("resize(MOVE) updateViewLayout failed: " + SecurityNative.diagException(e));
                                }
                            }
                        }
                        if (!isLoggedIn && contentScrollView instanceof SlimScrollView) {
                            ((SlimScrollView) contentScrollView).showScrollbarBriefly();
                        }
                        return true;
                    }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                        if (resizeHandle != null) {
                            resizeHandle.setActive(false);
                        }
                        if (mWindowManager != null && rootFrame != null && vmParams != null) {
                            try {
                                mWindowManager.updateViewLayout(rootFrame, vmParams);
                            } catch (Exception e) {
                                if (BuildConfig.SEC_DIAG) {
                                    SecurityNative.diagUi("resize(END) updateViewLayout failed: " + SecurityNative.diagException(e));
                                }
                            }
                        }
                        boolean doubleTapReset = false;
                        if (event.getActionMasked() == MotionEvent.ACTION_UP && !hasDraggedResize) {
                            long now = android.os.SystemClock.uptimeMillis();
                            if (lastTapUpTime > 0L && (now - lastTapUpTime) <= 320L) {
                                lastTapUpTime = 0L;
                                doubleTapReset = true;
                            } else {
                                lastTapUpTime = now;
                            }
                        } else {
                            lastTapUpTime = 0L;
                        }
                        if (doubleTapReset) {
                            loginResizingNow = false;
                            if (!isLoggedIn && activeLoginHelper != null) {
                                activeLoginHelper.setMenuWindowDragging(false);
                            }
                            resetWindowSizeToDefault();
                            showMenuToast("Window size reset");
                            return true;
                        }
                        if (hasDraggedResize && menuFrame != null) {
                            ViewGroup.LayoutParams savedLp = menuFrame.getLayoutParams();
                            if (savedLp != null && savedLp.width > 0 && savedLp.height > 0) {
                                Preferences.setSavedMenuSize(getContext, savedLp.width, savedLp.height, true);
                            }
                        }
                        if (!isLoggedIn && contentScrollView != null) {
                            contentScrollView.post(new Runnable() {
                                @Override
                                public void run() {
                                    updateLoginOverflowScroll(true);
                                    loginResizingNow = false;
                                    if (activeLoginHelper != null) {
                                        activeLoginHelper.setMenuWindowDragging(false);
                                    }
                                }
                            });
                        } else {
                            loginResizingNow = false;
                            if (!isLoggedIn && activeLoginHelper != null) {
                                activeLoginHelper.setMenuWindowDragging(false);
                            }
                        }
                        return true;
                    }
            }
            return false;
        }
    };

    // ================================================================
    // Responsive layout: unified scale + Regular / Compact / Mini tokens
    // ================================================================
    private ModxTheme.MenuScaleTokens ensureScaleTokens() {
        if (currentTokens != null) return currentTokens;
        int w = (menuFrame != null && menuFrame.getWidth() > 0) ? menuFrame.getWidth() : dp(MENU_WIDTH);
        int h = (menuFrame != null && menuFrame.getHeight() > 0) ? menuFrame.getHeight() : dp(MENU_HEIGHT);
        currentTokens = ModxTheme.resolveMenuTokens(getContext, w, h, MENU_WIDTH, MENU_HEIGHT);
        return currentTokens;
    }

    private void applyResponsiveScale(int menuWidthPx) {
        int h = (menuFrame != null && menuFrame.getHeight() > 0) ? menuFrame.getHeight() : dp(MENU_HEIGHT);
        applyResponsiveScale(menuWidthPx, h);
    }

    private int effectiveSidebarWidthPx(ModxTheme.MenuScaleTokens tokens) {
        if (!isLoggedIn) return 0;
        if (tokens == null) return ModxTheme.dp(getContext, ModxTheme.RAIL_WIDTH_DP);
        if (focusMode) {
            return tokens.railWidthPx;
        }
        return tokens.sidebarWidthPx;
    }

    private void applyResponsiveScale(int menuWidthPx, int menuHeightPx) {
        if (menuWidthPx <= 0 || menuHeightPx <= 0) return;
        int scaleRefH = !isLoggedIn ? Math.max(menuHeightPx, dp(MENU_HEIGHT)) : menuHeightPx;
        ModxTheme.MenuScaleTokens tokens = ModxTheme.resolveMenuTokens(
                getContext, menuWidthPx, scaleRefH, MENU_WIDTH, MENU_HEIGHT);

        int targetSidebarW = effectiveSidebarWidthPx(tokens);
        boolean effectiveIconOnly = SHOW_TAB_ICONS && (tokens.sidebarIconOnly || (isLoggedIn && focusMode));

        boolean loginNeedsScale = !isLoggedIn && activeLoginHelper != null
                && Math.abs(tokens.scale - lastLoginAppliedScale) >= 0.01f;
        boolean sizeChanged = (menuWidthPx != lastScaledW || menuHeightPx != lastScaledH);
        boolean classChanged = (currentTokens == null || currentTokens.sizeClass != tokens.sizeClass);
        boolean changed = sizeChanged
                || classChanged
                || (isLoggedIn != lastScaledLoggedIn)
                || Math.abs(tokens.scale - currentScale) >= 0.01f
                || effectiveIconOnly != compactMode
                || targetSidebarW != lastSidebarW
                || loginNeedsScale;
        if (!changed) return;

        lastScaledW = menuWidthPx;
        lastScaledH = menuHeightPx;
        lastScaledLoggedIn = isLoggedIn;
        currentTokens = tokens;
        currentScale = tokens.scale;
        compactMode = effectiveIconOnly;

        if (sidebarFrame != null) {
            int desiredVis = isLoggedIn ? View.VISIBLE : View.GONE;
            if (sidebarFrame.getVisibility() != desiredVis) {
                sidebarFrame.setVisibility(desiredVis);
            }
            if (focusAnimator == null || !focusAnimator.isRunning()) {
                ViewGroup.LayoutParams slp = sidebarFrame.getLayoutParams();
                if (slp != null && (slp.width != targetSidebarW || targetSidebarW != lastSidebarW)) {
                    slp.width = targetSidebarW;
                    sidebarFrame.setLayoutParams(slp);
                }
                lastSidebarW = targetSidebarW;
            }
        }
        updateBottomDividerVisibility();

        clearFirstCardSafeZone();
        applyHeaderMetrics(tokens);
        applyFooterMetrics(tokens);
        applyResizeGripAndToastMetrics(tokens);
        applyFocusControlsMetrics(tokens);
        applyUndoSnackbarMetrics(tokens);
        applyContentStagePadding(tokens);
        rescaleAll();
        applyTabMetrics(tokens);
        applyModeCardsMetrics(tokens);
        applyColorPickerMetrics(tokens);
        applyFirstCardSafeZone(tokens);
        updateHeaderWaveState();
    }

    private void applyHeaderMetrics(ModxTheme.MenuScaleTokens tokens) {
        if (tokens == null) return;
        if (mHeaderView != null) {
            mHeaderView.setMinimumHeight(tokens.headerMinHeightPx);
            mHeaderView.setPadding(tokens.headerPadHPx, tokens.headerPadVPx,
                    tokens.headerPadHPx, tokens.headerPadVPx);
        }
        if (mTitleView != null) {
            mTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.titleSizeSp);
        }
        if (mTitleDot != null) {
            ViewGroup.LayoutParams dlp = mTitleDot.getLayoutParams();
            if (dlp != null) {
                dlp.width = tokens.titleDotPx;
                dlp.height = tokens.titleDotPx;
                mTitleDot.setLayoutParams(dlp);
            }
        }
        if (mSubTitleView != null) {
            mSubTitleView.setVisibility(tokens.subtitleVisible ? View.VISIBLE : View.GONE);
            if (tokens.subtitleVisible) {
                mSubTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.subtitleSizeSp);
            }
        }
        if (mSettingsBox != null) {
            ViewGroup.LayoutParams blp = mSettingsBox.getLayoutParams();
            if (blp != null) {
                blp.width = tokens.gearBoxPx;
                blp.height = tokens.gearBoxPx;
                mSettingsBox.setLayoutParams(blp);
            }
        }
        if (mSettingsIcon != null) {
            ViewGroup.LayoutParams ilp = mSettingsIcon.getLayoutParams();
            if (ilp != null) {
                ilp.width = tokens.gearIconPx;
                ilp.height = tokens.gearIconPx;
                mSettingsIcon.setLayoutParams(ilp);
            }
            mSettingsIcon.setImageDrawable(ModxIcons.settings(COLOR_ACCENT, tokens.gearIconPx));
        }
    }

    private void applyFooterMetrics(ModxTheme.MenuScaleTokens tokens) {
        if (tokens == null || mBottomBar == null) return;
        mBottomBar.setPadding(tokens.footerPadStartPx, tokens.footerPadVPx,
                tokens.footerPadEndPx, tokens.footerPadVPx);

        if (mHideBtn != null && mHideBtn.getParent() instanceof View) {
            View hideWrap = (View) mHideBtn.getParent();
            ViewGroup.LayoutParams hlp = hideWrap.getLayoutParams();
            if (hlp instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lhp = (LinearLayout.LayoutParams) hlp;
                lhp.width = 0;
                lhp.height = tokens.footerBtnHeightPx;
                lhp.weight = 1f;
                lhp.setMargins(0, 0, tokens.footerGapPx, 0);
                hideWrap.setLayoutParams(lhp);
            }
        }
        if (mMinimizeBtn != null) {
            ViewGroup.LayoutParams mlp = mMinimizeBtn.getLayoutParams();
            if (mlp instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lmp = (LinearLayout.LayoutParams) mlp;
                lmp.width = 0;
                lmp.height = tokens.footerBtnHeightPx;
                lmp.weight = 1f;
                lmp.setMargins(0, 0, 0, 0);
                mMinimizeBtn.setLayoutParams(lmp);
            }
        }

        int padH = tokens.footerIconOnly ? dp(4) : dp(8);
        if (mHideBtn != null) mHideBtn.setPadding(padH, 0, padH, 0);
        if (mMinimizeBtn != null) mMinimizeBtn.setPadding(padH, 0, padH, 0);

        if (mHideIcon != null) {
            ViewGroup.LayoutParams ilp = mHideIcon.getLayoutParams();
            if (ilp instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams l = (LinearLayout.LayoutParams) ilp;
                l.width = tokens.footerBtnIconPx;
                l.height = tokens.footerBtnIconPx;
                l.setMargins(0, 0, tokens.footerIconOnly ? 0 : dp(5), 0);
                mHideIcon.setLayoutParams(l);
            }
            mHideIcon.setImageDrawable(ModxIcons.power(ModxTheme.MUTED, tokens.footerBtnIconPx));
        }
        if (mMinimizeIcon != null) {
            ViewGroup.LayoutParams ilp = mMinimizeIcon.getLayoutParams();
            if (ilp instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams l = (LinearLayout.LayoutParams) ilp;
                l.width = tokens.footerBtnIconPx;
                l.height = tokens.footerBtnIconPx;
                l.setMargins(0, 0, tokens.footerIconOnly ? 0 : dp(5), 0);
                mMinimizeIcon.setLayoutParams(l);
            }
            mMinimizeIcon.setImageDrawable(ModxIcons.minimize(ModxTheme.MUTED, tokens.footerBtnIconPx));
        }

        if (mHideLabel != null) {
            mHideLabel.setVisibility(tokens.footerIconOnly ? View.GONE : View.VISIBLE);
            if (!tokens.footerIconOnly) {
                mHideLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.footerBtnFontSp);
            }
        }
        if (mMinimizeLabel != null) {
            mMinimizeLabel.setVisibility(tokens.footerIconOnly ? View.GONE : View.VISIBLE);
            if (!tokens.footerIconOnly) {
                mMinimizeLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.footerBtnFontSp);
            }
        }
    }

    private void applyResizeGripAndToastMetrics(ModxTheme.MenuScaleTokens tokens) {
        if (tokens == null) return;
        if (resizeHandle != null) {
            ViewGroup.LayoutParams glp = resizeHandle.getLayoutParams();
            if (glp != null && (glp.width != tokens.gripTouchPx || glp.height != tokens.gripTouchPx)) {
                glp.width = tokens.gripTouchPx;
                glp.height = tokens.gripTouchPx;
                resizeHandle.setLayoutParams(glp);
            }
        }
        if (mMenuToastView != null) {
            mMenuToastView.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.snackbarFontSp);
            mMenuToastView.setPadding(tokens.snackbarPadHPx, tokens.snackbarPadVPx,
                    tokens.snackbarPadHPx, tokens.snackbarPadVPx);
            int targetBottomMargin = (isLoggedIn && focusMode)
                    ? dp(10)
                    : tokens.snackbarBottomMarginPx;
            if (mUndoSnackbar != null && mUndoSnackbar.getVisibility() == View.VISIBLE) {
                targetBottomMargin += dp(48);
            }
            ViewGroup.LayoutParams tlp = mMenuToastView.getLayoutParams();
            if (tlp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams ftlp = (FrameLayout.LayoutParams) tlp;
                if (ftlp.bottomMargin != targetBottomMargin) {
                    ftlp.setMargins(dp(12), 0, dp(12), targetBottomMargin);
                    mMenuToastView.setLayoutParams(ftlp);
                }
            }
        }
    }

    private void rescaleAll() {
        if (!isLoggedIn && activeLoginHelper != null) {
            scaleTextViewsIn(mBottomBar);
            lastLoginAppliedScale = currentScale;
            activeLoginHelper.applyScale(currentScale);
            if (contentScrollView != null) {
                contentScrollView.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isLoggedIn) return;
                        if (!loginUserResized) {
                            applyComputedLoginDefaultHeight(loginResizingNow);
                        } else {
                            updateLoginOverflowScroll(loginResizingNow);
                        }
                    }
                });
            }
            return;
        }
        scaleTextViewsIn(mExpanded);
        // category pages that are not currently attached
        for (LinearLayout cat : categoryViewsMap.values()) {
            if (cat != null && cat.getParent() == null) scaleTextViewsIn(cat);
        }
        // refresh spinner rows so they follow the new scale
        for (ArrayAdapter<String> ad : spinnerAdapters) {
            try { ad.notifyDataSetChanged(); } catch (Exception ignored) {}
        }
    }

    private void scaleTextViewsIn(View v) {
        if (v == null) return;
        if (v instanceof WebView || v instanceof AdapterView) return;

        if (v instanceof ToggleView) {
            ((ToggleView) v).setScale(currentScale);
        } else if (v instanceof TextView) {
            TextView tv = (TextView) v;
            if ("no_scale".equals(tv.getTag())) return;
            float[] base = textBase.get(tv);
            if (base == null) {
                base = new float[] {
                    tv.getTextSize(),        // px
                    tv.getPaddingLeft(),
                    tv.getPaddingTop(),
                    tv.getPaddingRight(),
                    tv.getPaddingBottom()
                };
                textBase.put(tv, base);
            }
            float s = currentScale;
            try {
                tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, base[0] * s);
                tv.setPadding((int) (base[1] * s), (int) (base[2] * s), (int) (base[3] * s), (int) (base[4] * s));
            } catch (Exception ignored) {}
        } else if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                scaleTextViewsIn(vg.getChildAt(i));
            }
        }
    }

    private void applyTabMetrics() {
        applyTabMetrics(ensureScaleTokens());
    }

    private void refreshTabVerticalSpacing(ModxTheme.MenuScaleTokens tokens) {
        if (sidebarLayout == null || tokens == null) return;
        int gapPx = tokens.railTabGapPx;
        int lastVisibleIdx = -1;
        int count = sidebarLayout.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = sidebarLayout.getChildAt(i);
            if (c != null && c.getVisibility() != View.GONE) {
                lastVisibleIdx = i;
            }
        }
        for (int i = 0; i < count; i++) {
            View c = sidebarLayout.getChildAt(i);
            if (c == null) continue;
            ViewGroup.LayoutParams lpRaw = c.getLayoutParams();
            if (lpRaw instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) lpRaw;
                int desiredBottom = (i == lastVisibleIdx) ? 0 : gapPx;
                if (lp.topMargin != 0 || lp.bottomMargin != desiredBottom
                        || lp.leftMargin != 0 || lp.rightMargin != 0) {
                    lp.setMargins(0, 0, 0, desiredBottom);
                    c.setLayoutParams(lp);
                }
            }
        }
    }

    private void applyTabMetrics(ModxTheme.MenuScaleTokens tokens) {
        if (tokens == null) return;
        boolean iconOnlyGlobal = SHOW_TAB_ICONS && (tokens.sidebarIconOnly || (isLoggedIn && focusMode));
        int labelGapPx = ModxTheme.dp(getContext, ModxTheme.TAB_LABEL_GAP_DP);

        if (sidebarScroll != null) {
            sidebarScroll.setSmoothScrollingEnabled(true);
            sidebarScroll.setVerticalFadingEdgeEnabled(true);
            sidebarScroll.setFadingEdgeLength(tokens.railFadePx);
        }

        if (sidebarLayout != null) {
            int sidePadH = iconOnlyGlobal ? tokens.railPadHPx : tokens.tabPadHPx;
            int sidePadV = tokens.railPadVPx;
            sidebarLayout.setGravity(iconOnlyGlobal ? Gravity.CENTER_HORIZONTAL : Gravity.NO_GRAVITY);
            if (sidebarLayout.getPaddingLeft() != sidePadH
                    || sidebarLayout.getPaddingTop() != sidePadV
                    || sidebarLayout.getPaddingRight() != sidePadH
                    || sidebarLayout.getPaddingBottom() != sidePadV) {
                sidebarLayout.setPadding(sidePadH, sidePadV, sidePadH, sidePadV);
            }
        }

        for (TabHolder h : tabHolders) {
            boolean iconOnly = iconOnlyGlobal && h.icon != null;
            ViewGroup.LayoutParams rlpRaw = h.root.getLayoutParams();
            if (rlpRaw instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams rlp = (LinearLayout.LayoutParams) rlpRaw;
                int targetW = iconOnly ? tokens.railTargetPx : MATCH_PARENT;
                int targetH = iconOnly ? tokens.railTargetPx : WRAP_CONTENT;
                int targetGravity = iconOnly ? Gravity.CENTER_HORIZONTAL : Gravity.NO_GRAVITY;
                if (rlp.width != targetW || rlp.height != targetH || rlp.gravity != targetGravity) {
                    rlp.width = targetW;
                    rlp.height = targetH;
                    rlp.gravity = targetGravity;
                    h.root.setLayoutParams(rlp);
                }
            }
            h.root.setClipChildren(false);
            h.root.setClipToPadding(false);
            h.root.setMinimumWidth(iconOnly ? tokens.railTargetPx : 0);
            h.root.setMinimumHeight(iconOnly ? tokens.railTargetPx : tokens.tabMinHeightPx);
            h.root.setPadding(0, 0, 0, 0);

            if (h.contentRow != null) {
                ViewGroup.LayoutParams clpRaw = h.contentRow.getLayoutParams();
                if (clpRaw instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams clp = (FrameLayout.LayoutParams) clpRaw;
                    int desiredCH = iconOnly ? MATCH_PARENT : WRAP_CONTENT;
                    if (clp.width != MATCH_PARENT || clp.height != desiredCH || clp.gravity != Gravity.CENTER) {
                        clp.width = MATCH_PARENT;
                        clp.height = desiredCH;
                        clp.gravity = Gravity.CENTER;
                        h.contentRow.setLayoutParams(clp);
                    }
                }
                h.contentRow.setGravity(iconOnly ? Gravity.CENTER : Gravity.CENTER_VERTICAL);
                if (iconOnly) {
                    h.contentRow.setPadding(0, 0, 0, 0);
                } else {
                    h.contentRow.setPadding(tokens.tabPadHPx, tokens.tabPadVPx, tokens.tabPadHPx, tokens.tabPadVPx);
                }
            }

            if (h.indicator != null) {
                h.indicator.setVisibility(View.VISIBLE);
                ViewGroup.LayoutParams indLpRaw = h.indicator.getLayoutParams();
                if (indLpRaw instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams indLp = (FrameLayout.LayoutParams) indLpRaw;
                    int indW = iconOnly ? tokens.railIndicatorWpx : tokens.tabIndicatorWpx;
                    int indH = iconOnly ? tokens.railIndicatorHpx : tokens.tabIndicatorHpx;
                    if (indLp.width != indW || indLp.height != indH
                            || indLp.gravity != (Gravity.LEFT | Gravity.CENTER_VERTICAL)
                            || indLp.leftMargin != 0 || indLp.rightMargin != 0) {
                        indLp.width = indW;
                        indLp.height = indH;
                        indLp.gravity = Gravity.LEFT | Gravity.CENTER_VERTICAL;
                        indLp.setMargins(0, 0, 0, 0);
                        h.indicator.setLayoutParams(indLp);
                    }
                    h.indicator.setPivotY(indH * 0.5f);
                }
            }

            if (h.icon != null) {
                int iconSizePx = iconOnly ? tokens.railIconPx : tokens.tabIconPx;
                ViewGroup.LayoutParams ilpRaw = h.icon.getLayoutParams();
                if (ilpRaw instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams ilp = (LinearLayout.LayoutParams) ilpRaw;
                    if (ilp.width != iconSizePx || ilp.height != iconSizePx
                            || ilp.leftMargin != 0 || ilp.rightMargin != 0
                            || ilp.topMargin != 0 || ilp.bottomMargin != 0) {
                        ilp.width = iconSizePx;
                        ilp.height = iconSizePx;
                        ilp.setMargins(0, 0, 0, 0);
                        h.icon.setLayoutParams(ilp);
                    }
                }
                if (h.iconDrawable instanceof SvgIcon) {
                    ((SvgIcon) h.iconDrawable).setIntrinsicSizePx(iconSizePx);
                }
            }

            if (h.label != null) {
                h.label.setVisibility(iconOnly ? View.GONE : View.VISIBLE);
                if (!iconOnly) {
                    h.label.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.tabFontSp);
                    ViewGroup.LayoutParams tlpRaw = h.label.getLayoutParams();
                    if (tlpRaw instanceof LinearLayout.LayoutParams) {
                        LinearLayout.LayoutParams tlp = (LinearLayout.LayoutParams) tlpRaw;
                        int wantLeft = SHOW_TAB_ICONS ? labelGapPx : 0;
                        if (tlp.leftMargin != wantLeft) {
                            tlp.setMargins(wantLeft, 0, 0, 0);
                            h.label.setLayoutParams(tlp);
                        }
                    }
                }
            }

            styleTab(h, isTabSelected(h), false);
        }

        refreshTabVerticalSpacing(tokens);
    }

    private void ensureSelectedTabVisible(final boolean smooth) {
        if (sidebarScroll == null || sidebarLayout == null) return;
        TabHolder found = null;
        for (int i = 0; i < tabHolders.size(); i++) {
            TabHolder t = tabHolders.get(i);
            if (isTabSelected(t)) {
                found = t;
                break;
            }
        }
        final TabHolder sel = found;
        if (sel == null || sel.root == null) return;
        final ModxTheme.MenuScaleTokens tokens = ensureScaleTokens();
        final int margin = tokens.railPadVPx;
        sidebarScroll.post(new Runnable() {
            @Override
            public void run() {
                if (sidebarScroll == null || sel.root == null || sel.root.getParent() == null) return;
                int viewH = sidebarScroll.getHeight();
                if (viewH <= 0) return;
                int top = sel.root.getTop();
                int bottom = sel.root.getBottom();
                int curY = sidebarScroll.getScrollY();
                int targetY = curY;
                if (top - margin < curY) {
                    targetY = Math.max(0, top - margin);
                } else if (bottom + margin > curY + viewH) {
                    targetY = Math.max(0, bottom + margin - viewH);
                }
                if (targetY != curY) {
                    if (smooth) {
                        sidebarScroll.smoothScrollTo(0, targetY);
                    } else {
                        sidebarScroll.scrollTo(0, targetY);
                    }
                }
            }
        });
    }

    // ================================================================
    // Window drag (title bar + collapsed icon + Focus mini pill grip)
    // ================================================================
    private View.OnTouchListener onTouchListener() {
        return new View.OnTouchListener() {
            private float initialTouchX, initialTouchY;
            private int   initialX, initialY;
            private boolean moved;
            private final int slop = ViewConfiguration.get(getContext).getScaledTouchSlop();

            private void setAncestorsDisallowIntercept(View v, boolean disallow) {
                if (v == null) return;
                ViewParent p = v.getParent();
                while (p != null) {
                    p.requestDisallowInterceptTouchEvent(disallow);
                    p = p.getParent();
                }
            }

            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (vmParams == null) return true;
                switch (motionEvent.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        cancelAllDrags();
                        setAncestorsDisallowIntercept(view, true);
                        initialX = vmParams.x;
                        initialY = vmParams.y;
                        initialTouchX = motionEvent.getRawX();
                        initialTouchY = motionEvent.getRawY();
                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE: {
                            setAncestorsDisallowIntercept(view, true);
                            float dx = motionEvent.getRawX() - initialTouchX;
                            float dy = motionEvent.getRawY() - initialTouchY;
                            if (!moved && (Math.abs(dx) > slop || Math.abs(dy) > slop)) {
                                moved = true;
                                if (!isLoggedIn && activeLoginHelper != null) {
                                    activeLoginHelper.setMenuWindowDragging(true);
                                }
                            }
                            if (moved) {
                                menuFrame.setAlpha(0.7f);
                                mCollapsed.setAlpha(0.6f);
                                moveWindow(initialX + (int) dx, initialY + (int) dy);
                            }
                            return true;
                        }

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        menuFrame.setAlpha(1f);
                        mCollapsed.setAlpha(iconHiddenByUser ? 0f : ICON_ALPHA);
                        setAncestorsDisallowIntercept(view, false);
                        if (moved && vmParams != null) {
                            Preferences.setSavedMenuPosition(getContext, vmParams.x, vmParams.y);
                        }
                        if (moved && !isLoggedIn && activeLoginHelper != null) {
                            activeLoginHelper.setMenuWindowDragging(false);
                        }
                        if (!moved && motionEvent.getActionMasked() == MotionEvent.ACTION_UP) {
                            if (isViewCollapsed()) {
                                try {
                                    expandMenu();
                                } catch (NullPointerException e) {}
                            } else if (!isLoggedIn && activeLoginHelper != null) {
                                activeLoginHelper.dismissTextActionMode();
                            }
                        }
                        return true;

                    default:
                        return false;
                }
            }
        };
    }

    // ================================================================
    // Focus mini-pill expanded grip touch container (>= 40dp x 40dp hit rect)
    // + Feature item long-press drag reorder
    // ================================================================
    private final class ContentStageFrameLayout extends FrameLayout {
        private final Rect tmpRect = new Rect();
        private final Rect hitRect = new Rect();
        private boolean gripDragActive = false;
        private boolean delegatedActionActive = false;
        private boolean itemDragTracking = false;

        ContentStageFrameLayout(Context ctx) {
            super(ctx);
        }

        private boolean isPointInChild(View child, int fx, int fy) {
            if (child == null || child.getVisibility() != View.VISIBLE || child.getWidth() <= 0) {
                return false;
            }
            try {
                tmpRect.set(0, 0, child.getWidth(), child.getHeight());
                offsetDescendantRectToMyCoords(child, tmpRect);
                return tmpRect.contains(fx, fy);
            } catch (IllegalArgumentException ignored) {
                return false;
            }
        }

        private boolean isPointInExpandedActionBtn(View child, int fx, int fy, boolean extendRight) {
            if (child == null || child.getVisibility() != View.VISIBLE
                    || child.getWidth() <= 0 || child.getHeight() <= 0) {
                return false;
            }
            try {
                tmpRect.set(0, 0, child.getWidth(), child.getHeight());
                offsetDescendantRectToMyCoords(child, tmpRect);
                int minTarget = dp(36);
                int cy = tmpRect.centerY();
                int halfH = Math.max(minTarget / 2, tmpRect.height() / 2);
                int left = tmpRect.left;
                int right = extendRight ? Math.max(tmpRect.right, tmpRect.left + minTarget) : tmpRect.right;
                hitRect.set(left, cy - halfH, right, cy + halfH);
                return hitRect.contains(fx, fy);
            } catch (IllegalArgumentException ignored) {
                return false;
            }
        }

        private boolean isPointInAnyFocusActionBtn(int fx, int fy) {
            return isPointInExpandedActionBtn(mFocusPillExitBtn, fx, fy, false)
                    || isPointInExpandedActionBtn(mFocusPillMinBtn, fx, fy, false)
                    || isPointInExpandedActionBtn(mFocusPillHideBtn, fx, fy, true);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                gripDragActive = false;
                delegatedActionActive = false;
                itemDragTracking = false;
                int fx = Math.round(ev.getX());
                int fy = Math.round(ev.getY());
                if (isLoggedIn && focusMode
                        && mFocusMiniPill != null && mFocusMiniPill.getVisibility() == View.VISIBLE
                        && mFocusPillGripWrap != null && mFocusPillGripWrap.getVisibility() == View.VISIBLE
                        && mFocusPillDragListener != null) {
                    boolean onActionBtn = isPointInAnyFocusActionBtn(fx, fy);
                    if (onActionBtn && !isPointInChild(mFocusMiniPill, fx, fy)
                            && mFocusPillTouchDelegate != null) {
                        if (mFocusPillTouchDelegate.onTouchEvent(ev)) {
                            delegatedActionActive = true;
                            if (contentScrollView != null) {
                                contentScrollView.requestDisallowInterceptTouchEvent(true);
                            }
                            requestDisallowInterceptTouchEvent(true);
                            return true;
                        }
                    }
                    if (!onActionBtn && mFocusPillGripWrap.getWidth() > 0 && mFocusPillGripWrap.getHeight() > 0) {
                        try {
                            tmpRect.set(0, 0, mFocusPillGripWrap.getWidth(), mFocusPillGripWrap.getHeight());
                            offsetDescendantRectToMyCoords(mFocusPillGripWrap, tmpRect);
                            int minHit = dp(40);
                            int cx = tmpRect.centerX();
                            int cy = tmpRect.centerY();
                            int halfW = Math.max(minHit / 2, tmpRect.width() / 2);
                            int halfH = Math.max(minHit / 2, tmpRect.height() / 2);
                            hitRect.set(cx - halfW, cy - halfH, cx + halfW, cy + halfH);
                            if (hitRect.contains(fx, fy)) {
                                gripDragActive = true;
                                if (contentScrollView != null) {
                                    contentScrollView.requestDisallowInterceptTouchEvent(true);
                                }
                                requestDisallowInterceptTouchEvent(true);
                                return mFocusPillDragListener.onTouch(mFocusPillGripWrap, ev);
                            }
                        } catch (IllegalArgumentException ignored) { }
                    }
                }
                boolean onFloatingOverlay = isPointInChild(mFocusToggleBtn, fx, fy)
                        || isPointInChild(mFocusMiniPill, fx, fy)
                        || (isLoggedIn && focusMode && isPointInAnyFocusActionBtn(fx, fy))
                        || isPointInChild(mUndoSnackbar, fx, fy);
                if (!onFloatingOverlay && itemReorderController != null) {
                    itemDragTracking = true;
                    if (itemReorderController.dispatchTouchEvent(ev)) {
                        return true;
                    }
                }
                return super.dispatchTouchEvent(ev);
            }

            if (delegatedActionActive && mFocusPillTouchDelegate != null) {
                boolean handled = mFocusPillTouchDelegate.onTouchEvent(ev);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    delegatedActionActive = false;
                    if (contentScrollView != null) {
                        contentScrollView.requestDisallowInterceptTouchEvent(false);
                    }
                    requestDisallowInterceptTouchEvent(false);
                }
                return handled;
            }

            if (gripDragActive && mFocusPillGripWrap != null && mFocusPillDragListener != null) {
                if (contentScrollView != null) {
                    contentScrollView.requestDisallowInterceptTouchEvent(true);
                }
                requestDisallowInterceptTouchEvent(true);
                boolean handled = mFocusPillDragListener.onTouch(mFocusPillGripWrap, ev);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    gripDragActive = false;
                    if (contentScrollView != null) {
                        contentScrollView.requestDisallowInterceptTouchEvent(false);
                    }
                    requestDisallowInterceptTouchEvent(false);
                }
                return handled;
            }

            if (itemDragTracking && itemReorderController != null) {
                boolean consumed = itemReorderController.dispatchTouchEvent(ev);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    itemDragTracking = false;
                }
                if (consumed) {
                    return true;
                }
            }
            return super.dispatchTouchEvent(ev);
        }
    }

    // ================================================================
    // Feature A: Sidebar drag-and-drop container (long-press ~350ms + drag)
    // Normal vertical drag continues scrolling sidebarScroll; long-press lifts tab,
    // or long-press on top dead zone / empty area below last tab drags window.
    // ================================================================
    private final class SidebarDragFrameLayout extends FrameLayout {
        private final int touchSlop;

        SidebarDragFrameLayout(Context ctx) {
            super(ctx);
            this.touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        }

        private void startSidebarWindowDrag() {
            boolean tabDragRunning = (tabReorderController != null && tabReorderController.isDragActive());
            if (!isLoggedIn || tabDragRunning || vmParams == null) return;
            sidebarWinDragActive = true;
            sidebarWinStartX = vmParams.x;
            sidebarWinStartY = vmParams.y;
            ModxTheme.hapticTick(this);
            if (sidebarScroll != null) {
                long now = android.os.SystemClock.uptimeMillis();
                MotionEvent cancelEv = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0);
                sidebarScroll.dispatchTouchEvent(cancelEv);
                cancelEv.recycle();
                sidebarScroll.requestDisallowInterceptTouchEvent(true);
            }
            if (menuFrame != null) {
                menuFrame.setAlpha(0.7f);
            }
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN: {
                    cancelPendingSidebarWindowDrag();
                    if (isLoggedIn && !sidebarWinDragActive) {
                        if (tabReorderController != null) {
                            tabReorderController.dispatchTouchEvent(ev);
                        }
                        boolean tabTracked = (tabReorderController != null
                                && (tabReorderController.isDragActive() || tabReorderController.hasPendingLongPress()));
                        View touchedTab = (tabReorderController != null)
                                ? tabReorderController.findItemAtHostPoint(ev.getX(), ev.getY()) : null;
                        if (!tabTracked && touchedTab == null && isPointInSidebarWindowDragZone(ev.getY())) {
                            sidebarWinDownRawX = ev.getRawX();
                            sidebarWinDownRawY = ev.getRawY();
                            sidebarWinDragLongPressRunnable = new Runnable() {
                                @Override
                                public void run() {
                                    sidebarWinDragLongPressRunnable = null;
                                    boolean tabBusy = (tabReorderController != null
                                            && (tabReorderController.isDragActive() || tabReorderController.hasPendingLongPress()));
                                    if (!tabBusy && !sidebarWinDragActive) {
                                        startSidebarWindowDrag();
                                    }
                                }
                            };
                            mainHandler.postDelayed(sidebarWinDragLongPressRunnable, 350L);
                        }
                    }
                    return super.dispatchTouchEvent(ev);
                }

                case MotionEvent.ACTION_MOVE: {
                    if (sidebarWinDragActive) {
                        float dx = ev.getRawX() - sidebarWinDownRawX;
                        float dy = ev.getRawY() - sidebarWinDownRawY;
                        moveWindow(sidebarWinStartX + (int) dx, sidebarWinStartY + (int) dy);
                        return true;
                    }
                    if (tabReorderController != null && tabReorderController.dispatchTouchEvent(ev)) {
                        cancelPendingSidebarWindowDrag();
                        return true;
                    }
                    if (sidebarWinDragLongPressRunnable != null) {
                        float dx = ev.getRawX() - sidebarWinDownRawX;
                        float dy = ev.getRawY() - sidebarWinDownRawY;
                        if (Math.hypot(dx, dy) > touchSlop) {
                            cancelPendingSidebarWindowDrag();
                        }
                    }
                    return super.dispatchTouchEvent(ev);
                }

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    cancelPendingSidebarWindowDrag();
                    if (sidebarWinDragActive) {
                        sidebarWinDragActive = false;
                        if (menuFrame != null) menuFrame.setAlpha(1f);
                        if (vmParams != null) {
                            Preferences.setSavedMenuPosition(getContext, vmParams.x, vmParams.y);
                        }
                        if (sidebarScroll != null) {
                            sidebarScroll.requestDisallowInterceptTouchEvent(false);
                        }
                        return true;
                    }
                    if (tabReorderController != null && tabReorderController.dispatchTouchEvent(ev)) {
                        return true;
                    }
                    return super.dispatchTouchEvent(ev);
                }
            }
            return super.dispatchTouchEvent(ev);
        }
    }

    // ================================================================
    // Feature C: Swipe-dismissible UNDO snackbar container
    // ================================================================
    private final class UndoSnackbarLayout extends FrameLayout {
        private final int touchSlop;
        private float downRawX = 0f;
        private float downRawY = 0f;
        private boolean swiping = false;

        UndoSnackbarLayout(Context ctx) {
            super(ctx);
            this.touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    downRawX = ev.getRawX();
                    downRawY = ev.getRawY();
                    swiping = false;
                    break;
                case MotionEvent.ACTION_MOVE: {
                    float dx = ev.getRawX() - downRawX;
                    float dy = ev.getRawY() - downRawY;
                    if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy)) {
                        swiping = true;
                        if (getParent() != null) {
                            getParent().requestDisallowInterceptTouchEvent(true);
                        }
                        return true;
                    }
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    swiping = false;
                    break;
            }
            return super.onInterceptTouchEvent(ev);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    downRawX = ev.getRawX();
                    downRawY = ev.getRawY();
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float dx = ev.getRawX() - downRawX;
                    float dy = ev.getRawY() - downRawY;
                    if (!swiping && Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy)) {
                        swiping = true;
                    }
                    if (swiping) {
                        setTranslationX(dx);
                        int w = Math.max(1, getWidth());
                        setAlpha(Math.max(0.2f, 1f - Math.min(0.8f, Math.abs(dx) / (float) w)));
                        return true;
                    }
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (swiping) {
                        swiping = false;
                        float dx = getTranslationX();
                        int w = Math.max(1, getWidth());
                        if (action == MotionEvent.ACTION_UP && Math.abs(dx) > w * 0.28f) {
                            final float targetX = (dx >= 0f ? w : -w);
                            animate().translationX(targetX).alpha(0f).setDuration(140)
                                    .withEndAction(new Runnable() {
                                        @Override
                                        public void run() {
                                            dismissUndoSnackbar(true);
                                        }
                                    }).start();
                        } else {
                            animate().translationX(0f).alpha(1f).setDuration(140).start();
                        }
                        return true;
                    }
                    break;
                }
            }
            return super.onTouchEvent(ev);
        }
    }

    private static final class MenuResetSnapshot {
        boolean activeModeValid = false;
        int activeModeFeatNum = -1;
        String activeModeName = "";
        boolean teleportPadVisible = false;
        final HashMap<Integer, String> featNames = new HashMap<Integer, String>();
        final LinkedHashMap<Integer, Boolean> toggles = new LinkedHashMap<Integer, Boolean>();
        final LinkedHashMap<Integer, Boolean> otherButtons = new LinkedHashMap<Integer, Boolean>();
        final LinkedHashMap<Integer, Integer> seekBars = new LinkedHashMap<Integer, Integer>();
        final LinkedHashMap<Integer, Integer> spinners = new LinkedHashMap<Integer, Integer>();
        final LinkedHashMap<Integer, Boolean> checkBoxes = new LinkedHashMap<Integer, Boolean>();
        final LinkedHashMap<Integer, Integer> radioGroups = new LinkedHashMap<Integer, Integer>();
        final LinkedHashMap<Integer, Integer> colorPickers = new LinkedHashMap<Integer, Integer>();
        final LinkedHashMap<Integer, Integer> inputNums = new LinkedHashMap<Integer, Integer>();
        final LinkedHashMap<Integer, Long> inputLNums = new LinkedHashMap<Integer, Long>();
        final LinkedHashMap<Integer, String> inputTexts = new LinkedHashMap<Integer, String>();
    }

    // ================================================================
    // Feature B: Focus Mode overlay controls (Expand toggle, Top fade & Mini pill)
    // ================================================================
    private static final class FocusTopFadeView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float fadeHeightPx;
        private int lastW = -1;
        private int lastH = -1;

        FocusTopFadeView(Context ctx, float fadeHeightPx) {
            super(ctx);
            this.fadeHeightPx = fadeHeightPx;
            setClickable(false);
            setFocusable(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            if (w != lastW || h != lastH || paint.getShader() == null) {
                lastW = w;
                lastH = h;
                int topColor = ModxTheme.withAlphaFraction(ModxTheme.PAGE, 0.92f);
                int botColor = ModxTheme.withAlpha(ModxTheme.PAGE, 0);
                float fadeStart = Math.max(0f, Math.min(0.95f, (h - fadeHeightPx) / (float) h));
                paint.setShader(new LinearGradient(
                        0f, 0f, 0f, h,
                        new int[]{topColor, topColor, botColor},
                        new float[]{0f, fadeStart, 1f},
                        Shader.TileMode.CLAMP));
            }
            canvas.drawRect(0f, 0f, w, h, paint);
        }
    }

    private static final class MultiTouchDelegate extends TouchDelegate {
        private final ArrayList<TouchDelegate> delegates = new ArrayList<TouchDelegate>();

        MultiTouchDelegate(View host) {
            super(new Rect(), host);
        }

        void clear() {
            delegates.clear();
        }

        void addDelegate(TouchDelegate td) {
            if (td != null) delegates.add(td);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            boolean handled = false;
            float x = event.getX();
            float y = event.getY();
            for (int i = 0; i < delegates.size(); i++) {
                MotionEvent copy = MotionEvent.obtain(event);
                copy.setLocation(x, y);
                boolean res = delegates.get(i).onTouchEvent(copy);
                copy.recycle();
                if (res) handled = true;
            }
            return handled;
        }
    }

    private void setFocusHideIconColor(int color) {
        if (mFocusPillHideIcon == null) return;
        Drawable d = mFocusPillHideIcon.getDrawable();
        if (d instanceof SvgIcon) {
            ((SvgIcon) d).setColor(color);
        } else {
            mFocusPillHideIcon.setImageDrawable(ModxIcons.power(color, dp(18)));
        }
    }

    private int computeFocusTopInsetPx() {
        if (!isLoggedIn || !focusMode) return 0;
        int pillTopMargin = dp(6);
        int pillBottomGap = dp(6);
        int pillH = dp(32);
        if (mFocusMiniPill != null) {
            ViewGroup.LayoutParams lp = mFocusMiniPill.getLayoutParams();
            if (lp instanceof FrameLayout.LayoutParams) {
                pillTopMargin = ((FrameLayout.LayoutParams) lp).topMargin;
            }
            if (mFocusMiniPill.getHeight() > 0) {
                pillH = mFocusMiniPill.getHeight();
            } else if (mFocusMiniPill.getMeasuredHeight() > 0) {
                pillH = mFocusMiniPill.getMeasuredHeight();
            } else if (lp != null && lp.height > 0) {
                pillH = lp.height;
            }
        }
        return pillTopMargin + pillH + pillBottomGap;
    }

    private void updateFocusTopFadeMetrics() {
        if (mFocusTopFade == null) return;
        boolean show = isLoggedIn && focusMode;
        mFocusTopFade.setVisibility(show ? View.VISIBLE : View.GONE);
        if (!show) return;
        int inset = computeFocusTopInsetPx();
        ViewGroup.LayoutParams lp = mFocusTopFade.getLayoutParams();
        if (lp != null && lp.height != inset) {
            lp.height = inset;
            mFocusTopFade.setLayoutParams(lp);
        }
    }

    private void addButtonTouchDelegate(MultiTouchDelegate group, View btn, boolean extendRight) {
        if (group == null || contentStage == null || btn == null
                || btn.getVisibility() != View.VISIBLE || btn.getWidth() <= 0 || btn.getHeight() <= 0) {
            return;
        }
        try {
            mFocusPillTmpRect.set(0, 0, btn.getWidth(), btn.getHeight());
            contentStage.offsetDescendantRectToMyCoords(btn, mFocusPillTmpRect);
            int minTarget = dp(36);
            int cy = mFocusPillTmpRect.centerY();
            int halfH = Math.max(minTarget / 2, mFocusPillTmpRect.height() / 2);
            int left = mFocusPillTmpRect.left;
            int right = extendRight ? Math.max(mFocusPillTmpRect.right, mFocusPillTmpRect.left + minTarget) : mFocusPillTmpRect.right;
            Rect expanded = new Rect(left, cy - halfH, right, cy + halfH);
            group.addDelegate(new TouchDelegate(expanded, btn));
        } catch (IllegalArgumentException ignored) { }
    }

    private void updateFocusPillTouchDelegates() {
        if (contentStage == null) return;
        if (!isLoggedIn || !focusMode || mFocusMiniPill == null || mFocusMiniPill.getVisibility() != View.VISIBLE) {
            if (mFocusPillTouchDelegate != null) {
                mFocusPillTouchDelegate.clear();
                mFocusPillTouchDelegate = null;
            }
            contentStage.setTouchDelegate(null);
            return;
        }
        if (mFocusPillTouchDelegate == null) {
            mFocusPillTouchDelegate = new MultiTouchDelegate(contentStage);
        } else {
            mFocusPillTouchDelegate.clear();
        }
        addButtonTouchDelegate(mFocusPillTouchDelegate, mFocusPillExitBtn, false);
        addButtonTouchDelegate(mFocusPillTouchDelegate, mFocusPillMinBtn, false);
        addButtonTouchDelegate(mFocusPillTouchDelegate, mFocusPillHideBtn, true);
        contentStage.setTouchDelegate(mFocusPillTouchDelegate);
    }

    private void buildFocusOverlayControls(Context ctx) {
        FocusTopFadeView topFade = new FocusTopFadeView(ctx, dpf(12f));
        topFade.setLayoutParams(new FrameLayout.LayoutParams(MATCH_PARENT, dp(44), Gravity.TOP));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            topFade.setOutlineProvider(null);
            topFade.setElevation(dpf(7.5f));
        }
        topFade.setVisibility(View.GONE);
        mFocusTopFade = topFade;
        contentStage.addView(topFade);

        FrameLayout toggleBtn = new FrameLayout(ctx);
        toggleBtn.setBackground(ModxTheme.floatingIconBg(ctx, COLOR_ACCENT));
        toggleBtn.setClickable(true);
        toggleBtn.setFocusable(true);
        toggleBtn.setContentDescription("Focus mode");
        FrameLayout.LayoutParams tLp = new FrameLayout.LayoutParams(dp(32), dp(32), Gravity.TOP | Gravity.END);
        tLp.setMargins(0, dp(6), dp(6), 0);
        toggleBtn.setLayoutParams(tLp);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            toggleBtn.setElevation(dp(6));
        }

        ImageView toggleIcon = new ImageView(ctx);
        toggleIcon.setImageDrawable(ModxIcons.maximize2(COLOR_ACCENT, dp(16)));
        toggleIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        toggleIcon.setLayoutParams(new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER));
        toggleBtn.addView(toggleIcon);
        addPressAnim(toggleBtn);
        toggleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                setFocusModeEnabled(true, true);
            }
        });
        toggleBtn.setVisibility(View.GONE);
        mFocusToggleBtn = toggleBtn;
        mFocusToggleIcon = toggleIcon;
        contentStage.addView(toggleBtn);

        // Floating Mini Pill in Focus Mode (TOP | END): 32dp compact opaque pill, 18dp icons, 36dp touch targets
        LinearLayout pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setClickable(true);
        pill.setClipChildren(false);
        pill.setClipToPadding(false);
        pill.setBackground(ModxTheme.pillBadgeBg(ctx, ModxTheme.SURFACE, ModxTheme.CONTROL_STROKE));
        pill.setPadding(dp(3), 0, dp(3), 0);
        FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams(WRAP_CONTENT, dp(32), Gravity.TOP | Gravity.END);
        pLp.setMargins(0, dp(6), dp(6), 0);
        pill.setLayoutParams(pLp);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            pill.setElevation(dp(8));
        }

        final int iconPx = dp(18);
        final int pillSlotH = dp(32);

        // 1. Drag Grip
        mFocusPillDragListener = onTouchListener();
        FrameLayout gripWrap = new FrameLayout(ctx);
        gripWrap.setLayoutParams(new LinearLayout.LayoutParams(dp(24), pillSlotH));
        gripWrap.setClickable(true);
        gripWrap.setContentDescription("Move menu — drag to reposition");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            gripWrap.setTooltipText("Move menu");
        }
        gripWrap.setOnTouchListener(mFocusPillDragListener);
        gripWrap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (menuFrame != null) {
                    CoachMarkOverlay.showQuickTooltip(menuFrame, v, "Drag to move", COLOR_ACCENT);
                }
            }
        });
        ImageView gripIcon = new ImageView(ctx);
        gripIcon.setImageDrawable(ModxIcons.gripVertical(ModxTheme.MUTED, iconPx));
        gripIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        gripIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        gripIcon.setLayoutParams(new FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER));
        gripWrap.addView(gripIcon);
        mFocusPillGripWrap = gripWrap;
        mFocusPillGripIcon = gripIcon;

        // 2. Exit Focus (primary action -> COLOR_ACCENT)
        FrameLayout exitBtn = new FrameLayout(ctx);
        exitBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(28), pillSlotH));
        exitBtn.setClickable(true);
        exitBtn.setFocusable(true);
        exitBtn.setContentDescription("Shrink menu — switch to compact view");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            exitBtn.setTooltipText("Shrink menu");
        }
        exitBtn.setBackground(ModxTheme.withInteractiveRipple(
                ctx, ModxTheme.transparentBg(), ModxTheme.withAlpha(COLOR_ACCENT, 0x26), ModxTheme.RADIUS_DP));
        ImageView exitIcon = new ImageView(ctx);
        exitIcon.setImageDrawable(ModxIcons.minimize2(COLOR_ACCENT, iconPx));
        exitIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        exitIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        exitIcon.setLayoutParams(new FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER));
        exitBtn.addView(exitIcon);
        addPressAnim(exitBtn);
        exitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                setFocusModeEnabled(false, true);
            }
        });
        exitBtn.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                ModxTheme.hapticTick(v);
                if (menuFrame != null) {
                    CoachMarkOverlay.showQuickTooltip(menuFrame, v, "Shrink menu", COLOR_ACCENT);
                }
                return true;
            }
        });
        mFocusPillExitBtn = exitBtn;
        mFocusPillExitIcon = exitIcon;

        // 3. Minimize
        FrameLayout minBtn = new FrameLayout(ctx);
        minBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(28), pillSlotH));
        minBtn.setClickable(true);
        minBtn.setFocusable(true);
        minBtn.setContentDescription("Minimize menu — collapse to floating button");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            minBtn.setTooltipText("Minimize menu");
        }
        minBtn.setBackground(ModxTheme.withInteractiveRipple(
                ctx, ModxTheme.transparentBg(), ModxTheme.withAlpha(ModxTheme.FG, 0x1A), ModxTheme.RADIUS_DP));
        ImageView minIcon = new ImageView(ctx);
        minIcon.setImageDrawable(ModxIcons.minimize(ModxTheme.MUTED, iconPx));
        minIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        minIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        minIcon.setLayoutParams(new FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER));
        minBtn.addView(minIcon);
        addPressAnim(minBtn);
        minBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                collapseMenu(ICON_ALPHA);
            }
        });
        minBtn.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                ModxTheme.hapticTick(v);
                if (menuFrame != null) {
                    CoachMarkOverlay.showQuickTooltip(menuFrame, v, "Minimize menu", COLOR_ACCENT);
                }
                return true;
            }
        });
        mFocusPillMinBtn = minBtn;
        mFocusPillMinIcon = minIcon;

        // 4. Hide / Hold to Kill (MUTED idle, DANGER only while pressed)
        FrameLayout hideBtn = new FrameLayout(ctx);
        hideBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(28), pillSlotH));
        hideBtn.setClickable(true);
        hideBtn.setFocusable(true);
        hideBtn.setContentDescription("Power — tap to hide, press and hold to close");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            hideBtn.setTooltipText("Hide / Hold to close");
        }
        hideBtn.setBackground(ModxTheme.withInteractiveRipple(
                ctx, ModxTheme.transparentBg(), ModxTheme.withAlpha(ModxTheme.DANGER, 0x26), ModxTheme.RADIUS_DP));
        ImageView hideIcon = new ImageView(ctx);
        hideIcon.setImageDrawable(ModxIcons.power(ModxTheme.MUTED, iconPx));
        hideIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        hideIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        hideIcon.setLayoutParams(new FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER));

        final View holdProg = new View(ctx);
        FrameLayout.LayoutParams hpLp = new FrameLayout.LayoutParams(MATCH_PARENT, dp(2), Gravity.BOTTOM);
        hpLp.setMargins(dp(3), 0, dp(3), dp(1));
        holdProg.setLayoutParams(hpLp);
        holdProg.setBackgroundColor(COLOR_ACCENT);
        holdProg.setPivotX(0f);
        holdProg.setScaleX(0f);
        holdProg.setAlpha(0f);

        hideBtn.addView(hideIcon);
        hideBtn.addView(holdProg);
        hideBtn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        setFocusHideIconColor(ModxTheme.DANGER);
                        if (menuFrame != null) {
                            CoachMarkOverlay.showQuickTooltip(menuFrame, view, "Hide / Hold to close", ModxTheme.DANGER);
                        }
                        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(100)
                                .setInterpolator(new DecelerateInterpolator()).start();
                        holdProg.animate().cancel();
                        holdProg.setScaleX(0f);
                        holdProg.setAlpha(1f);
                        holdProg.animate().scaleX(1f)
                                .setDuration(ViewConfiguration.getLongPressTimeout())
                                .setInterpolator(new LinearInterpolator()).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        setFocusHideIconColor(ModxTheme.MUTED);
                        view.animate().scaleX(1f).scaleY(1f).setDuration(100)
                                .setInterpolator(new DecelerateInterpolator()).start();
                        holdProg.animate().cancel();
                        holdProg.animate().alpha(0f).setDuration(120).start();
                        break;
                }
                return false;
            }
        });
        hideBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                collapseMenu(0f);
                Toast.makeText(v.getContext(), "Icon hidden", Toast.LENGTH_SHORT).show();
            }
        });
        hideBtn.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                ModxTheme.hapticTap(v);
                Toast.makeText(v.getContext(), "Menu killed", Toast.LENGTH_LONG).show();
                cleanupMenuResources("menu_hide_kill");
                return false;
            }
        });
        mFocusPillHideBtn = hideBtn;
        mFocusPillHideIcon = hideIcon;
        mFocusPillHideProgress = holdProg;

        pill.addView(gripWrap);
        pill.addView(exitBtn);
        pill.addView(minBtn);
        pill.addView(hideBtn);
        pill.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (isLoggedIn && focusMode) {
                    updateFocusTopFadeMetrics();
                    updateFocusLogoLayout(ensureScaleTokens());
                    updateFocusPillTouchDelegates();
                    updateHeaderWaveState();
                    if (computeFocusTopInsetPx() != mLastAppliedFocusTopInset && contentStage != null) {
                        contentStage.post(new Runnable() {
                            @Override
                            public void run() {
                                if (!stopChecking && instance != null && isLoggedIn && focusMode) {
                                    applyContentStagePadding(ensureScaleTokens());
                                }
                            }
                        });
                    }
                }
            }
        });
        pill.setVisibility(View.GONE);
        mFocusMiniPill = pill;
        contentStage.addView(pill);

        // Animated "ModX" logo box (shown strictly in full-screen Focus Mode to the left of the toolbar pill)
        FrameLayout logoBox = new FrameLayout(ctx);
        logoBox.setClickable(false);
        logoBox.setFocusable(false);
        logoBox.setLongClickable(false);
        logoBox.setClipChildren(false);
        logoBox.setClipToPadding(false);
        logoBox.setBackground(ModxTheme.pillBadgeBg(ctx, ModxTheme.SURFACE, ModxTheme.CONTROL_STROKE));
        logoBox.setPadding(dp(10), 0, dp(10), 0);
        FrameLayout.LayoutParams lLp = new FrameLayout.LayoutParams(WRAP_CONTENT, pillSlotH, Gravity.TOP | Gravity.END);
        lLp.setMargins(dp(6), dp(6), dp(6), 0);
        logoBox.setLayoutParams(lLp);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            logoBox.setElevation(dp(8));
        }

        TitanicTextView logoTv = new TitanicTextView(ctx);
        logoTv.setTag("no_scale");
        logoTv.setText("ModX");
        logoTv.setTypeface(getFocusLogoTypeface(ctx));
        logoTv.setTextColor(COLOR_ACCENT);
        logoTv.setGravity(Gravity.CENTER);
        logoTv.setSingleLine(true);
        logoTv.setMaxLines(1);
        logoTv.setIncludeFontPadding(false);
        logoTv.setPadding(dp(2), 0, dp(2), 0);
        logoTv.setClickable(false);
        logoTv.setFocusable(false);
        logoTv.setLongClickable(false);
        logoTv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        logoTv.setLayoutParams(new FrameLayout.LayoutParams(WRAP_CONTENT, MATCH_PARENT, Gravity.CENTER));
        logoBox.addView(logoTv);

        logoBox.setVisibility(View.GONE);
        mFocusLogoBox = logoBox;
        mFocusLogoView = logoTv;
        mFocusLogoTitanic = new Titanic();
        contentStage.addView(logoBox);
    }

    private Typeface getFocusLogoTypeface(Context ctx) {
        if (!mFocusLogoTypefaceLoaded) {
            mFocusLogoTypefaceLoaded = true;
            try {
                if (ctx != null && ctx.getAssets() != null) {
                    mFocusLogoTypeface = Typeface.createFromAsset(ctx.getAssets(), "fonts/satisfy.ttf");
                }
            } catch (Throwable ignored) {
                mFocusLogoTypeface = null;
            }
        }
        return (mFocusLogoTypeface != null) ? mFocusLogoTypeface : fontBold;
    }

    private void updateFocusLogoLayout(ModxTheme.MenuScaleTokens tokens) {
        if (mFocusLogoBox == null || mFocusLogoView == null) return;
        if (!isLoggedIn || !focusMode) {
            if (mFocusLogoBox.getVisibility() != View.GONE) {
                mFocusLogoBox.setVisibility(View.GONE);
            }
            if (mFocusLogoTitanic != null) {
                mFocusLogoTitanic.setPaused(true);
            }
            return;
        }

        boolean mini = (tokens != null && tokens.sizeClass == ModxTheme.SizeClass.MINI);
        int outerMargin = dp(6);
        int gap = dp(6);
        int pillBtnH = dp(32);
        int pillBtnW = mini ? dp(26) : dp(28);
        int pillGripW = mini ? dp(22) : dp(24);
        int pillPadH = dp(mini ? 2 : 3);
        int fallbackPillW = pillGripW + pillBtnW * 3 + pillPadH * 2;
        int pillW = fallbackPillW;
        if (mFocusMiniPill != null) {
            if (mFocusMiniPill.getWidth() > 0) {
                pillW = mFocusMiniPill.getWidth();
            } else if (mFocusMiniPill.getMeasuredWidth() > 0) {
                pillW = mFocusMiniPill.getMeasuredWidth();
            }
        }

        int stageW = (contentStage != null && contentStage.getWidth() > 0) ? contentStage.getWidth() : 0;
        if (stageW <= 0) {
            int menuW = (menuFrame != null && menuFrame.getWidth() > 0) ? menuFrame.getWidth() : dp(MENU_WIDTH);
            stageW = Math.max(0, menuW - effectiveSidebarWidthPx(tokens) - dp(BORDER_DP * 2) - dp(1));
        }

        int availLogoBoxW = stageW - outerMargin - pillW - gap - outerMargin;
        int minLogoBoxW = dp(52);
        if (mini || availLogoBoxW < minLogoBoxW) {
            if (mFocusLogoBox.getVisibility() != View.GONE) {
                mFocusLogoBox.setVisibility(View.GONE);
            }
            if (mFocusLogoTitanic != null) {
                mFocusLogoTitanic.setPaused(true);
            }
            return;
        }

        int padH = dp(10);
        int innerMaxW = Math.max(1, availLogoBoxW - padH * 2 - dp(4));
        int maxTextH = Math.max(dp(12), pillBtnH - dp(8));
        float targetPx = dp(20);
        float minPx = dp(11);
        android.text.TextPaint paint = mFocusLogoView.getPaint();
        paint.setTypeface(getFocusLogoTypeface(getContext));
        float chosenPx = targetPx;
        while (chosenPx > minPx) {
            paint.setTextSize(chosenPx);
            android.graphics.Paint.FontMetrics fm = paint.getFontMetrics();
            float textH = fm.descent - fm.ascent;
            float textW = paint.measureText("ModX");
            if (textH <= maxTextH && textW <= innerMaxW) {
                break;
            }
            chosenPx -= 1f;
        }
        chosenPx = Math.max(minPx, chosenPx);
        mFocusLogoView.setTextSize(TypedValue.COMPLEX_UNIT_PX, chosenPx);

        int desiredEndMargin = outerMargin + pillW + gap;
        ViewGroup.LayoutParams lpRaw = mFocusLogoBox.getLayoutParams();
        if (lpRaw instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lpRaw;
            paint.setTextSize(chosenPx);
            int naturalBoxW = (int) Math.ceil(paint.measureText("ModX")) + padH * 2 + dp(6);
            int targetW = (naturalBoxW > availLogoBoxW) ? availLogoBoxW : WRAP_CONTENT;
            if (flp.width != targetW
                    || flp.height != pillBtnH
                    || flp.gravity != (Gravity.TOP | Gravity.END)
                    || flp.topMargin != outerMargin
                    || flp.rightMargin != desiredEndMargin
                    || flp.leftMargin != outerMargin) {
                flp.width = targetW;
                flp.height = pillBtnH;
                flp.gravity = Gravity.TOP | Gravity.END;
                flp.setMargins(outerMargin, outerMargin, desiredEndMargin, 0);
                mFocusLogoBox.setLayoutParams(flp);
            }
        }
        mFocusLogoBox.setPadding(padH, 0, padH, 0);
        if (mFocusLogoBox.getVisibility() != View.VISIBLE) {
            mFocusLogoBox.setVisibility(View.VISIBLE);
        }
    }

    private void applyFocusControlsMetrics(ModxTheme.MenuScaleTokens tokens) {
        if (tokens == null) return;
        boolean mini = (tokens.sizeClass == ModxTheme.SizeClass.MINI);
        boolean compact = (tokens.sizeClass == ModxTheme.SizeClass.COMPACT);
        int toggleBoxPx = mini ? dp(24) : (compact ? dp(28) : dp(32));
        int toggleIconPx = mini ? dp(13) : (compact ? dp(14) : dp(16));
        int pillBtnW = mini ? dp(26) : dp(28);
        int pillBtnH = dp(32);
        int pillGripW = mini ? dp(22) : dp(24);
        int pillIconPx = dp(18);

        if (mFocusToggleBtn != null) {
            ViewGroup.LayoutParams lp = mFocusToggleBtn.getLayoutParams();
            if (lp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                flp.width = toggleBoxPx;
                flp.height = toggleBoxPx;
                flp.gravity = Gravity.TOP | Gravity.END;
                flp.setMargins(0, dp(6), dp(6), 0);
                mFocusToggleBtn.setLayoutParams(flp);
            }
            mFocusToggleBtn.setVisibility(isLoggedIn && !focusMode ? View.VISIBLE : View.GONE);
        }
        if (mFocusToggleIcon != null) {
            ViewGroup.LayoutParams ilp = mFocusToggleIcon.getLayoutParams();
            if (ilp != null) {
                ilp.width = toggleIconPx;
                ilp.height = toggleIconPx;
                mFocusToggleIcon.setLayoutParams(ilp);
            }
            mFocusToggleIcon.setImageDrawable(ModxIcons.maximize2(COLOR_ACCENT, toggleIconPx));
        }

        if (mFocusMiniPill != null) {
            ViewGroup.LayoutParams lp = mFocusMiniPill.getLayoutParams();
            if (lp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                flp.width = WRAP_CONTENT;
                flp.height = pillBtnH;
                flp.gravity = Gravity.TOP | Gravity.END;
                flp.setMargins(0, dp(6), dp(6), 0);
                mFocusMiniPill.setLayoutParams(flp);
            }
            mFocusMiniPill.setPadding(dp(mini ? 2 : 3), 0, dp(mini ? 2 : 3), 0);
            mFocusMiniPill.setVisibility(isLoggedIn && focusMode ? View.VISIBLE : View.GONE);
        }

        setFocusPillSlotSize(mFocusPillGripWrap, mFocusPillGripIcon, pillGripW, pillBtnH, pillIconPx);
        setFocusPillSlotSize(mFocusPillExitBtn, mFocusPillExitIcon, pillBtnW, pillBtnH, pillIconPx);
        setFocusPillSlotSize(mFocusPillMinBtn, mFocusPillMinIcon, pillBtnW, pillBtnH, pillIconPx);
        setFocusPillSlotSize(mFocusPillHideBtn, mFocusPillHideIcon, pillBtnW, pillBtnH, pillIconPx);
        setFocusHideIconColor(ModxTheme.MUTED);
        updateFocusLogoLayout(tokens);
        updateFocusTopFadeMetrics();
        if (contentStage != null) {
            contentStage.post(new Runnable() {
                @Override
                public void run() {
                    if (stopChecking || instance == null) return;
                    updateFocusLogoLayout(ensureScaleTokens());
                    updateFocusPillTouchDelegates();
                    updateHeaderWaveState();
                }
            });
        }
    }

    private void setFocusPillSlotSize(View container, ImageView iconView, int w, int h, int iconPx) {
        if (container != null) {
            ViewGroup.LayoutParams lp = container.getLayoutParams();
            if (lp != null && (lp.width != w || lp.height != h)) {
                lp.width = w;
                lp.height = h;
                container.setLayoutParams(lp);
            }
        }
        if (iconView != null) {
            ViewGroup.LayoutParams ilp = iconView.getLayoutParams();
            if (ilp != null && (ilp.width != iconPx || ilp.height != iconPx)) {
                ilp.width = iconPx;
                ilp.height = iconPx;
                iconView.setLayoutParams(ilp);
            }
        }
    }

    private void clearFirstCardSafeZone() {
        if (mFirstCardSafeTarget != null) {
            if (mFirstCardSafeAddedR != 0) {
                mFirstCardSafeTarget.setPadding(
                        mFirstCardSafeTarget.getPaddingLeft(),
                        mFirstCardSafeTarget.getPaddingTop(),
                        Math.max(0, mFirstCardSafeTarget.getPaddingRight() - mFirstCardSafeAddedR),
                        mFirstCardSafeTarget.getPaddingBottom());
            }
            mFirstCardSafeTarget = null;
            mFirstCardSafeAddedR = 0;
        }
    }

    private View findTaggedDescendant(View root, String tag) {
        if (root == null) return null;
        if (tag.equals(root.getTag())) return root;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findTaggedDescendant(vg.getChildAt(i), tag);
                if (found != null) return found;
            }
        }
        return null;
    }

    private boolean containsToggleView(View root) {
        if (root instanceof ToggleView) return true;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsToggleView(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private void applyFirstCardSafeZone(ModxTheme.MenuScaleTokens tokens) {
        clearFirstCardSafeZone();
        if (!isLoggedIn || focusMode || contentLayout == null || contentLayout.getChildCount() == 0) {
            return;
        }
        View catRoot = contentLayout.getChildAt(0);
        View firstCard = null;
        if (catRoot instanceof ViewGroup) {
            ViewGroup cg = (ViewGroup) catRoot;
            for (int i = 0; i < cg.getChildCount(); i++) {
                View c = cg.getChildAt(i);
                if (c != null && c.getVisibility() != View.GONE) {
                    firstCard = c;
                    break;
                }
            }
        } else if (catRoot != null && catRoot.getVisibility() != View.GONE) {
            firstCard = catRoot;
        }
        if (firstCard == null) return;

        View target = findTaggedDescendant(firstCard, "first_card_safe_target");
        if (target == null) {
            target = firstCard;
        }

        boolean mini = (tokens != null && tokens.sizeClass == ModxTheme.SizeClass.MINI);
        boolean compact = (tokens != null && tokens.sizeClass == ModxTheme.SizeClass.COMPACT);
        int toggleBoxPx = mini ? dp(24) : (compact ? dp(28) : dp(32));
        int toggleMarginEnd = dp(6);
        int cardOuterRight = dp(6) + dp(6);
        int neededCardRight = Math.max(0, toggleMarginEnd + toggleBoxPx - cardOuterRight + dp(4));

        int existingRight = 0;
        View cur = target;
        while (cur != null) {
            existingRight += cur.getPaddingRight();
            if (cur == firstCard) break;
            ViewParent p = cur.getParent();
            cur = (p instanceof View) ? (View) p : null;
        }
        if (containsToggleView(firstCard)) {
            existingRight += dp(mini ? 5 : 8);
        }

        int extraR = Math.max(0, neededCardRight - existingRight);
        if (extraR > 0) {
            target.setPadding(
                    target.getPaddingLeft(),
                    target.getPaddingTop(),
                    target.getPaddingRight() + extraR,
                    target.getPaddingBottom());
            mFirstCardSafeTarget = target;
            mFirstCardSafeAddedR = extraR;
            for (ModeButtonHolder h : mModeButtons.values()) {
                if (h != null && h.titleRow == target) {
                    ModxTheme.MenuScaleTokens tk = (tokens != null) ? tokens : ensureScaleTokens();
                    updateModeBadgeFit(h, tk);
                    fitModeTitle(h, tk);
                    break;
                }
            }
        }
    }

    private void applyContentStagePadding(ModxTheme.MenuScaleTokens tokens) {
        if (contentLayout == null) return;
        if (!isLoggedIn) {
            mLastAppliedFocusTopInset = 0;
            if (contentLayout.getPaddingLeft() != 0 || contentLayout.getPaddingTop() != 0
                    || contentLayout.getPaddingRight() != 0 || contentLayout.getPaddingBottom() != 0) {
                contentLayout.setPadding(0, 0, 0, 0);
            }
            return;
        }
        int topPad = focusMode ? computeFocusTopInsetPx() : dp(4);
        mLastAppliedFocusTopInset = topPad;
        boolean undoVisible = (mUndoSnackbar != null && mUndoSnackbar.getVisibility() == View.VISIBLE);
        int botPad = undoVisible ? dp(50) : (focusMode ? dp(20) : dp(10));
        if (contentLayout.getPaddingLeft() != dp(2) || contentLayout.getPaddingTop() != topPad
                || contentLayout.getPaddingRight() != dp(6) || contentLayout.getPaddingBottom() != botPad) {
            contentLayout.setPadding(dp(2), topPad, dp(6), botPad);
        }
    }

    private int measureViewFullHeight(View v, int fallbackPx) {
        if (v == null) return fallbackPx;
        if (v.getVisibility() == View.VISIBLE && v.getHeight() > 0) {
            return v.getHeight();
        }
        int w = (menuFrame != null && menuFrame.getWidth() > 0) ? menuFrame.getWidth() : dp(MENU_WIDTH);
        v.measure(
                View.MeasureSpec.makeMeasureSpec(Math.max(1, w - dp(BORDER_DP * 2)), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int mh = v.getMeasuredHeight();
        return mh > 0 ? mh : fallbackPx;
    }

    private void setFocusModeEnabled(final boolean enabled, boolean animate) {
        cancelAllDrags();
        if (!enabled) {
            dismissCoachMarks(false);
        }
        if (!isLoggedIn) {
            dismissCoachMarks(false);
            focusMode = false;
            if (focusAnimator != null) {
                focusAnimator.cancel();
                focusAnimator = null;
            }
            if (sidebarFrame != null) {
                sidebarFrame.setVisibility(View.GONE);
                ViewGroup.LayoutParams slp = sidebarFrame.getLayoutParams();
                if (slp != null && slp.width != 0) {
                    slp.width = 0;
                    sidebarFrame.setLayoutParams(slp);
                }
                lastSidebarW = 0;
            }
            if (sidebarScroll != null) sidebarScroll.setVisibility(View.GONE);
            if (mFocusToggleBtn != null) mFocusToggleBtn.setVisibility(View.GONE);
            if (mFocusMiniPill != null) mFocusMiniPill.setVisibility(View.GONE);
            if (mFocusLogoBox != null) mFocusLogoBox.setVisibility(View.GONE);
            if (mFocusLogoTitanic != null) mFocusLogoTitanic.setPaused(true);
            if (mFocusTopFade != null) mFocusTopFade.setVisibility(View.GONE);
            updateFocusPillTouchDelegates();
            if (mHeaderView != null) {
                ViewGroup.LayoutParams hlp = mHeaderView.getLayoutParams();
                if (hlp != null) { hlp.height = WRAP_CONTENT; mHeaderView.setLayoutParams(hlp); }
                mHeaderView.setAlpha(1f);
                mHeaderView.setVisibility(View.GONE);
            }
            if (mBottomBar != null) {
                ViewGroup.LayoutParams blp = mBottomBar.getLayoutParams();
                if (blp != null) { blp.height = WRAP_CONTENT; mBottomBar.setLayoutParams(blp); }
                mBottomBar.setAlpha(1f);
                mBottomBar.setVisibility(View.VISIBLE);
            }
            updateBottomDividerVisibility();
            applyContentStagePadding(ensureScaleTokens());
            applyFirstCardSafeZone(ensureScaleTokens());
            return;
        }

        if (focusAnimator != null) {
            focusAnimator.cancel();
            focusAnimator = null;
        }

        final int savedScrollY = (contentScrollView != null) ? contentScrollView.getScrollY() : 0;
        focusMode = enabled;
        Preferences.setFocusMode(enabled);

        final ModxTheme.MenuScaleTokens tokens = ensureScaleTokens();
        final int targetSidebarW = effectiveSidebarWidthPx(tokens);
        final int startSidebarW = (sidebarFrame != null && sidebarFrame.getWidth() > 0)
                ? sidebarFrame.getWidth()
                : (sidebarFrame != null && sidebarFrame.getLayoutParams() != null && sidebarFrame.getLayoutParams().width > 0
                    ? sidebarFrame.getLayoutParams().width
                    : targetSidebarW);

        if (mHeaderView != null && mHeaderView.getVisibility() == View.VISIBLE && mHeaderView.getHeight() > 0) {
            cachedHeaderFullHeight = mHeaderView.getHeight();
        }
        if (mBottomBar != null && mBottomBar.getVisibility() == View.VISIBLE && mBottomBar.getHeight() > 0) {
            cachedFooterFullHeight = mBottomBar.getHeight();
        }
        final int fullHeaderH = cachedHeaderFullHeight > 0 ? cachedHeaderFullHeight : measureViewFullHeight(mHeaderView, dp(54));
        final int fullFooterH = cachedFooterFullHeight > 0 ? cachedFooterFullHeight : measureViewFullHeight(mBottomBar, dp(50));

        applyFocusControlsMetrics(tokens);
        applyContentStagePadding(tokens);
        applyFirstCardSafeZone(tokens);
        if (mFocusToggleBtn != null && !enabled && animate) {
            mFocusToggleBtn.setAlpha(0f);
            mFocusToggleBtn.animate().alpha(1f).setDuration(180).start();
        }
        if (mFocusMiniPill != null && enabled && animate) {
            mFocusMiniPill.setAlpha(0f);
            mFocusMiniPill.animate().alpha(1f).setDuration(180).start();
        }
        if (mFocusLogoBox != null && enabled && animate && mFocusLogoBox.getVisibility() == View.VISIBLE) {
            mFocusLogoBox.setAlpha(0f);
            mFocusLogoBox.animate().alpha(1f).setDuration(180).start();
        }

        boolean canAnimate = animate && menuFrame != null && menuFrame.getVisibility() == View.VISIBLE;
        if (!canAnimate) {
            applyFocusFinalState(enabled, targetSidebarW, tokens, savedScrollY);
            return;
        }

        if (enabled) {
            // Entering Focus Mode: hide labels upfront so width shrink stays clean
            updateBottomDividerVisibility();
            applyTabMetrics(tokens);
        } else {
            // Exiting Focus Mode: prepare header & footer at height 0 before expanding
            if (mHeaderView != null) {
                ViewGroup.LayoutParams lp = mHeaderView.getLayoutParams();
                if (lp != null) { lp.height = 0; mHeaderView.setLayoutParams(lp); }
                mHeaderView.setAlpha(0f);
                mHeaderView.setVisibility(View.VISIBLE);
            }
            updateBottomDividerVisibility();
            if (mBottomBar != null) {
                ViewGroup.LayoutParams lp = mBottomBar.getLayoutParams();
                if (lp != null) { lp.height = 0; mBottomBar.setLayoutParams(lp); }
                mBottomBar.setAlpha(0f);
                mBottomBar.setVisibility(View.VISIBLE);
            }
        }

        final int startHeaderH = enabled ? (mHeaderView != null && mHeaderView.getHeight() > 0 ? mHeaderView.getHeight() : fullHeaderH) : 0;
        final int endHeaderH = enabled ? 0 : fullHeaderH;
        final int startFooterH = enabled ? (mBottomBar != null && mBottomBar.getHeight() > 0 ? mBottomBar.getHeight() : fullFooterH) : 0;
        final int endFooterH = enabled ? 0 : fullFooterH;

        ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
        va.setDuration(220L);
        va.setInterpolator(new DecelerateInterpolator(1.5f));
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                if (!isLoggedIn) return;
                float f = (Float) a.getAnimatedValue();
                if (mHeaderView != null) {
                    ViewGroup.LayoutParams lp = mHeaderView.getLayoutParams();
                    if (lp != null) {
                        lp.height = Math.round(startHeaderH + (endHeaderH - startHeaderH) * f);
                        mHeaderView.setLayoutParams(lp);
                    }
                    mHeaderView.setAlpha(enabled ? (1f - f) : f);
                }
                if (mBottomBar != null) {
                    ViewGroup.LayoutParams lp = mBottomBar.getLayoutParams();
                    if (lp != null) {
                        lp.height = Math.round(startFooterH + (endFooterH - startFooterH) * f);
                        mBottomBar.setLayoutParams(lp);
                    }
                    mBottomBar.setAlpha(enabled ? (1f - f) : f);
                }
                if (sidebarFrame != null) {
                    ViewGroup.LayoutParams slp = sidebarFrame.getLayoutParams();
                    if (slp != null) {
                        slp.width = Math.round(startSidebarW + (targetSidebarW - startSidebarW) * f);
                        sidebarFrame.setLayoutParams(slp);
                    }
                }
            }
        });
        va.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled = false;
            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }
            @Override
            public void onAnimationEnd(Animator animation) {
                if (focusAnimator == animation) {
                    focusAnimator = null;
                }
                if (!cancelled && isLoggedIn) {
                    applyFocusFinalState(focusMode, effectiveSidebarWidthPx(ensureScaleTokens()),
                            ensureScaleTokens(), savedScrollY);
                }
            }
        });
        focusAnimator = va;
        va.start();
    }

    private void applyFocusFinalState(boolean enabled, int targetSidebarW,
                                      ModxTheme.MenuScaleTokens tokens, final int savedScrollY) {
        if (!isLoggedIn) return;
        if (mHeaderView != null) {
            ViewGroup.LayoutParams lp = mHeaderView.getLayoutParams();
            if (lp != null) { lp.height = WRAP_CONTENT; mHeaderView.setLayoutParams(lp); }
            mHeaderView.setAlpha(1f);
            mHeaderView.setVisibility(enabled ? View.GONE : View.VISIBLE);
        }
        updateBottomDividerVisibility();
        if (mBottomBar != null) {
            ViewGroup.LayoutParams lp = mBottomBar.getLayoutParams();
            if (lp != null) { lp.height = WRAP_CONTENT; mBottomBar.setLayoutParams(lp); }
            mBottomBar.setAlpha(1f);
            mBottomBar.setVisibility(enabled ? View.GONE : View.VISIBLE);
        }
        if (sidebarFrame != null) {
            lastSidebarW = targetSidebarW;
            ViewGroup.LayoutParams slp = sidebarFrame.getLayoutParams();
            if (slp != null && slp.width != targetSidebarW) {
                slp.width = targetSidebarW;
                sidebarFrame.setLayoutParams(slp);
            }
        }
        compactMode = SHOW_TAB_ICONS && (tokens.sidebarIconOnly || (isLoggedIn && enabled));
        clearFirstCardSafeZone();
        applyFocusControlsMetrics(tokens);
        applyTabMetrics(tokens);
        applyModeCardsMetrics(tokens);
        applyUndoSnackbarMetrics(tokens);
        applyResizeGripAndToastMetrics(tokens);
        applyContentStagePadding(tokens);
        applyFirstCardSafeZone(tokens);
        updateHeaderWaveState();
        ensureSelectedTabVisible(false);
        if (enabled) {
            scheduleToolbarCoachMarks(false);
        }

        if (contentScrollView != null) {
            contentScrollView.post(new Runnable() {
                @Override
                public void run() {
                    if (stopChecking || instance == null) return;
                    if (contentScrollView != null) {
                        contentScrollView.scrollTo(0, savedScrollY);
                    }
                }
            });
        }
    }

    // ================================================================
    // Feature C: Reset All (803) immediate + 8s UNDO snackbar & restore
    // ================================================================
    private void buildUndoSnackbar(Context ctx) {
        UndoSnackbarLayout bar = new UndoSnackbarLayout(ctx);
        bar.setBackground(ModxTheme.roundRect(ctx, ModxTheme.CARD, ModxTheme.LINE_STRONG, 1f, ModxTheme.RADIUS_DP));
        FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(
                MATCH_PARENT, WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        bLp.setMargins(dp(8), 0, dp(8), dp(8));
        bar.setLayoutParams(bLp);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            bar.setElevation(dp(8));
        }

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(40));
        row.setPadding(dp(10), dp(6), dp(8), dp(8));
        row.setLayoutParams(new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

        TextView msgTv = new TextView(ctx);
        msgTv.setTag("no_scale");
        msgTv.setText("All features reset");
        msgTv.setTextColor(ModxTheme.FG);
        msgTv.setTypeface(fontMedium);
        msgTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        msgTv.setSingleLine(true);
        msgTv.setEllipsize(TextUtils.TruncateAt.END);
        msgTv.setIncludeFontPadding(false);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
        mLp.setMargins(0, 0, dp(8), 0);
        msgTv.setLayoutParams(mLp);

        TextView undoBtn = new TextView(ctx);
        undoBtn.setTag("no_scale");
        undoBtn.setText("UNDO");
        undoBtn.setTextColor(COLOR_ACCENT);
        undoBtn.setTypeface(fontBold);
        undoBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        undoBtn.setSingleLine(true);
        undoBtn.setIncludeFontPadding(false);
        undoBtn.setGravity(Gravity.CENTER);
        undoBtn.setMinHeight(dp(30));
        undoBtn.setPadding(dp(10), dp(5), dp(10), dp(5));
        undoBtn.setClickable(true);
        undoBtn.setFocusable(true);
        undoBtn.setBackground(ModxTheme.withInteractiveRipple(
                ctx,
                ModxTheme.pillBadgeBg(ctx, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT)),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x24),
                ModxTheme.RADIUS_DP));
        addPressAnim(undoBtn);
        undoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                MenuResetSnapshot snap = mPendingResetUndo;
                dismissUndoSnackbar(true);
                if (snap != null) {
                    undoResetAllFeatures(snap);
                }
            }
        });

        row.addView(msgTv);
        row.addView(undoBtn);

        View progress = new View(ctx);
        FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams(MATCH_PARENT, dp(2), Gravity.BOTTOM);
        progress.setLayoutParams(pLp);
        progress.setBackgroundColor(COLOR_ACCENT);
        progress.setPivotX(0f);

        bar.addView(row);
        bar.addView(progress);
        bar.setVisibility(View.GONE);

        mUndoSnackbar = bar;
        mUndoMsgView = msgTv;
        mUndoBtnView = undoBtn;
        mUndoProgressView = progress;
        contentStage.addView(bar);
    }

    private void applyUndoSnackbarMetrics(ModxTheme.MenuScaleTokens tokens) {
        if (mUndoSnackbar == null || tokens == null) return;
        boolean mini = (tokens.sizeClass == ModxTheme.SizeClass.MINI);
        ViewGroup.LayoutParams lp = mUndoSnackbar.getLayoutParams();
        if (lp instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
            int marginStart = mini ? dp(4) : dp(8);
            int marginEnd = (isLoggedIn && focusMode)
                    ? (tokens.gripTouchPx + dp(4))
                    : (mini ? dp(4) : dp(8));
            int marginBot = mini ? dp(6) : dp(8);
            flp.setMargins(marginStart, 0, marginEnd, marginBot);
            mUndoSnackbar.setLayoutParams(flp);
        }
        if (mUndoMsgView != null) {
            mUndoMsgView.setText(mini ? "Reset done" : "All features reset");
            mUndoMsgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, mini ? 10f : tokens.snackbarFontSp);
        }
        if (mUndoBtnView != null) {
            mUndoBtnView.setTextSize(TypedValue.COMPLEX_UNIT_SP, mini ? 10f : 11f);
            mUndoBtnView.setPadding(dp(mini ? 7 : 10), dp(4), dp(mini ? 7 : 10), dp(4));
        }
    }

    private void showUndoSnackbar() {
        if (mUndoSnackbar == null) return;
        if (mUndoTimeoutRunnable != null) {
            mainHandler.removeCallbacks(mUndoTimeoutRunnable);
            mUndoTimeoutRunnable = null;
        }
        mUndoSnackbar.animate().cancel();
        if (mUndoProgressView != null) {
            mUndoProgressView.animate().cancel();
            mUndoProgressView.setScaleX(1f);
            mUndoProgressView.setBackgroundColor(COLOR_ACCENT);
        }
        applyUndoSnackbarMetrics(ensureScaleTokens());
        mUndoSnackbar.setTranslationX(0f);
        mUndoSnackbar.setTranslationY(dp(12));
        mUndoSnackbar.setAlpha(0f);
        mUndoSnackbar.setVisibility(View.VISIBLE);
        mUndoSnackbar.animate().alpha(1f).translationY(0f).setDuration(160)
                .setInterpolator(new DecelerateInterpolator()).start();

        if (mUndoProgressView != null) {
            mUndoProgressView.animate().scaleX(0f).setDuration(UNDO_TIMEOUT_MS)
                    .setInterpolator(new LinearInterpolator()).start();
        }
        mUndoTimeoutRunnable = new Runnable() {
            @Override
            public void run() {
                mUndoTimeoutRunnable = null;
                dismissUndoSnackbar(true);
            }
        };
        mainHandler.postDelayed(mUndoTimeoutRunnable, UNDO_TIMEOUT_MS);
        applyContentStagePadding(ensureScaleTokens());
        applyResizeGripAndToastMetrics(ensureScaleTokens());
    }

    private void dismissUndoSnackbar(boolean clearSnapshot) {
        if (clearSnapshot) {
            mPendingResetUndo = null;
        }
        if (mUndoTimeoutRunnable != null) {
            mainHandler.removeCallbacks(mUndoTimeoutRunnable);
            mUndoTimeoutRunnable = null;
        }
        if (mUndoProgressView != null) {
            mUndoProgressView.animate().cancel();
        }
        if (mUndoSnackbar != null) {
            mUndoSnackbar.animate().cancel();
            mUndoSnackbar.setVisibility(View.GONE);
            mUndoSnackbar.setTranslationX(0f);
            mUndoSnackbar.setTranslationY(0f);
            mUndoSnackbar.setAlpha(1f);
        }
        applyContentStagePadding(ensureScaleTokens());
        applyResizeGripAndToastMetrics(ensureScaleTokens());
    }

    private void onUserEditedWhileUndoPending() {
        if (isProgrammaticUpdate()) return;
        if (mPendingResetUndo != null
                || (mUndoSnackbar != null && mUndoSnackbar.getVisibility() == View.VISIBLE)) {
            dismissUndoSnackbar(true);
        }
    }

    private MenuResetSnapshot captureResetSnapshot() {
        MenuResetSnapshot snap = new MenuResetSnapshot();
        for (int fn : MODE_FEATNUMS) {
            ModeButtonHolder mh = mModeButtons.get(fn);
            if (mh != null && mh.state != null && mh.state[0]) {
                snap.activeModeValid = true;
                snap.activeModeFeatNum = fn;
                snap.activeModeName = mh.name != null ? mh.name : "";
                break;
            }
        }
        for (ToggleHolder th : mToggles.values()) {
            if (th == null || th.featNum == -1 || th.featNum == -3 || th.featNum == MODE_RESET) continue;
            boolean val = th.state != null && th.state[0];
            snap.toggles.put(th.featNum, val);
            snap.featNames.put(th.featNum, th.featName);
            if (th.featNum == 710) snap.teleportPadVisible = val;
        }
        for (OtherButtonOnOffHolder oh : mOtherButtonOnOffs.values()) {
            if (oh == null) continue;
            snap.otherButtons.put(oh.featNum, oh.state != null && oh.state[0]);
            snap.featNames.put(oh.featNum, oh.name);
        }
        for (SeekBarHolder sb : mSeekBars.values()) {
            if (sb == null || sb.seekBar == null) continue;
            snap.seekBars.put(sb.featNum, sb.seekBar.getProgress());
            snap.featNames.put(sb.featNum, sb.featName);
        }
        for (SpinnerHolder sp : mSpinners.values()) {
            if (sp == null) continue;
            snap.spinners.put(sp.featNum, sp.currentIdx);
            snap.featNames.put(sp.featNum, sp.featName);
        }
        for (CheckBoxHolder cb : mCheckBoxes.values()) {
            if (cb == null || cb.checkBox == null) continue;
            snap.checkBoxes.put(cb.featNum, cb.checkBox.isChecked());
            snap.featNames.put(cb.featNum, cb.featName);
        }
        for (RadioGroupHolder rg : mRadioGroups.values()) {
            if (rg == null) continue;
            snap.radioGroups.put(rg.featNum, rg.currentIndex);
            snap.featNames.put(rg.featNum, rg.featName);
        }
        for (ColorPickerHolder cp : mColorPickers.values()) {
            if (cp == null) continue;
            snap.colorPickers.put(cp.featNum, cp.currentColor);
            snap.featNames.put(cp.featNum, cp.featName);
        }
        for (InputHolder ih : mInputNums.values()) {
            if (ih == null) continue;
            int val = 0;
            try { val = Integer.parseInt(ih.currentValueText); } catch (Exception ignored) { }
            snap.inputNums.put(ih.featNum, val);
            snap.featNames.put(ih.featNum, ih.featName);
        }
        for (InputHolder ih : mInputLNums.values()) {
            if (ih == null) continue;
            long val = 0L;
            try { val = Long.parseLong(ih.currentValueText); } catch (Exception ignored) { }
            snap.inputLNums.put(ih.featNum, val);
            snap.featNames.put(ih.featNum, ih.featName);
        }
        for (InputHolder ih : mInputTexts.values()) {
            if (ih == null) continue;
            snap.inputTexts.put(ih.featNum, ih.currentValueText != null ? ih.currentValueText : "");
            snap.featNames.put(ih.featNum, ih.featName);
        }
        return snap;
    }

    private void undoResetAllFeatures(final MenuResetSnapshot snap) {
        if (snap == null) return;
        runOnMainThread(new Runnable() {
            @Override
            public void run() {
                if (isProgrammaticUpdate()) return;
                beginProgrammaticUpdate();
                Preferences.beginBatch();
                try {
                    // 1. Restore Mode buttons (at most 1 ON -> single native Changes(mode, true))
                    for (int fn : MODE_FEATNUMS) {
                        ModeButtonHolder mh = mModeButtons.get(fn);
                        boolean active = snap.activeModeValid && (fn == snap.activeModeFeatNum);
                        if (mh != null) {
                            mh.state[0] = active;
                            applyModeCardStyle(mh, active);
                            Preferences.forceSyncBool(mh.name, fn, active, active);
                        } else if (active) {
                            Preferences.forceSyncBool(snap.activeModeName, fn, true, true);
                        } else {
                            Preferences.forceSyncBool("", fn, false, false);
                        }
                    }

                    // 2. Restore non-mode features & mode preset overrides
                    for (java.util.Map.Entry<Integer, Boolean> e : snap.toggles.entrySet()) {
                        int fn = e.getKey();
                        boolean val = e.getValue();
                        ToggleHolder th = mToggles.get(fn);
                        boolean defVal = (th != null) ? th.defaultVal : false;
                        Boolean preset = snap.activeModeValid
                                ? FeatureStateStore.getModePresetBoolOnValue(snap.activeModeFeatNum, fn)
                                : null;
                        boolean callNative = (preset != null)
                                ? (val != preset.booleanValue())
                                : (val != defVal);
                        setToggleState(fn, val, true, callNative);
                    }
                    for (java.util.Map.Entry<Integer, Boolean> e : snap.otherButtons.entrySet()) {
                        int fn = e.getKey();
                        boolean val = e.getValue();
                        OtherButtonOnOffHolder oh = mOtherButtonOnOffs.get(fn);
                        boolean defVal = (oh != null) ? oh.defaultVal : false;
                        setOtherButtonOnOffState(fn, val, true, val != defVal);
                    }
                    for (java.util.Map.Entry<Integer, Integer> e : snap.seekBars.entrySet()) {
                        int fn = e.getKey();
                        int val = e.getValue();
                        SeekBarHolder sb = mSeekBars.get(fn);
                        int defVal = (sb != null) ? sb.defaultVal : 0;
                        Integer preset = snap.activeModeValid
                                ? FeatureStateStore.getModePresetIntOnValue(snap.activeModeFeatNum, fn)
                                : null;
                        boolean callNative = (preset != null)
                                ? (val != preset.intValue())
                                : (val != defVal);
                        setSeekBarValue(fn, val, true, callNative);
                    }
                    for (java.util.Map.Entry<Integer, Integer> e : snap.spinners.entrySet()) {
                        int fn = e.getKey();
                        int val = e.getValue();
                        Integer preset = snap.activeModeValid
                                ? FeatureStateStore.getModePresetIntOnValue(snap.activeModeFeatNum, fn)
                                : null;
                        boolean callNative = (preset != null)
                                ? (val != preset.intValue())
                                : (val != 0);
                        setSpinnerValue(fn, val, true, callNative);
                    }
                    for (java.util.Map.Entry<Integer, Boolean> e : snap.checkBoxes.entrySet()) {
                        int fn = e.getKey();
                        boolean val = e.getValue();
                        CheckBoxHolder cb = mCheckBoxes.get(fn);
                        boolean defVal = (cb != null) ? cb.defaultVal : false;
                        setCheckBoxState(fn, val, true, val != defVal);
                    }
                    for (java.util.Map.Entry<Integer, Integer> e : snap.radioGroups.entrySet()) {
                        int fn = e.getKey();
                        int val = e.getValue();
                        setRadioGroupValue(fn, val, true, val != 0);
                    }
                    for (java.util.Map.Entry<Integer, Integer> e : snap.inputNums.entrySet()) {
                        int fn = e.getKey();
                        int val = e.getValue();
                        InputHolder ih = mInputNums.get(fn);
                        if (ih != null && ih.button != null) {
                            ih.currentValueText = String.valueOf(val);
                            ih.button.setText(Html.fromHtml(ih.featName + ": <font color='" + NumberTxtColor + "'>" + val + "</font>"));
                        }
                        String name = snap.featNames.containsKey(fn) ? snap.featNames.get(fn) : "";
                        Preferences.forceSyncInt(name, fn, val, val != 0);
                    }
                    for (java.util.Map.Entry<Integer, Long> e : snap.inputLNums.entrySet()) {
                        int fn = e.getKey();
                        long val = e.getValue();
                        InputHolder ih = mInputLNums.get(fn);
                        if (ih != null && ih.button != null) {
                            ih.currentValueText = String.valueOf(val);
                            ih.button.setText(Html.fromHtml(ih.featName + ": <font color='" + NumberTxtColor + "'>" + val + "</font>"));
                        }
                        String name = snap.featNames.containsKey(fn) ? snap.featNames.get(fn) : "";
                        Preferences.forceSyncLong(name, fn, val, val != 0L);
                    }
                    for (java.util.Map.Entry<Integer, String> e : snap.inputTexts.entrySet()) {
                        int fn = e.getKey();
                        String val = e.getValue() != null ? e.getValue() : "";
                        InputHolder ih = mInputTexts.get(fn);
                        if (ih != null && ih.button != null) {
                            ih.currentValueText = val;
                            ih.button.setText(Html.fromHtml(ih.featName + ": <font color='" + NumberTxtColor + "'>"
                                    + TextUtils.htmlEncode(val) + "</font>"));
                        }
                        String name = snap.featNames.containsKey(fn) ? snap.featNames.get(fn) : "";
                        Preferences.forceSyncString(name, fn, val, !val.isEmpty());
                    }

                    // 3. Restore ColorPickers
                    for (java.util.Map.Entry<Integer, Integer> e : snap.colorPickers.entrySet()) {
                        int fn = e.getKey();
                        int val = e.getValue();
                        ColorPickerHolder cp = mColorPickers.get(fn);
                        int defColor = (cp != null) ? cp.defaultColor : ModxTheme.ACCENT;
                        setColorPickerValue(fn, val, true, val != defColor);
                    }

                    setTeleportPadVisible(snap.teleportPadVisible);
                } finally {
                    Preferences.endBatch(true);
                    endProgrammaticUpdate();
                }
                showMenuToast("Reset undone");
            }
        });
    }

    // ================================================================
    // Generalized Drag-and-Drop Reorder Controller (Tabs + Feature Items)
    // ================================================================
    private interface DragReorderDelegate {
        boolean isEnabled();
        LinearLayout getListLayout();
        int getDragGroup(View itemView);
        int getTopInsetPx();
        boolean isInteractiveSubTarget(View itemRoot, float frameX, float frameY);
        void onShouldCancelOtherGestures();
        void onDragLifted(View itemView);
        void onDragRestored(View itemView);
        void onDragCommitted(LinearLayout listLayout, int dragGroup, int origIndex, int dropIndex);
        void onDragCancelled(LinearLayout listLayout);
    }

    private final class DragReorderController {
        private final FrameLayout overlayHost;
        private final ScrollView scrollView;
        private final float liftedScale;
        private final float liftedAlpha;
        private final int liftedElevationDp;
        private final DragReorderDelegate delegate;
        private final int touchSlop;
        private final Rect tmpRect = new Rect();

        private boolean active = false;
        private int activeGroup = 0;
        private View candidateView = null;
        private View draggedView = null;
        private View placeholder = null;
        private LinearLayout activeList = null;
        private ViewGroup.LayoutParams origLayoutParams = null;
        private float origElevation = 0f;
        private int origIndex = -1;
        private int curIndex = -1;
        private float downRawX = 0f;
        private float downRawY = 0f;
        private float startProxyY = 0f;
        private int autoScrollDir = 0;
        private Runnable longPressRunnable = null;
        private Runnable autoScrollRunnable = null;

        DragReorderController(FrameLayout overlayHost, ScrollView scrollView,
                              float liftedScale, float liftedAlpha, int liftedElevationDp,
                              DragReorderDelegate delegate) {
            this.overlayHost = overlayHost;
            this.scrollView = scrollView;
            this.liftedScale = liftedScale;
            this.liftedAlpha = liftedAlpha;
            this.liftedElevationDp = liftedElevationDp;
            this.delegate = delegate;
            this.touchSlop = ViewConfiguration.get(overlayHost.getContext()).getScaledTouchSlop();
        }

        boolean isDragActive() {
            return active;
        }

        boolean hasPendingLongPress() {
            return longPressRunnable != null && candidateView != null;
        }

        View findItemAtHostPoint(float frameX, float frameY) {
            LinearLayout list = delegate.getListLayout();
            if (overlayHost == null || list == null) return null;
            int fx = Math.round(frameX);
            int fy = Math.round(frameY);
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                if (child == null || child == placeholder || child.getVisibility() != View.VISIBLE) {
                    continue;
                }
                try {
                    tmpRect.set(0, 0, child.getWidth(), child.getHeight());
                    overlayHost.offsetDescendantRectToMyCoords(child, tmpRect);
                    if (tmpRect.contains(fx, fy)) {
                        return child;
                    }
                } catch (IllegalArgumentException ignored) { }
            }
            return null;
        }

        private int countItemsInGroup(LinearLayout list, int group) {
            if (list == null || group <= 0) return 0;
            int count = 0;
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                if (child != null && child.getVisibility() != View.GONE && delegate.getDragGroup(child) == group) {
                    count++;
                }
            }
            return count;
        }

        private void cancelPendingLongPress() {
            if (longPressRunnable != null) {
                mainHandler.removeCallbacks(longPressRunnable);
                longPressRunnable = null;
            }
            candidateView = null;
        }

        private void setAutoScrollDir(int dir) {
            if (autoScrollDir == dir) return;
            autoScrollDir = dir;
            if (dir == 0) {
                if (autoScrollRunnable != null && overlayHost != null) {
                    overlayHost.removeCallbacks(autoScrollRunnable);
                }
                autoScrollRunnable = null;
            } else if (autoScrollRunnable == null && overlayHost != null) {
                autoScrollRunnable = new Runnable() {
                    @Override
                    public void run() {
                        if (!active || autoScrollDir == 0 || scrollView == null || overlayHost == null) {
                            autoScrollRunnable = null;
                            return;
                        }
                        int step = autoScrollDir * dp(6);
                        int prevY = scrollView.getScrollY();
                        scrollView.scrollBy(0, step);
                        if (scrollView.getScrollY() != prevY && draggedView != null) {
                            updateDropPosition(draggedView.getTranslationY() + draggedView.getHeight() * 0.5f);
                        }
                        overlayHost.postOnAnimation(this);
                    }
                };
                overlayHost.postOnAnimation(autoScrollRunnable);
            }
        }

        boolean dispatchTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN: {
                    cancelPendingLongPress();
                    if (!active && delegate.isEnabled()) {
                        final View cand = findItemAtHostPoint(ev.getX(), ev.getY());
                        if (cand != null) {
                            final LinearLayout list = delegate.getListLayout();
                            final int group = delegate.getDragGroup(cand);
                            if (group > 0 && countItemsInGroup(list, group) >= 2
                                    && !delegate.isInteractiveSubTarget(cand, ev.getX(), ev.getY())) {
                                delegate.onShouldCancelOtherGestures();
                                downRawX = ev.getRawX();
                                downRawY = ev.getRawY();
                                candidateView = cand;
                                longPressRunnable = new Runnable() {
                                    @Override
                                    public void run() {
                                        longPressRunnable = null;
                                        if (candidateView == cand && !active && delegate.isEnabled()) {
                                            startDrag(cand, list, group);
                                        }
                                    }
                                };
                                mainHandler.postDelayed(longPressRunnable, 350L);
                            }
                        }
                    }
                    return false;
                }

                case MotionEvent.ACTION_MOVE: {
                    if (active) {
                        float dy = ev.getRawY() - downRawY;
                        int topInset = Math.max(0, delegate.getTopInsetPx());
                        if (draggedView != null) {
                            float maxTy = Math.max((float) topInset, (float) (overlayHost.getHeight() - draggedView.getHeight()));
                            float minTy = Math.min(startProxyY, (float) topInset);
                            float nextTy = Math.max(minTy, Math.min(maxTy, startProxyY + dy));
                            draggedView.setTranslationY(nextTy);
                            updateDropPosition(nextTy + draggedView.getHeight() * 0.5f);
                        } else {
                            updateDropPosition(ev.getY());
                        }
                        int hostH = overlayHost.getHeight();
                        int availH = Math.max(1, hostH - topInset);
                        int edgePx = Math.min(dp(26), Math.max(dp(14), availH / 5));
                        int nextDir = 0;
                        if (ev.getY() < topInset + edgePx) {
                            nextDir = -1;
                        } else if (ev.getY() > hostH - edgePx) {
                            nextDir = 1;
                        }
                        setAutoScrollDir(nextDir);
                        return true;
                    }
                    if (candidateView != null && longPressRunnable != null) {
                        float dx = ev.getRawX() - downRawX;
                        float dy = ev.getRawY() - downRawY;
                        if (Math.hypot(dx, dy) > touchSlop) {
                            cancelPendingLongPress();
                        }
                    }
                    return false;
                }

                case MotionEvent.ACTION_UP: {
                    cancelPendingLongPress();
                    if (active) {
                        finishDrag();
                        return true;
                    }
                    return false;
                }

                case MotionEvent.ACTION_CANCEL: {
                    cancelPendingLongPress();
                    if (active) {
                        cancel();
                        return true;
                    }
                    return false;
                }
            }
            return false;
        }

        private void startDrag(View cand, LinearLayout list, int group) {
            if (cand == null || list == null || overlayHost == null || scrollView == null) return;
            if (delegate.getDragGroup(cand) != group || countItemsInGroup(list, group) < 2) return;
            int idx = list.indexOfChild(cand);
            if (idx < 0) return;

            tmpRect.set(0, 0, cand.getWidth(), cand.getHeight());
            try {
                overlayHost.offsetDescendantRectToMyCoords(cand, tmpRect);
            } catch (IllegalArgumentException e) {
                return;
            }
            if (tmpRect.width() <= 0 || tmpRect.height() <= 0) return;

            active = true;
            activeGroup = group;
            activeList = list;
            draggedView = cand;
            origIndex = idx;
            curIndex = idx;
            startProxyY = tmpRect.top;
            origLayoutParams = cand.getLayoutParams();
            origElevation = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) ? cand.getElevation() : 0f;

            ModxTheme.hapticTap(overlayHost);

            long now = android.os.SystemClock.uptimeMillis();
            MotionEvent cancelEv = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0);
            scrollView.dispatchTouchEvent(cancelEv);
            cancelEv.recycle();
            scrollView.requestDisallowInterceptTouchEvent(true);

            cand.animate().cancel();
            cand.setPressed(false);
            cand.cancelLongPress();
            cand.setScaleX(1f);
            cand.setScaleY(1f);

            View ph = new View(getContext);
            LinearLayout.LayoutParams phLp;
            if (origLayoutParams instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams srcLp = (LinearLayout.LayoutParams) origLayoutParams;
                phLp = new LinearLayout.LayoutParams(
                        srcLp.width == MATCH_PARENT ? MATCH_PARENT : tmpRect.width(),
                        tmpRect.height());
                phLp.gravity = srcLp.gravity;
                phLp.setMargins(srcLp.leftMargin, srcLp.topMargin, srcLp.rightMargin, srcLp.bottomMargin);
            } else {
                phLp = new LinearLayout.LayoutParams(MATCH_PARENT, tmpRect.height());
            }
            ph.setLayoutParams(phLp);
            ph.setBackground(ModxTheme.roundRect(
                    getContext, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT),
                    1f, ModxTheme.RADIUS_DP));
            placeholder = ph;

            list.removeViewAt(idx);
            list.addView(ph, idx);

            FrameLayout.LayoutParams pxLp = new FrameLayout.LayoutParams(tmpRect.width(), tmpRect.height());
            pxLp.setMargins(tmpRect.left, 0, 0, 0);
            cand.setLayoutParams(pxLp);
            cand.setTranslationY(tmpRect.top);
            cand.setScaleX(1f);
            cand.setScaleY(1f);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                cand.setElevation(dp(liftedElevationDp));
            }
            overlayHost.addView(cand);
            delegate.onDragLifted(cand);
            cand.animate().scaleX(liftedScale).scaleY(liftedScale).alpha(liftedAlpha).setDuration(110)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }

        private int effectiveDragGroup(View child) {
            if (child == placeholder) return activeGroup;
            return delegate.getDragGroup(child);
        }

        private void updateDropPosition(float frameCenterY) {
            if (!active || placeholder == null || activeList == null || overlayHost == null) {
                return;
            }
            tmpRect.set(0, 0, 1, 1);
            try {
                overlayHost.offsetDescendantRectToMyCoords(activeList, tmpRect);
            } catch (IllegalArgumentException e) {
                return;
            }
            float contentY = frameCenterY - tmpRect.top;
            int targetIdx = curIndex;
            int n = activeList.getChildCount();

            for (int i = 0; i < n; i++) {
                View child = activeList.getChildAt(i);
                if (child == null || child == placeholder || child.getVisibility() == View.GONE) continue;
                if (effectiveDragGroup(child) != activeGroup) continue;
                float mid = (child.getTop() + child.getBottom()) * 0.5f;
                if (i < curIndex && contentY < mid) {
                    targetIdx = i;
                    break;
                } else if (i > curIndex && contentY > mid) {
                    targetIdx = i;
                }
            }

            if (targetIdx == curIndex) return;
            if (moveGroupSlot(activeList, activeGroup, curIndex, targetIdx, true)) {
                curIndex = targetIdx;
                ModxTheme.hapticTick(overlayHost);
            }
        }

        private boolean moveGroupSlot(final LinearLayout list, int group, int fromIdx, int toIdx, boolean animate) {
            if (list == null || fromIdx == toIdx) return false;
            final ArrayList<Integer> slots = new ArrayList<Integer>();
            final ArrayList<View> groupViews = new ArrayList<View>();
            int fromPos = -1;
            int toPos = -1;
            int childCount = list.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View child = list.getChildAt(i);
                if (effectiveDragGroup(child) == group) {
                    if (i == fromIdx) fromPos = groupViews.size();
                    if (i == toIdx) toPos = groupViews.size();
                    slots.add(i);
                    groupViews.add(child);
                }
            }
            if (fromPos < 0 || toPos < 0 || fromPos == toPos) return false;

            final HashMap<View, Integer> oldTops = new HashMap<View, Integer>();
            if (animate) {
                for (int i = 0; i < childCount; i++) {
                    View child = list.getChildAt(i);
                    if (child != placeholder) {
                        oldTops.put(child, child.getTop());
                    }
                }
            }

            View movedView = groupViews.remove(fromPos);
            groupViews.add(toPos, movedView);

            for (int i = slots.size() - 1; i >= 0; i--) {
                list.removeViewAt(slots.get(i));
            }
            for (int i = 0; i < slots.size(); i++) {
                list.addView(groupViews.get(i), slots.get(i));
            }

            if (animate) {
                list.getViewTreeObserver().addOnPreDrawListener(
                        new android.view.ViewTreeObserver.OnPreDrawListener() {
                            @Override
                            public boolean onPreDraw() {
                                list.getViewTreeObserver().removeOnPreDrawListener(this);
                                for (int i = 0; i < list.getChildCount(); i++) {
                                    View child = list.getChildAt(i);
                                    if (child == placeholder) continue;
                                    Integer oldTop = oldTops.get(child);
                                    if (oldTop != null) {
                                        int dy = oldTop - child.getTop();
                                        if (dy != 0) {
                                            child.animate().cancel();
                                            child.setTranslationY(dy);
                                            child.animate().translationY(0f).setDuration(150)
                                                    .setInterpolator(new DecelerateInterpolator()).start();
                                        }
                                    }
                                }
                                return true;
                            }
                        });
            }
            return true;
        }

        private void restoreDraggedViewToList(LinearLayout list, int targetIdx) {
            if (draggedView == null) return;
            draggedView.animate().cancel();
            if (overlayHost != null && draggedView.getParent() == overlayHost) {
                overlayHost.removeView(draggedView);
            } else if (draggedView.getParent() instanceof ViewGroup) {
                ((ViewGroup) draggedView.getParent()).removeView(draggedView);
            }

            if (list != null) {
                int insertAt = targetIdx;
                if (placeholder != null && placeholder.getParent() == list) {
                    int phIdx = list.indexOfChild(placeholder);
                    list.removeView(placeholder);
                    if (phIdx >= 0) insertAt = phIdx;
                }
                insertAt = Math.max(0, Math.min(insertAt, list.getChildCount()));
                if (origLayoutParams != null) {
                    draggedView.setLayoutParams(origLayoutParams);
                }
                draggedView.setScaleX(1f);
                draggedView.setScaleY(1f);
                draggedView.setTranslationY(0f);
                draggedView.setAlpha(1f);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    draggedView.setElevation(origElevation);
                }
                list.addView(draggedView, insertAt);
                delegate.onDragRestored(draggedView);
            } else if (placeholder != null && placeholder.getParent() instanceof ViewGroup) {
                ((ViewGroup) placeholder.getParent()).removeView(placeholder);
            }
        }

        private void finishDrag() {
            setAutoScrollDir(0);
            cancelPendingLongPress();
            if (!active) return;

            LinearLayout list = activeList;
            int group = activeGroup;
            int startIdx = origIndex;
            int dropIdx = curIndex;
            boolean moved = (dropIdx != startIdx);

            restoreDraggedViewToList(list, dropIdx);
            if (scrollView != null) {
                scrollView.requestDisallowInterceptTouchEvent(false);
            }
            resetState();

            if (moved) {
                delegate.onDragCommitted(list, group, startIdx, dropIdx);
            }
        }

        void cancel() {
            setAutoScrollDir(0);
            cancelPendingLongPress();
            if (!active) return;

            LinearLayout list = activeList;
            if (list != null && placeholder != null && placeholder.getParent() == list && curIndex != origIndex) {
                moveGroupSlot(list, activeGroup, curIndex, origIndex, false);
            }
            restoreDraggedViewToList(list, origIndex);
            if (scrollView != null) {
                scrollView.requestDisallowInterceptTouchEvent(false);
            }
            resetState();
            delegate.onDragCancelled(list);
        }

        private void resetState() {
            active = false;
            activeGroup = 0;
            draggedView = null;
            placeholder = null;
            activeList = null;
            origLayoutParams = null;
            origElevation = 0f;
            origIndex = -1;
            curIndex = -1;
        }
    }

    private LinearLayout getCurrentActiveCategoryLayout() {
        if (contentLayout == null || contentLayout.getChildCount() == 0) return null;
        View first = contentLayout.getChildAt(0);
        return (first instanceof LinearLayout) ? (LinearLayout) first : null;
    }

    private void syncTabHoldersFromLayout() {
        if (sidebarLayout == null) return;
        ArrayList<TabHolder> synced = new ArrayList<TabHolder>();
        for (int i = 0; i < sidebarLayout.getChildCount(); i++) {
            Object tag = sidebarLayout.getChildAt(i).getTag();
            if (tag instanceof TabHolder) {
                synced.add((TabHolder) tag);
            }
        }
        tabHolders.clear();
        tabHolders.addAll(synced);
    }

    private boolean isDescendantInteractiveForDrag(View itemRoot, View cur, int fx, int fy, Rect r) {
        if (cur == null || cur.getVisibility() != View.VISIBLE) return false;
        if (cur != itemRoot) {
            boolean isIgnored = (cur instanceof SeekBar)
                    || (cur instanceof EditText)
                    || (cur instanceof RadioButton)
                    || (cur instanceof ToggleView)
                    || mDragIgnoredViews.containsKey(cur);
            if (isIgnored) {
                try {
                    r.set(0, 0, cur.getWidth(), cur.getHeight());
                    contentStage.offsetDescendantRectToMyCoords(cur, r);
                    if (cur instanceof SeekBar) {
                        r.inset(-dp(2), -dp(6));
                    }
                    if (r.contains(fx, fy)) {
                        return true;
                    }
                } catch (IllegalArgumentException ignored) { }
            }
        }
        if (cur instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) cur;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (isDescendantInteractiveForDrag(itemRoot, vg.getChildAt(i), fx, fy, r)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void initDragReorderControllers() {
        if (sidebarFrame != null && sidebarScroll != null) {
            tabReorderController = new DragReorderController(
                    sidebarFrame, sidebarScroll, 1.04f, 0.94f, 8,
                    new DragReorderDelegate() {
                        @Override
                        public boolean isEnabled() {
                            return isLoggedIn && !sidebarWinDragActive;
                        }

                        @Override
                        public LinearLayout getListLayout() {
                            return sidebarLayout;
                        }

                        @Override
                        public int getDragGroup(View itemView) {
                            if (itemView != null && itemView.getTag() instanceof TabHolder) {
                                TabHolder h = (TabHolder) itemView.getTag();
                                return "Settings".equals(h.name) ? 0 : 1;
                            }
                            return 0;
                        }

                        @Override
                        public int getTopInsetPx() {
                            return 0;
                        }

                        @Override
                        public boolean isInteractiveSubTarget(View itemRoot, float frameX, float frameY) {
                            return false;
                        }

                        @Override
                        public void onShouldCancelOtherGestures() {
                            cancelPendingSidebarWindowDrag();
                        }

                        @Override
                        public void onDragLifted(View itemView) {
                            float liftRadius = compactMode ? ModxTheme.RAIL_CORNER_DP : ModxTheme.RADIUS_DP;
                            itemView.setBackground(ModxTheme.roundRect(
                                    getContext, ModxTheme.CARD_HOVER, COLOR_ACCENT,
                                    ModxTheme.RAIL_DRAG_LIFT_STROKE_DP, liftRadius));
                        }

                        @Override
                        public void onDragRestored(View itemView) {
                            if (itemView.getTag() instanceof TabHolder) {
                                TabHolder h = (TabHolder) itemView.getTag();
                                styleTab(h, isTabSelected(h), false);
                            }
                        }

                        @Override
                        public void onDragCommitted(LinearLayout listLayout, int dragGroup, int origIndex, int dropIndex) {
                            syncTabHoldersFromLayout();
                            refreshTabVerticalSpacing(ensureScaleTokens());
                            categoryNames.clear();
                            for (int i = 0; i < tabHolders.size(); i++) {
                                categoryNames.add(tabHolders.get(i).name);
                            }
                            Preferences.setTabOrder(categoryNames);
                            showMenuToast(Preferences.isSaveEnabled() ? "Tab order saved" : "Tab order updated");
                        }

                        @Override
                        public void onDragCancelled(LinearLayout listLayout) {
                            syncTabHoldersFromLayout();
                            refreshTabVerticalSpacing(ensureScaleTokens());
                        }
                    });
        }

        if (contentStage != null && contentScrollView != null) {
            final Rect hitTmp = new Rect();
            itemReorderController = new DragReorderController(
                    contentStage, contentScrollView, 1.03f, 0.90f, 7,
                    new DragReorderDelegate() {
                        @Override
                        public boolean isEnabled() {
                            return isLoggedIn && !mItemDragMetaMap.isEmpty();
                        }

                        @Override
                        public LinearLayout getListLayout() {
                            return getCurrentActiveCategoryLayout();
                        }

                        @Override
                        public int getDragGroup(View itemView) {
                            ItemDragMeta meta = mItemDragMetaMap.get(itemView);
                            if (meta == null || "Settings".equals(meta.tabName)) {
                                return ITEM_DRAG_GROUP_FIXED;
                            }
                            return meta.dragGroup;
                        }

                        @Override
                        public int getTopInsetPx() {
                            return computeFocusTopInsetPx();
                        }

                        @Override
                        public boolean isInteractiveSubTarget(View itemRoot, float frameX, float frameY) {
                            if (contentStage == null || itemRoot == null) return false;
                            return isDescendantInteractiveForDrag(
                                    itemRoot, itemRoot, Math.round(frameX), Math.round(frameY), hitTmp);
                        }

                        @Override
                        public void onShouldCancelOtherGestures() {
                        }

                        @Override
                        public void onDragLifted(View itemView) {
                        }

                        @Override
                        public void onDragRestored(View itemView) {
                        }

                        @Override
                        public void onDragCommitted(LinearLayout listLayout, int dragGroup, int origIndex, int dropIndex) {
                            String tabName = null;
                            if (listLayout != null) {
                                for (int i = 0; i < listLayout.getChildCount(); i++) {
                                    ItemDragMeta meta = mItemDragMetaMap.get(listLayout.getChildAt(i));
                                    if (meta != null && meta.tabName != null) {
                                        tabName = meta.tabName;
                                        break;
                                    }
                                }
                            }
                            if (tabName == null) tabName = getCurrentSelectedTabName();
                            if (tabName != null && listLayout != null) {
                                ArrayList<Integer> newOrder = collectTabItemOrder(listLayout);
                                Preferences.setTabItemOrder(tabName, newOrder);
                            }
                            clearFirstCardSafeZone();
                            applyFirstCardSafeZone(ensureScaleTokens());
                            showMenuToast(Preferences.isSaveEnabled() ? "Item order saved" : "Item order updated");
                        }

                        @Override
                        public void onDragCancelled(LinearLayout listLayout) {
                            clearFirstCardSafeZone();
                            applyFirstCardSafeZone(ensureScaleTokens());
                        }
                    });
        }
    }

    private void cancelPendingSidebarWindowDrag() {
        if (sidebarWinDragLongPressRunnable != null) {
            mainHandler.removeCallbacks(sidebarWinDragLongPressRunnable);
            sidebarWinDragLongPressRunnable = null;
        }
    }

    private void resetLoginTouchState() {
        if (loginDragResetter != null) {
            loginDragResetter.run();
        }
    }

    private void cancelAllDrags() {
        cancelPendingSidebarWindowDrag();
        resetLoginTouchState();
        if (sidebarWinDragActive) {
            sidebarWinDragActive = false;
            if (menuFrame != null) menuFrame.setAlpha(1f);
            if (sidebarScroll != null) {
                sidebarScroll.requestDisallowInterceptTouchEvent(false);
            }
        }
        if (mCollapsed != null) {
            mCollapsed.animate().cancel();
            mCollapsed.setScaleX(1f);
            mCollapsed.setScaleY(1f);
            mCollapsed.setAlpha(iconHiddenByUser ? 0f : ICON_ALPHA);
        }
        if (menuFrame != null && menuFrame.getVisibility() == View.VISIBLE) {
            menuFrame.setAlpha(1f);
            menuFrame.setScaleX(1f);
            menuFrame.setScaleY(1f);
        }
        if (tabReorderController != null) {
            tabReorderController.cancel();
        }
        if (itemReorderController != null) {
            itemReorderController.cancel();
        }
    }

    private boolean isPointInSidebarWindowDragZone(float frameY) {
        if (sidebarFrame == null) return false;
        int minTop = Integer.MAX_VALUE;
        int maxBottom = Integer.MIN_VALUE;
        Rect r = new Rect();
        for (int i = 0; i < tabHolders.size(); i++) {
            TabHolder t = tabHolders.get(i);
            if (t.root == null || t.root.getParent() == null || t.root.getVisibility() != View.VISIBLE) {
                continue;
            }
            try {
                r.set(0, 0, t.root.getWidth(), t.root.getHeight());
                sidebarFrame.offsetDescendantRectToMyCoords(t.root, r);
                if (r.top < minTop) minTop = r.top;
                if (r.bottom > maxBottom) maxBottom = r.bottom;
            } catch (IllegalArgumentException ignored) { }
        }
        if (minTop == Integer.MAX_VALUE) {
            return true;
        }
        return frameY < minTop || frameY > maxBottom;
    }

    private void applySavedTabOrder(ArrayList<String> order) {
        if (order == null || order.isEmpty()) return;
        List<String> saved = Preferences.getTabOrder();
        ArrayList<String> reordered = new ArrayList<String>();
        if (saved != null && !saved.isEmpty()) {
            for (int i = 0; i < saved.size(); i++) {
                String name = saved.get(i);
                if (!"Settings".equals(name) && order.contains(name) && !reordered.contains(name)) {
                    reordered.add(name);
                }
            }
        }
        for (int i = 0; i < order.size(); i++) {
            String name = order.get(i);
            if (!"Settings".equals(name) && !reordered.contains(name)) {
                reordered.add(name);
            }
        }
        if (order.contains("Settings")) {
            reordered.add("Settings");
        }
        order.clear();
        order.addAll(reordered);
    }

    private void reorderTabsPreservingSelection(ArrayList<String> targetOrder) {
        if (targetOrder == null || targetOrder.isEmpty()) return;
        cancelAllDrags();
        String currentTab = getCurrentSelectedTabName();
        int curContentY = (contentScrollView != null) ? contentScrollView.getScrollY() : 0;

        ArrayList<String> rebuilt = new ArrayList<String>();
        for (int i = 0; i < targetOrder.size(); i++) {
            String name = targetOrder.get(i);
            if (!"Settings".equals(name) && categoryNames.contains(name) && !rebuilt.contains(name)) {
                rebuilt.add(name);
            }
        }
        for (int i = 0; i < categoryNames.size(); i++) {
            String name = categoryNames.get(i);
            if (!"Settings".equals(name) && !rebuilt.contains(name)) {
                rebuilt.add(name);
            }
        }
        if (categoryNames.contains("Settings")) {
            rebuilt.add("Settings");
        }
        categoryNames.clear();
        categoryNames.addAll(rebuilt);

        setupSidebarTabs(currentTab, curContentY, 0);
        applyTabMetrics(ensureScaleTokens());
    }

    private ArrayList<Integer> collectTabItemOrder(LinearLayout catLayout) {
        ArrayList<Integer> order = new ArrayList<Integer>();
        if (catLayout == null) return order;
        for (int i = 0; i < catLayout.getChildCount(); i++) {
            ItemDragMeta meta = mItemDragMetaMap.get(catLayout.getChildAt(i));
            if (meta != null && meta.dragGroup > ITEM_DRAG_GROUP_FIXED) {
                order.add(meta.featNum);
            }
        }
        return order;
    }

    private void applySavedOrderForGroup(LinearLayout catLayout, int group, List<Integer> savedFeatNums) {
        if (catLayout == null || group <= ITEM_DRAG_GROUP_FIXED || savedFeatNums == null || savedFeatNums.isEmpty()) {
            return;
        }
        ArrayList<Integer> slots = new ArrayList<Integer>();
        ArrayList<View> currentViews = new ArrayList<View>();
        HashMap<Integer, View> byFeatNum = new HashMap<Integer, View>();

        for (int i = 0; i < catLayout.getChildCount(); i++) {
            View child = catLayout.getChildAt(i);
            ItemDragMeta meta = mItemDragMetaMap.get(child);
            if (meta != null && meta.dragGroup == group) {
                slots.add(i);
                currentViews.add(child);
                if (!byFeatNum.containsKey(meta.featNum)) {
                    byFeatNum.put(meta.featNum, child);
                }
            }
        }
        if (slots.size() < 2) return;

        ArrayList<View> ordered = new ArrayList<View>();
        for (int i = 0; i < savedFeatNums.size(); i++) {
            View v = byFeatNum.get(savedFeatNums.get(i));
            if (v != null && !ordered.contains(v)) {
                ordered.add(v);
            }
        }
        for (int i = 0; i < currentViews.size(); i++) {
            View v = currentViews.get(i);
            if (!ordered.contains(v)) {
                ordered.add(v);
            }
        }
        for (int i = slots.size() - 1; i >= 0; i--) {
            catLayout.removeViewAt(slots.get(i));
        }
        for (int i = 0; i < slots.size(); i++) {
            catLayout.addView(ordered.get(i), slots.get(i));
        }
    }

    private void applySavedTabItemOrder(String tabName, LinearLayout catLayout) {
        if (tabName == null || "Settings".equals(tabName) || catLayout == null) return;
        List<Integer> saved = Preferences.getTabItemOrder(tabName);
        if (saved == null || saved.isEmpty()) return;
        applySavedOrderForGroup(catLayout, ITEM_DRAG_GROUP_MODE, saved);
        applySavedOrderForGroup(catLayout, ITEM_DRAG_GROUP_FEATURE, saved);
    }

    private void resetAllCategoryItemOrdersToDefault() {
        cancelAllDrags();
        for (Map.Entry<String, ArrayList<View>> entry : defaultCategoryItemViews.entrySet()) {
            String tabName = entry.getKey();
            if ("Settings".equals(tabName)) continue;
            LinearLayout catLayout = categoryViewsMap.get(tabName);
            ArrayList<View> defViews = entry.getValue();
            if (catLayout == null || defViews == null || defViews.isEmpty()) continue;
            catLayout.removeAllViews();
            for (int i = 0; i < defViews.size(); i++) {
                View v = defViews.get(i);
                if (v.getParent() instanceof ViewGroup) {
                    ((ViewGroup) v.getParent()).removeView(v);
                }
                catLayout.addView(v);
            }
        }
    }

    private LinearLayout makeResetTabOrderButton() {
        LinearLayout row = new LinearLayout(getContext);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setLayoutParams(rowLp(6, 4, 6, 4));
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1F), ModxTheme.RADIUS_DP));

        LinearLayout textCol = new LinearLayout(getContext);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, dp(8), 0);

        TextView labelTv = new TextView(getContext);
        labelTv.setText("Reset layout");
        labelTv.setTextColor(ModxTheme.FG);
        labelTv.setTypeface(fontBold);
        labelTv.setTextSize(14f);
        labelTv.setIncludeFontPadding(false);
        labelTv.setSingleLine(true);
        labelTv.setMaxLines(1);
        labelTv.setEllipsize(TextUtils.TruncateAt.END);

        TextView subTv = new TextView(getContext);
        subTv.setText("Default tab & item order");
        subTv.setTextColor(ModxTheme.MUTED);
        subTv.setTypeface(fontRegular);
        subTv.setTextSize(12f);
        subTv.setIncludeFontPadding(false);
        subTv.setSingleLine(true);
        subTv.setMaxLines(1);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        subTv.setPadding(0, dp(2), 0, 0);

        textCol.addView(labelTv);
        textCol.addView(subTv);

        ImageView icon = new ImageView(getContext);
        icon.setImageDrawable(ModxIcons.rotateCcw(COLOR_ACCENT, dp(18)));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));
        mResetTabOrderIcon = icon;

        row.addView(textCol);
        row.addView(icon);

        addPressAnim(row);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                Preferences.resetLayout();
                reorderTabsPreservingSelection(defaultCategoryOrder);
                resetAllCategoryItemOrdersToDefault();
                clearFirstCardSafeZone();
                applyFirstCardSafeZone(ensureScaleTokens());
                showMenuToast("Layout reset");
            }
        });
        return row;
    }

    private LinearLayout makeShowTutorialButton() {
        LinearLayout row = new LinearLayout(getContext);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setLayoutParams(rowLp(6, 4, 6, 4));
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription("Show tutorial again");
        row.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1F), ModxTheme.RADIUS_DP));

        LinearLayout textCol = new LinearLayout(getContext);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, dp(8), 0);

        TextView labelTv = new TextView(getContext);
        labelTv.setText("Show tutorial again");
        labelTv.setTextColor(ModxTheme.FG);
        labelTv.setTypeface(fontBold);
        labelTv.setTextSize(14f);
        labelTv.setIncludeFontPadding(false);
        labelTv.setSingleLine(true);
        labelTv.setMaxLines(1);
        labelTv.setEllipsize(TextUtils.TruncateAt.END);

        TextView subTv = new TextView(getContext);
        subTv.setText("Guide for the toolbar icons");
        subTv.setTextColor(ModxTheme.MUTED);
        subTv.setTypeface(fontRegular);
        subTv.setTextSize(12f);
        subTv.setIncludeFontPadding(false);
        subTv.setSingleLine(true);
        subTv.setMaxLines(1);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        subTv.setPadding(0, dp(2), 0, 0);

        textCol.addView(labelTv);
        textCol.addView(subTv);

        ImageView icon = new ImageView(getContext);
        icon.setImageDrawable(ModxIcons.info(COLOR_ACCENT, dp(18)));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));
        mShowTutorialIcon = icon;

        row.addView(textCol);
        row.addView(icon);

        addPressAnim(row);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                Preferences.setOnboardingToolbarDone(getContext, false);
                if (!focusMode) {
                    setFocusModeEnabled(true, true);
                }
                scheduleToolbarCoachMarks(true);
            }
        });
        return row;
    }

    private void scheduleToolbarCoachMarks(final boolean force) {
        if (mCoachAutoStartRunnable != null) {
            mainHandler.removeCallbacks(mCoachAutoStartRunnable);
            mCoachAutoStartRunnable = null;
        }
        if (!force && Preferences.isOnboardingToolbarDone(getContext)) {
            return;
        }
        mCoachAutoStartRunnable = new Runnable() {
            @Override
            public void run() {
                mCoachAutoStartRunnable = null;
                showToolbarCoachMarksNow(force);
            }
        };
        mainHandler.postDelayed(mCoachAutoStartRunnable, 380L);
    }

    private void showToolbarCoachMarksNow(boolean force) {
        if (stopChecking || instance == null || hostInBackground || !isLoggedIn || !focusMode) return;
        if (!force && Preferences.isOnboardingToolbarDone(getContext)) return;
        if (menuFrame == null || menuFrame.getVisibility() != View.VISIBLE) return;
        if (mFocusMiniPill == null || mFocusMiniPill.getVisibility() != View.VISIBLE) return;
        if (mFocusPillGripWrap == null || mFocusPillExitBtn == null
                || mFocusPillMinBtn == null || mFocusPillHideBtn == null) return;

        dismissCoachMarks(false);
        ArrayList<CoachMarkOverlay.Step> tourSteps = new ArrayList<CoachMarkOverlay.Step>();
        tourSteps.add(new CoachMarkOverlay.Step(
                mFocusPillGripWrap,
                "Move",
                "Drag this handle to move the menu anywhere on the screen."));
        tourSteps.add(new CoachMarkOverlay.Step(
                mFocusPillExitBtn,
                "Shrink",
                "Tap to switch to a small, compact menu."));
        tourSteps.add(new CoachMarkOverlay.Step(
                mFocusPillMinBtn,
                "Minimize",
                "Tap to hide the menu into a small floating button. Tap the button to open it again."));
        tourSteps.add(new CoachMarkOverlay.Step(
                mFocusPillHideBtn,
                "Power",
                "Press and hold to hide or close ModX Lab completely."));

        float innerRadius = Math.max(0f, dpf(MENU_CORNER) - dp(BORDER_DP));
        final CoachMarkOverlay overlay = new CoachMarkOverlay(
                getContext, tourSteps, COLOR_ACCENT, innerRadius,
                new CoachMarkOverlay.Callback() {
                    @Override
                    public void onCompleted(boolean skipped) {
                        Preferences.setOnboardingToolbarDone(getContext, true);
                        mCoachOverlay = null;
                    }
                });
        mCoachOverlay = overlay;
        overlay.showIn(menuFrame);
    }

    private void dismissCoachMarks(boolean animate) {
        if (mCoachAutoStartRunnable != null) {
            mainHandler.removeCallbacks(mCoachAutoStartRunnable);
            mCoachAutoStartRunnable = null;
        }
        CoachMarkOverlay.dismissQuickTooltip();
        if (mCoachOverlay != null) {
            CoachMarkOverlay ov = mCoachOverlay;
            mCoachOverlay = null;
            ov.dismiss(animate);
        }
    }

    // ================================================================
    // Build features / categories
    // ================================================================
    private String getCurrentSelectedTabName() {
        for (int i = 0; i < tabHolders.size(); i++) {
            TabHolder t = tabHolders.get(i);
            if (isTabSelected(t)) {
                return t.name;
            }
        }
        return null;
    }

    private void buildFeaturesAndCategories(String[] features) {
        cancelAllDrags();
        String prevTabName = getCurrentSelectedTabName();
        if (TextUtils.isEmpty(prevTabName)) {
            prevTabName = Preferences.getSavedSelectedTab(getContext);
        }
        final int prevContentScrollY = (contentScrollView != null) ? contentScrollView.getScrollY() : 0;
        final int prevSidebarScrollY = (sidebarScroll != null) ? sidebarScroll.getScrollY() : 0;

        mFirstCardSafeTarget = null;
        mFirstCardSafeAddedR = 0;
        textBase.clear();
        categoryViewsMap.clear();
        categoryNames.clear();
        defaultCategoryOrder.clear();
        defaultCategoryItemViews.clear();
        mItemDragMetaMap.clear();
        mDragIgnoredViews.clear();
        tabHolders.clear();
        spinnerAdapters.clear();
        mModeButtons.clear();
        mOtherButtonOnOffs.clear();
        mToggles.clear();
        mSeekBars.clear();
        mSpinners.clear();
        mCheckBoxes.clear();
        mRadioGroups.clear();
        mColorPickers.clear();
        mInputNums.clear();
        mInputLNums.clear();
        mInputTexts.clear();
        mCategoryViews.clear();
        mCategoryLines.clear();
        mCollapseHolders.clear();
        mLinkButtons.clear();
        mMenuColorRow = null;
        mMenuColorDot = null;
        mMenuColorHex = null;
        mResetSizeIcon = null;
        mResetTabOrderIcon = null;
        mShowTutorialIcon = null;
        mMenuTeleportPad = null;
        mFeatureNamesByNum.clear();
        mSpinnerOptionsByNum.clear();
        mInfoCardAccentViews.clear();
        mModeDetailsBodyWrap = null;
        mPendingWallHackNote = null;
        mPendingPlayerTip = null;
        sidebarLayout.removeAllViews();
        contentLayout.removeAllViews();

        // Pre-scan features[] so PresetItem labels and inline detail notes are available in any order
        int preSubFeat = 0;
        for (int i = 0; i < features.length; i++) {
            String f = features[i];
            if (f.contains("_True")) f = f.replaceFirst("_True", "");
            if (f.contains("CollapseAdd_")) f = f.replaceFirst("CollapseAdd_", "");
            String[] p = f.split("_");
            int fn;
            if (TextUtils.isDigitsOnly(p[0]) || p[0].matches("-[0-9]*")) {
                fn = Integer.parseInt(p[0]);
                f = f.replaceFirst(p[0] + "_", "");
                preSubFeat++;
            } else {
                fn = i - preSubFeat;
            }
            String[] sp = f.split("_");
            String tp = sp[0];
            String fnName = sp.length > 1 ? sp[1] : "";
            if ("Category".equals(tp) || "Collapse".equals(tp) || "RichTextView".equals(tp)
                    || "SmallTextView".equals(tp) || "RichWebView".equals(tp)
                    || "ButtonLink".equals(tp) || "TeleportPadWidget".equals(tp)) {
                if ("SmallTextView".equals(tp)) {
                    if (fn == 996) {
                        mPendingWallHackNote = cleanDetailNoteText(fnName);
                    } else if (fn == 993) {
                        mPendingPlayerTip = cleanDetailNoteText(fnName);
                    }
                }
                continue;
            }
            String displayName = fnName;
            if ("InputValue".equals(tp) || "InputLValue".equals(tp)) {
                displayName = (sp.length == 3) ? sp[2] : fnName;
            } else if ("ButtonOnOff".equals(tp)) {
                displayName = fnName.replace("OnOff_", "");
            }
            if (!TextUtils.isEmpty(displayName)) {
                mFeatureNamesByNum.put(fn, displayName);
            }
            if ("Spinner".equals(tp) && sp.length > 2) {
                mSpinnerOptionsByNum.put(fn, sp[2].split(","));
            }
        }

        String currentCategory = "Main";
        LinearLayout defaultLayout = newCategoryLayout();
        categoryViewsMap.put(currentCategory, defaultLayout);
        categoryNames.add(currentCategory);

        int subFeat = 0;
        for (int i = 0; i < features.length; i++) {
            String feature = features[i];
            boolean switchedOn = false;
            if (feature.contains("_True")) switchedOn = true;
            feature = feature.replaceFirst("_True", "");

            boolean isCollapseAdd = feature.contains("CollapseAdd_");
            if (isCollapseAdd) feature = feature.replaceFirst("CollapseAdd_", "");

            String[] str = feature.split("_");
            int featNum;
            if (TextUtils.isDigitsOnly(str[0]) || str[0].matches("-[0-9]*")) {
                featNum = Integer.parseInt(str[0]);
                feature = feature.replaceFirst(str[0] + "_", "");
                subFeat++;
            } else {
                featNum = i - subFeat;
            }
            String[] strSplit = feature.split("_");
            String type = strSplit[0];
            String featName = strSplit.length > 1 ? strSplit[1] : "";

            if (type.equals("Category")) {
                currentCategory = strSplit[1];
                if (!categoryNames.contains(currentCategory)) {
                    categoryNames.add(currentCategory);
                    categoryViewsMap.put(currentCategory, newCategoryLayout());
                }
            } else {
                if ("SmallTextView".equals(type) && (featNum == 996 || featNum == 993)) {
                    continue;
                }
                LinearLayout targetLayout = (isCollapseAdd) ? mCollapse : categoryViewsMap.get(currentCategory);
                if (targetLayout == null) targetLayout = categoryViewsMap.get("Main");
                int prevChildCount = (!isCollapseAdd && targetLayout != null) ? targetLayout.getChildCount() : -1;

                switch (type) {
                    case "Toggle": Switch(targetLayout, featNum, featName, switchedOn); break;
                    case "SeekBar": SeekBar(targetLayout, featNum, featName,
                            Integer.parseInt(strSplit[2]),
                            Integer.parseInt(strSplit[3]),
                            strSplit.length > 4 ? Integer.parseInt(strSplit[4]) : Integer.parseInt(strSplit[2])); break;
                    case "Button": Button(targetLayout, featNum, featName); break;
                    case "ButtonOnOff": ButtonOnOff(targetLayout, featNum, featName, switchedOn); break;
                    case "Spinner": Spinner(targetLayout, featNum, featName, strSplit[2]); break;
                    case "InputText": InputText(targetLayout, featNum, featName); break;
                    case "InputValue": InputNum(targetLayout, featNum, strSplit.length == 3 ? strSplit[2] : strSplit[1], strSplit.length == 3 ? Integer.parseInt(strSplit[1]) : 0); break;
                    case "InputLValue": InputLNum(targetLayout, featNum, strSplit.length == 3 ? strSplit[2] : strSplit[1], strSplit.length == 3 ? Long.parseLong(strSplit[1]) : 0); break;
                    case "CheckBox": CheckBox(targetLayout, featNum, featName, switchedOn); break;
                    case "RadioButton": RadioButton(targetLayout, featNum, featName, strSplit[2]); break;
                    case "Collapse": Collapse(targetLayout, featName, switchedOn); break;
                    case "ButtonLink": ButtonLink(targetLayout, featName, strSplit[2]); break;
                    case "RichTextView": TextView(targetLayout, featName); break;
                    case "SmallTextView": TextView(targetLayout, featNum, featName, true); break;
                    case "RichWebView": WebTextView(targetLayout, featName); break;
                    case "ColorPicker": ColorPicker(targetLayout, featNum, featName, strSplit.length > 2 ? strSplit[2] : ModxTheme.hex6(ModxTheme.ACCENT)); break;
                    case "TeleportPadWidget": TeleportPad(targetLayout); break;
                }

                if (!isCollapseAdd && targetLayout != null && targetLayout.getChildCount() > prevChildCount) {
                    View addedView = targetLayout.getChildAt(targetLayout.getChildCount() - 1);
                    int dragGroup = ITEM_DRAG_GROUP_FIXED;
                    if (!"Settings".equals(currentCategory)) {
                        if (featNum == MODE_SIMPLE || featNum == MODE_MAX || featNum == MODE_ULTRA) {
                            dragGroup = ITEM_DRAG_GROUP_MODE;
                        } else if (featNum != MODE_RESET && featNum >= 0
                                && ("Toggle".equals(type) || "SeekBar".equals(type) || "Button".equals(type)
                                || "ButtonOnOff".equals(type) || "Spinner".equals(type) || "InputText".equals(type)
                                || "InputValue".equals(type) || "InputLValue".equals(type)
                                || "CheckBox".equals(type) || "RadioButton".equals(type)
                                || "ColorPicker".equals(type))) {
                            dragGroup = ITEM_DRAG_GROUP_FEATURE;
                        }
                    }
                    mItemDragMetaMap.put(addedView, new ItemDragMeta(featNum, dragGroup, currentCategory));
                }
            }
        }

        if (!TextUtils.isEmpty(mPendingWallHackNote)) {
            LinearLayout safetyLay = categoryViewsMap.get("Safety");
            if (safetyLay != null) {
                addCollapsibleDetailsCard(safetyLay, "Details", "Wall Hack note", mPendingWallHackNote, false);
            }
            mPendingWallHackNote = null;
        }
        if (!TextUtils.isEmpty(mPendingPlayerTip)) {
            LinearLayout playerLay = categoryViewsMap.get("Player");
            if (playerLay != null) {
                addCollapsibleDetailsCard(playerLay, "Details", "Camera tip for Low Gravity", mPendingPlayerTip, true);
            }
            mPendingPlayerTip = null;
        }

        if (!categoryNames.contains("Power")) {
            categoryNames.add("Power");
            categoryViewsMap.put("Power", newCategoryLayout());
        }

        // Ensure Settings category always exists
        if (!categoryNames.contains("Settings")) {
            categoryNames.add("Settings");
            categoryViewsMap.put("Settings", newCategoryLayout());
        }

        LinearLayout settingsLay = categoryViewsMap.get("Settings");
        if (settingsLay != null) {
            settingsLay.removeAllViews();

            Switch(settingsLay, -1, "Save features preference", Preferences.isSaveEnabled());

            Category(settingsLay, "Menu Color Theme");

            settingsLay.addView(makeMenuColorButton(
                    COLOR_ACCENT, "Menu color", -29));
            settingsLay.addView(makeMenuColorButton(
                    FeatureStateStore.DEFAULT_MENU_COLOR, "Reset color", -28));

            Category(settingsLay, "Window");
            settingsLay.addView(makeResetSizeButton());
            settingsLay.addView(makeResetTabOrderButton());
            settingsLay.addView(makeShowTutorialButton());

            if (BuildConfig.SEC_DIAG) {
                Category(settingsLay, "Diagnostics");
                settingsLay.addView(makeDiagSettingsStrip());
            }

            Category(settingsLay, "Community");

            ButtonTelegram(settingsLay, "Join our Telegram",
                    "https://t.me/kayesahmmedpro");

            Button(settingsLay, -6, "Close Settings");
        }
        for (Map.Entry<String, LinearLayout> entry : categoryViewsMap.entrySet()) {
            String tabName = entry.getKey();
            LinearLayout catLay = entry.getValue();
            if (catLay == null || "Settings".equals(tabName)) continue;
            ArrayList<View> defViews = new ArrayList<View>();
            for (int c = 0; c < catLay.getChildCount(); c++) {
                defViews.add(catLay.getChildAt(c));
            }
            defaultCategoryItemViews.put(tabName, defViews);
            applySavedTabItemOrder(tabName, catLay);
        }
        defaultCategoryOrder.addAll(categoryNames);
        applySavedTabOrder(categoryNames);
        setupSidebarTabs(prevTabName, prevContentScrollY, prevSidebarScrollY);
        ModxTheme.MenuScaleTokens tokens = ensureScaleTokens();
        clearFirstCardSafeZone();
        applyHeaderMetrics(tokens);
        applyFooterMetrics(tokens);
        applyResizeGripAndToastMetrics(tokens);
        applyFocusControlsMetrics(tokens);
        applyUndoSnackbarMetrics(tokens);
        applyContentStagePadding(tokens);
        rescaleAll();
        applyTabMetrics(tokens);
        applyModeCardsMetrics(tokens);
        applyColorPickerMetrics(tokens);
        applyFirstCardSafeZone(tokens);
        updateHeaderWaveState();
        if (isLoggedIn) {
            Preferences.pushRestoredSnapshotToNativeOnce();
        }
    }

    private LinearLayout makeDiagSettingsStrip() {
        LinearLayout row = new LinearLayout(getContext);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(rowLp(6, 4, 6, 4));
        if (!BuildConfig.SEC_DIAG) return row;

        TextView diagChip = new TextView(getContext);
        diagChip.setText("DIAG LOGS");
        diagChip.setTextColor(COLOR_ACCENT);
        diagChip.setTextSize(10.5f);
        diagChip.setTypeface(fontBold);
        diagChip.setGravity(Gravity.CENTER);
        diagChip.setSingleLine(true);
        diagChip.setMaxLines(1);
        diagChip.setEllipsize(TextUtils.TruncateAt.END);
        diagChip.setMinHeight(dp(40));
        diagChip.setPadding(dp(8), dp(6), dp(8), dp(6));
        diagChip.setBackground(ModxTheme.pillBadgeBg(
                getContext, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT)));
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
        dLp.setMargins(0, 0, dp(8), 0);
        diagChip.setLayoutParams(dLp);
        diagChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                DiagLogViewer.show(getContext, overlayRequired);
            }
        });

        TextView testChip = new TextView(getContext);
        testChip.setText("SELF TEST");
        testChip.setTextColor(ModxTheme.INFO);
        testChip.setTextSize(10.5f);
        testChip.setTypeface(fontBold);
        testChip.setGravity(Gravity.CENTER);
        testChip.setSingleLine(true);
        testChip.setMaxLines(1);
        testChip.setEllipsize(TextUtils.TruncateAt.END);
        testChip.setMinHeight(dp(40));
        testChip.setPadding(dp(8), dp(6), dp(8), dp(6));
        testChip.setBackground(ModxTheme.pillBadgeBg(
                getContext, ModxTheme.badgeBg(ModxTheme.INFO), ModxTheme.badgeBorder(ModxTheme.INFO)));
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
        testChip.setLayoutParams(tLp);
        testChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                DiagSelfTestRunner.runAndShow(getContext, overlayRequired);
            }
        });

        row.addView(diagChip);
        row.addView(testChip);
        return row;
    }

    private LinearLayout newCategoryLayout() {
        LinearLayout l = new LinearLayout(getContext);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    // ================================================================
    // Sidebar tabs
    // ================================================================
    private void setupSidebarTabs() {
        setupSidebarTabs(null, 0, 0);
    }

    private void setupSidebarTabs(final String restoreTabName, final int restoreContentY, final int restoreSidebarY) {
        tabHolders.clear();
        sidebarLayout.removeAllViews();

        ModxTheme.MenuScaleTokens tokens = ensureScaleTokens();
        boolean iconOnlyGlobal = SHOW_TAB_ICONS && (tokens.sidebarIconOnly || (isLoggedIn && focusMode));
        int labelGapPx = ModxTheme.dp(getContext, ModxTheme.TAB_LABEL_GAP_DP);
        TabHolder restoredHolder = null;
        for (final String catName : categoryNames) {
            final TabHolder h = new TabHolder();
            h.name = catName;

            FrameLayout tab = new FrameLayout(getContext);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    iconOnlyGlobal ? tokens.railTargetPx : MATCH_PARENT,
                    iconOnlyGlobal ? tokens.railTargetPx : WRAP_CONTENT);
            lp.gravity = iconOnlyGlobal ? Gravity.CENTER_HORIZONTAL : Gravity.NO_GRAVITY;
            tab.setLayoutParams(lp);
            tab.setClipChildren(false);
            tab.setClipToPadding(false);
            tab.setContentDescription(catName);
            tab.setClickable(true);
            tab.setFocusable(true);
            tab.setTag(h);
            h.root = tab;

            LinearLayout contentRow = new LinearLayout(getContext);
            contentRow.setOrientation(LinearLayout.HORIZONTAL);
            contentRow.setGravity(iconOnlyGlobal ? Gravity.CENTER : Gravity.CENTER_VERTICAL);
            contentRow.setLayoutParams(new FrameLayout.LayoutParams(
                    MATCH_PARENT,
                    iconOnlyGlobal ? MATCH_PARENT : WRAP_CONTENT,
                    Gravity.CENTER));
            h.contentRow = contentRow;
            tab.addView(contentRow);

            View indicator = new View(getContext);
            int indW = iconOnlyGlobal ? tokens.railIndicatorWpx : tokens.tabIndicatorWpx;
            int indH = iconOnlyGlobal ? tokens.railIndicatorHpx : tokens.tabIndicatorHpx;
            FrameLayout.LayoutParams indLp = new FrameLayout.LayoutParams(
                    indW, indH, Gravity.LEFT | Gravity.CENTER_VERTICAL);
            indLp.setMargins(0, 0, 0, 0);
            indicator.setLayoutParams(indLp);
            indicator.setBackground(ModxTheme.railIndicatorBg(getContext, COLOR_ACCENT));
            indicator.setPivotY(indH * 0.5f);
            indicator.setAlpha(0f);
            indicator.setScaleY(ModxTheme.TAB_INDICATOR_MIN_SCALE_Y);
            h.indicator = indicator;
            tab.addView(indicator);

            if (SHOW_TAB_ICONS) {
                int iconPx = iconOnlyGlobal ? tokens.railIconPx : tokens.tabIconPx;
                h.iconDrawable = ModxIcons.tabIconForPx(catName, COLOR_TEXT_MUTED, iconPx);
                ImageView iv = new ImageView(getContext);
                LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(iconPx, iconPx);
                ivLp.setMargins(0, 0, 0, 0);
                iv.setLayoutParams(ivLp);
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                iv.setImageDrawable(h.iconDrawable);
                h.icon = iv;
                contentRow.addView(iv);
            }

            TextView tabText = new TextView(getContext);
            tabText.setTag("no_scale");
            tabText.setText(catName);
            tabText.setTextColor(COLOR_TEXT_MUTED);
            tabText.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.tabFontSp);
            tabText.setTypeface(fontMedium);
            tabText.setSingleLine(true);
            tabText.setEllipsize(TextUtils.TruncateAt.END);
            tabText.setIncludeFontPadding(false);
            tabText.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lpText = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
            lpText.setMargins(SHOW_TAB_ICONS ? labelGapPx : 0, 0, 0, 0);
            tabText.setLayoutParams(lpText);
            tabText.setVisibility(iconOnlyGlobal ? View.GONE : View.VISIBLE);
            h.label = tabText;
            contentRow.addView(tabText);

            tab.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (tabReorderController != null && tabReorderController.isDragActive()) return;
                        ModxTheme.hapticTap(v);
                        selectTab(h);
                    }
                });
            addPressAnim(tab);

            tabHolders.add(h);
            sidebarLayout.addView(tab);
            if (restoreTabName != null && restoreTabName.equals(catName)) {
                restoredHolder = h;
            }
        }

        applyTabMetrics(tokens);

        if (restoredHolder != null) {
            selectTab(restoredHolder, false);
            if (contentScrollView != null && restoreContentY > 0) {
                contentScrollView.post(new Runnable() {
                    @Override
                    public void run() {
                        if (stopChecking || instance == null) return;
                        if (contentScrollView != null) {
                            contentScrollView.scrollTo(0, restoreContentY);
                        }
                    }
                });
            }
            if (sidebarScroll != null && restoreSidebarY > 0) {
                sidebarScroll.post(new Runnable() {
                    @Override
                    public void run() {
                        if (stopChecking || instance == null) return;
                        if (sidebarScroll != null) {
                            sidebarScroll.scrollTo(0, restoreSidebarY);
                        }
                    }
                });
            }
        } else if (tabHolders.size() > 0) {
            selectTab(tabHolders.get(0), true);
        }
    }

    private void styleTab(TabHolder h, boolean selected) {
        styleTab(h, selected, false);
    }

    private void styleTab(TabHolder h, boolean selected, boolean animate) {
        if (h == null || h.root == null) return;
        ModxTheme.MenuScaleTokens tokens = ensureScaleTokens();
        boolean isRail = SHOW_TAB_ICONS && h.icon != null
                && (tokens.sidebarIconOnly || (isLoggedIn && focusMode));
        h.root.setBackground(ModxTheme.railTabBg(getContext, COLOR_ACCENT, selected, isRail));
        if (h.indicator != null) {
            h.indicator.setBackground(ModxTheme.railIndicatorBg(getContext, COLOR_ACCENT));
            h.indicator.animate().cancel();
            float targetAlpha = selected ? 1f : 0f;
            float targetScaleY = selected ? 1f : ModxTheme.TAB_INDICATOR_MIN_SCALE_Y;
            if (animate) {
                h.indicator.animate()
                        .alpha(targetAlpha)
                        .scaleY(targetScaleY)
                        .setDuration(ModxTheme.RAIL_ANIM_MS)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            } else {
                h.indicator.setAlpha(targetAlpha);
                h.indicator.setScaleY(targetScaleY);
            }
        }
        if (h.label != null) {
            h.label.setTextColor(selected ? ModxTheme.FG : COLOR_TEXT_MUTED);
            h.label.setTypeface(selected ? fontBold : fontMedium);
        }
        if (h.iconDrawable instanceof SvgIcon) {
            int targetColor = selected ? COLOR_ACCENT : COLOR_TEXT_MUTED;
            if (animate) {
                ((SvgIcon) h.iconDrawable).animateColor(targetColor, ModxTheme.RAIL_ANIM_MS);
            } else {
                ((SvgIcon) h.iconDrawable).setColor(targetColor);
            }
        }
    }

    private void selectTab(TabHolder selected) {
        selectTab(selected, true);
    }

    private void selectTab(TabHolder selected, boolean animate) {
        cancelAllDrags();
        if (selected != null && selected.name != null) {
            Preferences.setSavedSelectedTab(getContext, selected.name);
        }
        for (TabHolder t : tabHolders) styleTab(t, t == selected, animate);

        contentLayout.removeAllViews();
        LinearLayout selectedCatView = categoryViewsMap.get(selected.name);
        if (selectedCatView != null) {
            if (selectedCatView.getParent() != null) {
                ((ViewGroup) selectedCatView.getParent()).removeView(selectedCatView);
            }
            contentLayout.addView(selectedCatView, new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        }
        applyFirstCardSafeZone(ensureScaleTokens());
        contentScrollView.scrollTo(0, 0);
        ensureSelectedTabVisible(animate);

        contentLayout.animate().cancel();
        if (animate) {
            contentLayout.setAlpha(0f);
            contentLayout.setTranslationY(dp(6));
            contentLayout.animate().alpha(1f).translationY(0f).setDuration(180).setInterpolator(new DecelerateInterpolator(1.5f)).start();
        } else {
            contentLayout.setAlpha(1f);
            contentLayout.setTranslationY(0f);
        }
    }

    private boolean selectTabByName(String name) {
        for (TabHolder h : tabHolders) {
            if (h.name.equals(name)) {
                selectTab(h);
                return true;
            }
        }
        return false;
    }

    public void ShowMenu() {
        rootFrame.addView(mRootContainer);
        lastRootScreenW = screenW();
        lastRootScreenH = screenH();
        if (rootGlobalLayoutListener == null) {
            rootGlobalLayoutListener = new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (stopChecking || instance == null || rootFrame == null) return;
                    int sw = screenW();
                    int sh = screenH();
                    if (sw <= 0 || sh <= 0) return;
                    if (sw != lastRootScreenW || sh != lastRootScreenH) {
                        lastRootScreenW = sw;
                        lastRootScreenH = sh;
                        dismissCoachMarks(false);
                        keepInsideScreen();
                        if (isLoggedIn && menuFrame != null && menuFrame.getVisibility() == View.VISIBLE) {
                            ViewGroup.LayoutParams mlp = menuFrame.getLayoutParams();
                            int curW = (mlp != null && mlp.width > 0) ? mlp.width : menuFrame.getWidth();
                            int curH = (mlp != null && mlp.height > 0) ? mlp.height : menuFrame.getHeight();
                            if (curW > 0 && curH > 0) {
                                applyResponsiveScale(curW, curH);
                            }
                        }
                    }
                }
            };
            try {
                rootFrame.getViewTreeObserver().addOnGlobalLayoutListener(rootGlobalLayoutListener);
            } catch (Exception ignored) { }
        }
        if (showMenuRunnable != null) {
            mainHandler.removeCallbacks(showMenuRunnable);
        }
        showMenuRunnable = new Runnable() {
            @Override
            public void run() {
                if (stopChecking || instance == null) return;
                if (!isLoggedIn) {
                    showLoginScreen();
                } else {
                    if (contentScrollView instanceof SlimScrollView) {
                        ((SlimScrollView) contentScrollView).setScrollingEnabled(true);
                    }
                    buildFeaturesAndCategories(GetFeatureList());
                }
            }
        };
        mainHandler.postDelayed(showMenuRunnable, 300L);
    }

// ================================================================
// Recursively hide any TextView containing "Waiting for game lib"
// (LoginHelper বা অন্য কোথাও থেকে আসতে পারে)
// ================================================================
private void hideWaitingTexts(View root) {
    if (root == null) return;
    if (root instanceof TextView) {
        TextView tv = (TextView) root;
        CharSequence txt = tv.getText();
        if (txt != null) {
            String s = txt.toString().toLowerCase();
            if (s.contains("waiting") || s.contains("force load")
                || s.contains("game lib")) {
                tv.setVisibility(View.GONE);
                ViewParent p = tv.getParent();
                if (p instanceof View) {
                    ((View) p).setVisibility(View.GONE);
                }
            }
        }
    } else if (root instanceof ViewGroup) {
        ViewGroup vg = (ViewGroup) root;
        for (int i = 0; i < vg.getChildCount(); i++) {
            hideWaitingTexts(vg.getChildAt(i));
        }
    }
}
private int getLoginChromeHeightPx(int menuWidthPx) {
    int framePadV = (menuFrame != null)
            ? (menuFrame.getPaddingTop() + menuFrame.getPaddingBottom())
            : dp(BORDER_DP * 2);
    int dividerH = 0;
    if (updateBottomDividerVisibility() == View.VISIBLE && mBottomDivider != null) {
        dividerH = mBottomDivider.getHeight() > 0 ? mBottomDivider.getHeight() : dp(1);
    }
    int barH = 0;
    if (mBottomBar != null && mBottomBar.getVisibility() != View.GONE) {
        barH = mBottomBar.getHeight();
        if (barH <= 0 || mBottomBar.isLayoutRequested()) {
            int framePadH = (menuFrame != null)
                    ? (menuFrame.getPaddingLeft() + menuFrame.getPaddingRight())
                    : dp(BORDER_DP * 2);
            int innerW = Math.max(1, menuWidthPx - framePadH);
            mBottomBar.measure(
                    View.MeasureSpec.makeMeasureSpec(innerW, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            barH = mBottomBar.getMeasuredHeight();
            if (barH <= 0) barH = dp(52);
        }
    }
    return framePadV + dividerH + barH;
}

private int measureLoginContentHeightPx(int menuWidthPx) {
    if (contentLayout == null) return 0;
    int framePadH = (menuFrame != null)
            ? (menuFrame.getPaddingLeft() + menuFrame.getPaddingRight())
            : dp(BORDER_DP * 2);
    int ssvPadH = (contentScrollView != null)
            ? (contentScrollView.getPaddingLeft() + contentScrollView.getPaddingRight())
            : 0;
    int availW;
    if (menuWidthPx > 0) {
        availW = Math.max(1, menuWidthPx - framePadH - ssvPadH
                - contentLayout.getPaddingLeft() - contentLayout.getPaddingRight());
    } else {
        availW = contentLayout.getWidth() - contentLayout.getPaddingLeft() - contentLayout.getPaddingRight();
        if (availW <= 0 && contentScrollView != null) {
            availW = contentScrollView.getWidth() - contentScrollView.getPaddingLeft() - contentScrollView.getPaddingRight()
                    - contentLayout.getPaddingLeft() - contentLayout.getPaddingRight();
        }
    }
    if (availW <= 0) return 0;

    int measuredContentH = contentLayout.getPaddingTop() + contentLayout.getPaddingBottom();
    int unspecH = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
    for (int i = 0; i < contentLayout.getChildCount(); i++) {
        View child = contentLayout.getChildAt(i);
        if (child.getVisibility() == View.GONE) continue;

        int cw = availW;
        ViewGroup.LayoutParams clp = child.getLayoutParams();
        if (clp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) clp;
            measuredContentH += mlp.topMargin + mlp.bottomMargin;
            cw = Math.max(1, cw - mlp.leftMargin - mlp.rightMargin);
        }

        View measureTarget = child;
        int extraH = 0;
        int targetW = Math.max(1, cw - child.getPaddingLeft() - child.getPaddingRight());
        if (child instanceof ViewGroup && ((ViewGroup) child).getChildCount() == 1) {
            View inner = ((ViewGroup) child).getChildAt(0);
            if (inner.getVisibility() != View.GONE) {
                measureTarget = inner;
                extraH += child.getPaddingTop() + child.getPaddingBottom();
                ViewGroup.LayoutParams ilp = inner.getLayoutParams();
                if (ilp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams imlp = (ViewGroup.MarginLayoutParams) ilp;
                    extraH += imlp.topMargin + imlp.bottomMargin;
                    targetW = Math.max(1, targetW - imlp.leftMargin - imlp.rightMargin);
                }
            }
        } else {
            targetW = Math.max(1, cw);
        }

        int wSpec = View.MeasureSpec.makeMeasureSpec(targetW, View.MeasureSpec.EXACTLY);
        measureTarget.measure(wSpec, unspecH);
        measuredContentH += extraH + measureTarget.getMeasuredHeight();
    }
    return measuredContentH;
}

private int getDefaultMenuHeightPx() {
    int minH = dp(MIN_MENU_HEIGHT_DP);
    int maxH = Math.max(minH, Math.round(screenH() * 0.85f));
    return Math.min(dp(MENU_HEIGHT), maxH);
}

private int computeDesiredLoginWindowHeightPx(int menuWidthPx) {
    return getDefaultMenuHeightPx();
}

private void applyComputedLoginDefaultHeight(boolean flashIfOverflow) {
    if (isLoggedIn || loginUserResized || menuFrame == null) return;
    ViewGroup.LayoutParams lp = menuFrame.getLayoutParams();
    if (lp == null) return;
    int targetH = getDefaultMenuHeightPx();
    if (lp.height != targetH) {
        lp.height = targetH;
        menuFrame.setLayoutParams(lp);
        keepInsideScreen();
        if (mWindowManager != null && rootFrame != null && vmParams != null) {
            try {
                mWindowManager.updateViewLayout(rootFrame, vmParams);
            } catch (Exception ignored) { }
        }
    }
    updateLoginOverflowScroll(flashIfOverflow);
}

private void resetWindowSizeToDefault() {
    if (menuFrame == null) return;
    ViewGroup.LayoutParams lp = menuFrame.getLayoutParams();
    if (lp == null) return;
    loginUserResized = false;
    Preferences.clearSavedMenuSize(getContext);
    int minW = dp(MIN_MENU_WIDTH_DP);
    int minH = dp(MIN_MENU_HEIGHT_DP);
    int targetW = Math.min(dp(MENU_WIDTH), Math.max(minW, screenW() - dp(10)));
    int targetH = getDefaultMenuHeightPx();
    if (!isLoggedIn) {
        lastLoginAppliedScale = -1f;
        ModxTheme.MenuScaleTokens loginTokens = ModxTheme.resolveMenuTokens(
                getContext, targetW, Math.max(dp(MENU_HEIGHT), minH), MENU_WIDTH, MENU_HEIGHT);
        if (activeLoginHelper != null) {
            activeLoginHelper.applyScale(loginTokens.scale);
        }
        applyFooterMetrics(loginTokens);
        applyResizeGripAndToastMetrics(loginTokens);
    }
    lp.width = targetW;
    lp.height = targetH;
    menuFrame.setLayoutParams(lp);
    updateBottomDividerVisibility();
    applyResponsiveScale(targetW, targetH);
    keepInsideScreen();
    if (mWindowManager != null && rootFrame != null && vmParams != null) {
        try {
            mWindowManager.updateViewLayout(rootFrame, vmParams);
        } catch (Exception ignored) { }
    }
    if (!isLoggedIn && contentScrollView != null) {
        contentScrollView.post(new Runnable() {
            @Override
            public void run() {
                if (stopChecking || instance == null || isLoggedIn) return;
                applyComputedLoginDefaultHeight(false);
            }
        });
    }
}

private void updateLoginOverflowScroll(boolean flashIfOverflow) {
    if (isLoggedIn || !(contentScrollView instanceof SlimScrollView) || contentLayout == null) {
        return;
    }
    SlimScrollView ssv = (SlimScrollView) contentScrollView;
    int viewportH = ssv.getHeight() - ssv.getPaddingTop() - ssv.getPaddingBottom();
    if (viewportH <= 0) return;

    int targetW = (menuFrame != null && menuFrame.getWidth() > 0)
            ? menuFrame.getWidth()
            : dp(MENU_WIDTH);
    int measuredContentH = measureLoginContentHeightPx(targetW);
    if (measuredContentH <= 0) return;

    int enableTolPx = dp(2);
    int disableTolPx = dp(1);
    int deltaPx = measuredContentH - viewportH;
    boolean wasOverflow = loginOverflowActive;
    boolean overflow = wasOverflow ? (deltaPx > -disableTolPx) : (deltaPx > enableTolPx);

    loginOverflowActive = overflow;
    ssv.setScrollingEnabled(overflow);
    ssv.setLoginScrollMode(overflow);
    if (overflow && flashIfOverflow) {
        ssv.showScrollbarBriefly();
    }

    if (BuildConfig.SEC_DIAG) {
        if (wasOverflow != overflow || loginResizingNow || deltaPx != lastLoggedLoginDelta) {
            lastLoggedLoginDelta = deltaPx;
            float density = safeDisplayMetrics(getContext).density;
            if (density <= 0f) density = 1f;
            SecurityNative.diagUi(String.format(java.util.Locale.US,
                    "loginScroll: vpH=%dpx(%.1fdp) contentH=%dpx(%.1fdp) delta=%dpx(%.1fdp) tol=+6/-2dp was=%s now=%s resizing=%s flash=%s",
                    viewportH, viewportH / density,
                    measuredContentH, measuredContentH / density,
                    deltaPx, deltaPx / density,
                    wasOverflow, overflow, loginResizingNow, (overflow && flashIfOverflow)));
        }
    }
}

private void detachLoginScrollListeners() {
    loginOverflowActive = false;
    loginResizingNow = false;
    lastLoginViewportH = -1;
    lastLoginContentH = -1;
    lastLoginScreenW = -1;
    lastLoginScreenH = -1;
    lastLoginVisBottom = -1;
    lastLoggedLoginDelta = Integer.MIN_VALUE;
    if (contentScrollView != null && loginLayoutChangeListener != null) {
        contentScrollView.removeOnLayoutChangeListener(loginLayoutChangeListener);
    }
    if (contentLayout != null && loginLayoutChangeListener != null) {
        contentLayout.removeOnLayoutChangeListener(loginLayoutChangeListener);
    }
    if (contentScrollView != null && loginGlobalLayoutListener != null) {
        try {
            android.view.ViewTreeObserver vto = contentScrollView.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.removeOnGlobalLayoutListener(loginGlobalLayoutListener);
            }
        } catch (Exception ignored) { }
    }
    if (contentScrollView instanceof SlimScrollView) {
        ((SlimScrollView) contentScrollView).setLoginScrollMode(false);
    }
    loginLayoutChangeListener = null;
    loginGlobalLayoutListener = null;
    resetLoginTouchState();
    loginDragResetter = null;
}

private static boolean isSessionRevokedReason(String reason) {
    return "blocked".equals(reason)
            || "expired".equals(reason)
            || "device_mismatch".equals(reason)
            || "user_not_found".equals(reason)
            || "session_invalid".equals(reason)
            || "bad_input".equals(reason);
}

private void startPeriodicSessionCheck() {
    startPeriodicSessionCheck(SESSION_REVERIFY_INTERVAL_MS);
}

private void startPeriodicSessionCheck(long delayMs) {
    stopPeriodicSessionCheck();
    if (!isLoggedIn || stopChecking) return;
    sessionReverifyRunnable = new Runnable() {
        @Override
        public void run() {
            runPeriodicSessionCheck();
        }
    };
    sessionVerifyHandler.postDelayed(sessionReverifyRunnable, delayMs);
}

private void stopPeriodicSessionCheck() {
    if (sessionReverifyRunnable != null) {
        sessionVerifyHandler.removeCallbacks(sessionReverifyRunnable);
        sessionReverifyRunnable = null;
    }
    sessionReverifyInFlight = false;
}

private void runPeriodicSessionCheck() {
    if (!isLoggedIn || stopChecking || instance == null) return;
    if (sessionReverifyInFlight) {
        startPeriodicSessionCheck();
        return;
    }

    final String tokenToCheck = !TextUtils.isEmpty(activeSessionToken)
            ? activeSessionToken
            : SecureTokenStore.loadToken(getContext);
    final String deviceIdToCheck = !TextUtils.isEmpty(activeSessionDeviceId)
            ? activeSessionDeviceId
            : SecureTokenStore.loadDeviceId(getContext);

    if (TextUtils.isEmpty(tokenToCheck) || TextUtils.isEmpty(deviceIdToCheck)) {
        forceLogoutToLogin("session_invalid");
        return;
    }

    sessionReverifyInFlight = true;
    new Thread(new Runnable() {
        @Override
        public void run() {
            final String sentNonce = ModFirebase.generateNonce();
            final org.json.JSONObject r = ModFirebase.verifySession(
                    getContext, tokenToCheck, deviceIdToCheck, sentNonce);

            boolean ok = false;
            String reason = "network";
            String freshToken = "";
            String userOut = "";
            String respNonce = "";

            if (r != null) {
                ok = r.optBoolean("ok", false);
                reason = r.optString("reason", "unknown");
                freshToken = r.optString("token", "");
                userOut = r.optString("user", "");
                respNonce = r.optString("nonce", "");
            }

            if (ok) {
                if (TextUtils.isEmpty(freshToken)
                        || TextUtils.isEmpty(userOut)
                        || !sentNonce.equals(respNonce)
                        || !SecurityNative.verifySessionToken(freshToken, userOut, deviceIdToCheck, sentNonce)) {
                    ok = false;
                    reason = "session_invalid";
                }
            }

            final boolean fOk = ok;
            final String fReason = reason;
            final String fFreshToken = freshToken;
            final String fUserOut = userOut;

            if (fOk && !TextUtils.isEmpty(SecureTokenStore.loadToken(getContext))) {
                SecureTokenStore.saveToken(getContext, fFreshToken);
            }

            sessionVerifyHandler.post(new Runnable() {
                @Override
                public void run() {
                    sessionReverifyInFlight = false;
                    if (!isLoggedIn || stopChecking || instance == null) return;
                    if (fOk) {
                        lastSessionVerifyElapsedMs = android.os.SystemClock.elapsedRealtime();
                        activeSessionToken = fFreshToken;
                        activeSessionUser = fUserOut;
                        activeSessionDeviceId = deviceIdToCheck;
                        startPeriodicSessionCheck(SESSION_REVERIFY_INTERVAL_MS);
                    } else if (isSessionRevokedReason(fReason)) {
                        forceLogoutToLogin(fReason);
                    } else {
                        // Offline or transient network error: retry faster within 25m monotonic TTL
                        startPeriodicSessionCheck(SESSION_REVERIFY_RETRY_MS);
                    }
                }
            });
        }
    }).start();
}

private void forceLogoutToLogin(final String reason) {
    SecureTokenStore.clearToken(getContext);
    SecurityNative.clearVerifiedSession();
    Preferences.onSessionCleared();
    Runnable task = new Runnable() {
        @Override
        public void run() {
            stopPeriodicSessionCheck();
            cancelAllDrags();
            dismissUndoSnackbar(true);
            dismissAllTrackedDialogs();
            activeSessionToken = "";
            activeSessionUser = "";
            activeSessionDeviceId = "";
            isLoggedIn = false;
            setFocusModeEnabled(false, false);
            updateBottomDividerVisibility();
            updateHeaderWaveState();
            setTeleportPadVisible(false);
            showLoginScreen(reason);
        }
    };
    if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
        task.run();
    } else {
        sessionVerifyHandler.post(task);
    }
}

private void showLoginScreen() {
    showLoginScreen(null);
}

private void showLoginScreen(final String forcedLogoutReason) {
    if (isLoggedIn) return;

    cancelAllDrags();
    dismissCoachMarks(false);
    dismissUndoSnackbar(true);
    setFocusModeEnabled(false, false);
    detachLoginScrollListeners();
    loginUserResized = Preferences.isSavedMenuUserResized(getContext);
    lastLoginAppliedScale = -1f;

    if (mHeaderView  != null) mHeaderView.setVisibility(View.GONE);
    if (sidebarFrame != null) {
        sidebarFrame.setVisibility(View.GONE);
        ViewGroup.LayoutParams slp = sidebarFrame.getLayoutParams();
        if (slp != null && slp.width != 0) {
            slp.width = 0;
            sidebarFrame.setLayoutParams(slp);
        }
        lastSidebarW = 0;
    }
    if (sidebarScroll != null) sidebarScroll.setVisibility(View.GONE);
    if (mFocusToggleBtn != null) mFocusToggleBtn.setVisibility(View.GONE);
    if (mFocusMiniPill != null) mFocusMiniPill.setVisibility(View.GONE);
    if (mFocusLogoBox != null) mFocusLogoBox.setVisibility(View.GONE);
    if (mFocusLogoTitanic != null) mFocusLogoTitanic.setPaused(true);
    if (mFocusTopFade != null) mFocusTopFade.setVisibility(View.GONE);
    updateFocusPillTouchDelegates();
    if (mBottomBar != null) {
        ViewGroup.LayoutParams blp = mBottomBar.getLayoutParams();
        if (blp != null) { blp.height = WRAP_CONTENT; mBottomBar.setLayoutParams(blp); }
        mBottomBar.setAlpha(1f);
        mBottomBar.setVisibility(View.VISIBLE);
    }
    updateBottomDividerVisibility();

    applyContentStagePadding(ensureScaleTokens());
    contentLayout.removeAllViews();
    if (contentScrollView instanceof SlimScrollView) {
        ((SlimScrollView) contentScrollView).setLoginScrollMode(false);
        ((SlimScrollView) contentScrollView).setScrollingEnabled(false);
    }
    setWindowFocusable(true);

    if (activeLoginHelper != null) {
        activeLoginHelper.cleanup();
        activeLoginHelper = null;
    }

    final LoginHelper loginHelper = new LoginHelper(getContext, overlayRequired, new LoginHelper.Callback() {
        @Override
        public void onLoginSuccess(String token, String user, String deviceId) {
            detachLoginScrollListeners();
            if (activeLoginHelper != null) {
                activeLoginHelper.cleanup();
                activeLoginHelper = null;
            }
            activeSessionToken = token != null ? token : "";
            activeSessionUser = user != null ? user : "";
            activeSessionDeviceId = deviceId != null ? deviceId : "";
            boolean accentReset = Preferences.onSessionAuthenticated(activeSessionUser);
            setWindowFocusable(false);
            isLoggedIn = true;
            lastSessionVerifyElapsedMs = android.os.SystemClock.elapsedRealtime();

            if (!loginUserResized && menuFrame != null) {
                ViewGroup.LayoutParams mlp = menuFrame.getLayoutParams();
                if (mlp != null) {
                    int defH = getDefaultMenuHeightPx();
                    if (mlp.height != defH) {
                        mlp.height = defH;
                        menuFrame.setLayoutParams(mlp);
                        keepInsideScreen();
                    }
                }
            }

            if (accentReset) {
                int defAccent = ensureReadableAccent(FeatureStateStore.DEFAULT_MENU_COLOR);
                mCurrentHueF = getHueFromColor(defAccent);
                applyMenuColorLive(defAccent);
            }

            if (mHeaderView  != null) mHeaderView.setVisibility(View.VISIBLE);
            if (sidebarFrame != null) {
                ModxTheme.MenuScaleTokens tokens = ensureScaleTokens();
                int targetW = effectiveSidebarWidthPx(tokens);
                ViewGroup.LayoutParams slp = sidebarFrame.getLayoutParams();
                if (slp != null) {
                    slp.width = targetW;
                    sidebarFrame.setLayoutParams(slp);
                }
                lastSidebarW = targetW;
                sidebarFrame.setVisibility(View.VISIBLE);
            }
            if (sidebarScroll != null) sidebarScroll.setVisibility(View.VISIBLE);
            updateBottomDividerVisibility();

            if (contentScrollView instanceof SlimScrollView) {
                ((SlimScrollView) contentScrollView).setOnUserVerticalScrollListener(null);
                ((SlimScrollView) contentScrollView).setLoginScrollMode(false);
                ((SlimScrollView) contentScrollView).setScrollingEnabled(true);
            }
            contentLayout.removeAllViews();
            buildFeaturesAndCategories(GetFeatureList());
            setFocusModeEnabled(Preferences.isFocusMode(), false);
            ViewGroup.LayoutParams postLp = menuFrame != null ? menuFrame.getLayoutParams() : null;
            int postW = (postLp != null && postLp.width > 0) ? postLp.width
                    : (menuFrame != null && menuFrame.getWidth() > 0 ? menuFrame.getWidth() : dp(MENU_WIDTH));
            int postH = (postLp != null && postLp.height > 0) ? postLp.height
                    : (menuFrame != null && menuFrame.getHeight() > 0 ? menuFrame.getHeight() : dp(MENU_HEIGHT));
            applyResponsiveScale(postW, postH);
            updateHeaderWaveState();
            startPeriodicSessionCheck();
        }
    });
    loginHelper.setOnContentMetricsChanged(new Runnable() {
        @Override
        public void run() {
            if (isLoggedIn) return;
            if (!loginUserResized) {
                applyComputedLoginDefaultHeight(false);
            } else {
                updateLoginOverflowScroll(false);
            }
        }
    });
    activeLoginHelper = loginHelper;

    final View loginView = loginHelper.buildView();
    if (!TextUtils.isEmpty(forcedLogoutReason)) {
        if ("blocked".equals(forcedLogoutReason)) {
            loginHelper.showExternalStatus("Account blocked", true);
        } else if ("expired".equals(forcedLogoutReason)) {
            loginHelper.showExternalStatus("Key expired", true);
        } else if ("device_mismatch".equals(forcedLogoutReason)) {
            loginHelper.showExternalStatus("Registered to another device", false);
        } else if ("user_not_found".equals(forcedLogoutReason)) {
            loginHelper.showExternalStatus("Account no longer exists", false);
        } else {
            loginHelper.showExternalStatus("Session invalid or expired", false);
        }
    }

    // ================================================================
    // Drag wrapper — EditText touch সরাসরি EditText-কে দেই,
    // card background বা অন্য জায়গায় drag করলে window move হয়;
    // আর login overflow scroll চালু থাকলে vertical drag scroll করে,
    // horizontal drag window move করে।
    // ================================================================
    abstract class LoginDragContainer extends FrameLayout {
        LoginDragContainer(Context c) { super(c); }
        abstract void resetTouchState();
    }
    final LoginDragContainer dragWrapper = new LoginDragContainer(Menu.this.getContext) {
        private float downX, downY;
        private int   startWindowX, startWindowY;
        private boolean dragging = false;
        private boolean touchInEditText = false;
        private boolean touchInCheck = false;
        private boolean childConsumedDown = false;
        private int lastOrientation =
                Menu.this.getContext.getResources().getConfiguration().orientation;
        private final Rect hitRect = new Rect();
        private final int slop =
                ViewConfiguration.get(Menu.this.getContext).getScaledTouchSlop();

        @Override
        void resetTouchState() {
            boolean wasDragging = dragging;
            touchInEditText = false;
            touchInCheck = false;
            childConsumedDown = false;
            dragging = false;
            if (wasDragging) {
                loginHelper.setMenuWindowDragging(false);
            }
            if (menuFrame != null
                    && menuFrame.getVisibility() == View.VISIBLE
                    && !isViewCollapsed()) {
                menuFrame.setAlpha(1f);
            }
        }

        private boolean isPointInChildEditText(View v, float x, float y) {
            if (v == null || v.getVisibility() != View.VISIBLE) return false;
            if (v instanceof EditText) {
                hitRect.set(0, 0, v.getWidth(), v.getHeight());
                offsetDescendantRectToMyCoords(v, hitRect);
                return hitRect.contains(Math.round(x), Math.round(y));
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                    if (isPointInChildEditText(vg.getChildAt(i), x, y)) {
                        return true;
                    }
                }
            }
            return false;
        }

        @Override
        public void onWindowFocusChanged(boolean hasWindowFocus) {
            super.onWindowFocusChanged(hasWindowFocus);
            resetTouchState();
        }

        @Override
        protected void onDetachedFromWindow() {
            resetTouchState();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onConfigurationChanged(Configuration newConfig) {
            super.onConfigurationChanged(newConfig);
            resetTouchState();
            if (newConfig != null && newConfig.orientation != lastOrientation) {
                lastOrientation = newConfig.orientation;
                loginHelper.resetPasswordVisibility();
            }
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                dragging = false;
                touchInEditText = isPointInChildEditText(this, ev.getX(), ev.getY());
                touchInCheck = !touchInEditText
                        && (loginHelper.isTouchOnShowCheck(ev.getRawX(), ev.getRawY())
                            || loginHelper.isTouchOnRememberCheck(ev.getRawX(), ev.getRawY()));
                downX = ev.getRawX();
                downY = ev.getRawY();
                if (vmParams != null) {
                    startWindowX = vmParams.x;
                    startWindowY = vmParams.y;
                }
                if (touchInEditText) {
                    if (loginOverflowActive && getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    childConsumedDown = super.dispatchTouchEvent(ev);
                    return childConsumedDown;
                }
                if (touchInCheck) {
                    childConsumedDown = super.dispatchTouchEvent(ev);
                    return childConsumedDown;
                }
                // Let children see DOWN first; claim non-child background only when draggable
                childConsumedDown = super.dispatchTouchEvent(ev);
                return childConsumedDown || (vmParams != null);
            }

            if (touchInEditText) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    touchInEditText = false;
                    touchInCheck = false;
                    childConsumedDown = false;
                    dragging = false;
                    if (menuFrame != null) menuFrame.setAlpha(1f);
                }
                return super.dispatchTouchEvent(ev);
            }

            if (touchInCheck) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    touchInEditText = false;
                    touchInCheck = false;
                    childConsumedDown = false;
                    dragging = false;
                    if (menuFrame != null) menuFrame.setAlpha(1f);
                }
                return super.dispatchTouchEvent(ev);
            }

            switch (action) {
                case MotionEvent.ACTION_MOVE: {
                    float dx = ev.getRawX() - downX;
                    float dy = ev.getRawY() - downY;
                    if (!dragging) {
                        float adx = Math.abs(dx);
                        float ady = Math.abs(dy);
                        if (adx > slop || ady > slop) {
                            if (loginOverflowActive && ady >= adx) {
                                return false;
                            }
                            dragging = true;
                            if (getParent() != null) {
                                getParent().requestDisallowInterceptTouchEvent(true);
                            }
                            loginHelper.setMenuWindowDragging(true);
                            // Cancel children's gesture
                            MotionEvent cancel = MotionEvent.obtain(ev);
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            super.dispatchTouchEvent(cancel);
                            cancel.recycle();
                        }
                    }
                    if (dragging) {
                        if (vmParams != null) {
                            menuFrame.setAlpha(0.75f);
                            moveWindow(startWindowX + (int) dx,
                                       startWindowY + (int) dy);
                        }
                        return true;
                    }
                    boolean moveHandled = super.dispatchTouchEvent(ev);
                    return moveHandled || childConsumedDown || (vmParams != null);
                }

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    boolean wasDragging = dragging;
                    boolean wasChildConsumed = childConsumedDown;
                    touchInEditText = false;
                    touchInCheck = false;
                    childConsumedDown = false;
                    dragging = false;
                    if (menuFrame != null) {
                        menuFrame.setAlpha(1f);
                    }
                    boolean upHandled = false;
                    if (!wasDragging || action == MotionEvent.ACTION_CANCEL) {
                        upHandled = super.dispatchTouchEvent(ev);
                    }
                    if (wasDragging) {
                        loginHelper.setMenuWindowDragging(false);
                        if (vmParams != null) {
                            Preferences.setSavedMenuPosition(getContext, vmParams.x, vmParams.y);
                        }
                        return true;
                    }
                    if (action == MotionEvent.ACTION_UP
                            && !loginHelper.isTouchOnShowCheck(ev.getRawX(), ev.getRawY())
                            && !loginHelper.isTouchOnRememberCheck(ev.getRawX(), ev.getRawY())) {
                        loginHelper.dismissTextActionMode();
                    }
                    return upHandled || wasChildConsumed || (vmParams != null);
                }
            }
            return super.dispatchTouchEvent(ev);
        }
    };
    loginDragResetter = new Runnable() {
        @Override
        public void run() {
            dragWrapper.resetTouchState();
        }
    };

    dragWrapper.addView(loginView,
            new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
    contentLayout.addView(dragWrapper,
            new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
    if (contentScrollView instanceof SlimScrollView) {
        ((SlimScrollView) contentScrollView).setOnUserVerticalScrollListener(new Runnable() {
            @Override
            public void run() {
                if (activeLoginHelper != null) {
                    activeLoginHelper.dismissTextActionMode();
                }
            }
        });
    }
    loginHelper.prepareActionModeHost();
    int curW = (menuFrame != null && menuFrame.getWidth() > 0) ? menuFrame.getWidth()
            : (menuFrame != null && menuFrame.getLayoutParams() != null && menuFrame.getLayoutParams().width > 0
                ? menuFrame.getLayoutParams().width : dp(MENU_WIDTH));
    int curH = (menuFrame != null && menuFrame.getHeight() > 0) ? menuFrame.getHeight()
            : (menuFrame != null && menuFrame.getLayoutParams() != null && menuFrame.getLayoutParams().height > 0
                ? menuFrame.getLayoutParams().height : dp(MENU_HEIGHT));
    applyResponsiveScale(curW, curH);
    applyComputedLoginDefaultHeight(false);

    loginLayoutChangeListener = new View.OnLayoutChangeListener() {
        @Override
        public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
            if (isLoggedIn) return;
            if (left != oldLeft || top != oldTop || right != oldRight || bottom != oldBottom) {
                if (!loginUserResized) {
                    applyComputedLoginDefaultHeight(loginResizingNow);
                } else {
                    updateLoginOverflowScroll(loginResizingNow);
                }
            }
        }
    };
    contentScrollView.addOnLayoutChangeListener(loginLayoutChangeListener);
    contentLayout.addOnLayoutChangeListener(loginLayoutChangeListener);

    lastLoginScreenW = screenW();
    lastLoginScreenH = screenH();
    loginGlobalLayoutListener = new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
        private final Rect visRect = new Rect();
        @Override
        public void onGlobalLayout() {
            if (isLoggedIn || contentScrollView == null || contentLayout == null) return;
            int sw = screenW();
            int sh = screenH();
            boolean screenChanged = false;
            if (sw != lastLoginScreenW || sh != lastLoginScreenH) {
                lastLoginScreenW = sw;
                lastLoginScreenH = sh;
                screenChanged = true;
                if (!loginUserResized) {
                    applyComputedLoginDefaultHeight(false);
                }
                keepInsideScreen();
            }
            int vh = contentScrollView.getHeight();
            int ch = contentLayout.getHeight();
            int visBottom = -1;
            if (rootFrame != null) {
                try {
                    rootFrame.getWindowVisibleDisplayFrame(visRect);
                    visBottom = visRect.bottom;
                } catch (Exception ignored) { }
            }
            if (vh != lastLoginViewportH || ch != lastLoginContentH || visBottom != lastLoginVisBottom || screenChanged) {
                boolean kbChanged = (visBottom != lastLoginVisBottom);
                boolean contentChanged = (ch != lastLoginContentH);
                lastLoginViewportH = vh;
                lastLoginContentH = ch;
                lastLoginVisBottom = visBottom;
                if (!loginUserResized && (contentChanged || screenChanged)) {
                    applyComputedLoginDefaultHeight(loginResizingNow);
                } else {
                    updateLoginOverflowScroll(loginResizingNow);
                }
                if (kbChanged && loginOverflowActive && rootFrame != null) {
                    View focused = rootFrame.findFocus();
                    if (focused instanceof EditText && focused.getHeight() > 0) {
                        focused.requestRectangleOnScreen(
                                new Rect(0, 0, focused.getWidth(), focused.getHeight()), false);
                    }
                }
                if (kbChanged || screenChanged) {
                    resetLoginTouchState();
                    if (screenChanged && activeLoginHelper != null) {
                        activeLoginHelper.resetPasswordVisibility();
                    }
                    if (activeLoginHelper != null) {
                        activeLoginHelper.repositionTextActionMode();
                    }
                }
            }
        }
    };
    contentScrollView.getViewTreeObserver().addOnGlobalLayoutListener(loginGlobalLayoutListener);

// ★ Login screen থেকে "Waiting for game lib" সরাই
// ★ Multiple passes — LoginHelper যা-ই add করুক, hide হবে
for (final long delay : new long[]{ 50, 200, 500, 1000, 2000, 4000 }) {
    contentLayout.postDelayed(new Runnable() {
        @Override
        public void run() {
            hideWaitingTexts(contentLayout);
        }
    }, delay);
}
    boolean hasSavedToken = !TextUtils.isEmpty(SecureTokenStore.loadToken(getContext));
    boolean keepCollapsedForAutoLogin = TextUtils.isEmpty(forcedLogoutReason)
            && hasSavedToken
            && Preferences.hasSavedMenuExpanded(getContext)
            && !Preferences.isSavedMenuExpanded(getContext);
    if (isViewCollapsed() && !keepCollapsedForAutoLogin) {
        menuFrame.post(new Runnable() {
            @Override
            public void run() {
                try { expandMenu(); } catch (Exception ignored) { }
            }
        });
    } else if (!isViewCollapsed()) {
        menuFrame.post(new Runnable() {
            @Override
            public void run() {
                if (!isLoggedIn && !loginUserResized) {
                    applyComputedLoginDefaultHeight(false);
                }
            }
        });
    }
}
    private int resolveInitialWindowX(int estW) {
        int rawX = Preferences.hasSavedMenuPosition(getContext)
                ? Preferences.getSavedMenuX(getContext, POS_X)
                : POS_X;
        return Math.max(0, Math.min(rawX, Math.max(0, screenW() - estW)));
    }

    private int resolveInitialWindowY(int estH) {
        int rawY = Preferences.hasSavedMenuPosition(getContext)
                ? Preferences.getSavedMenuY(getContext, effectivePosY)
                : effectivePosY;
        return Math.max(0, Math.min(rawY, Math.max(0, screenH() - estH)));
    }

    private int estimatedWindowWidthForInit() {
        if (menuFrame != null && menuFrame.getVisibility() == View.VISIBLE && menuFrame.getLayoutParams() != null
                && menuFrame.getLayoutParams().width > 0) {
            return menuFrame.getLayoutParams().width;
        }
        return dp(87);
    }

    private int estimatedWindowHeightForInit() {
        if (menuFrame != null && menuFrame.getVisibility() == View.VISIBLE && menuFrame.getLayoutParams() != null
                && menuFrame.getLayoutParams().height > 0) {
            return menuFrame.getLayoutParams().height;
        }
        return dp(87);
    }

    @SuppressLint("WrongConstant")
    public void SetWindowManagerWindowService() {
        int iparams = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? 2038 : 2002;
        vmParams = new WindowManager.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, iparams, 8 | FLAG_TRANSLUCENT_STATUS, -3);
        vmParams.gravity = 51;
        vmParams.x = resolveInitialWindowX(estimatedWindowWidthForInit());
        vmParams.y = resolveInitialWindowY(estimatedWindowHeightForInit());
        vmParams.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
    vmParams.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                           | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN;
        mWindowManager = (WindowManager) getContext.getSystemService(getContext.WINDOW_SERVICE);
        mWindowManager.addView(rootFrame, vmParams);
        overlayRequired = true;
        if (BuildConfig.SEC_DIAG) {
            SecurityNative.diagUi("Menu window added (service): type=" + vmParams.type
                    + " flags=0x" + Integer.toHexString(vmParams.flags)
                    + " ctx=" + getContext.getClass().getSimpleName());
        }
    }

    @SuppressLint("WrongConstant")
    public void SetWindowManagerActivity() {
        vmParams = new WindowManager.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, POS_X, POS_Y, WindowManager.LayoutParams.TYPE_APPLICATION, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_OVERSCAN | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_SPLIT_TOUCH, PixelFormat.TRANSPARENT);
        vmParams.gravity = 51;
        vmParams.x = resolveInitialWindowX(estimatedWindowWidthForInit());
        vmParams.y = resolveInitialWindowY(estimatedWindowHeightForInit());
        mWindowManager = ((Activity) getContext).getWindowManager();
        mWindowManager.addView(rootFrame, vmParams);
        if (BuildConfig.SEC_DIAG) {
            SecurityNative.diagUi("Menu window added (activity): type=" + vmParams.type
                    + " flags=0x" + Integer.toHexString(vmParams.flags)
                    + " ctx=" + getContext.getClass().getSimpleName());
        }
    }

    private boolean isViewCollapsed() { return rootFrame == null || mCollapsed.getVisibility() == View.VISIBLE; }
    private int convertDipToPixels(int i) { return (int)((i * safeDisplayMetrics(getContext).density) + 0.5f); }
    private int dp(int i) { return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (float) i, safeDisplayMetrics(getContext)); }
    private float dpf(float v) { return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, safeDisplayMetrics(getContext)); }
    public void setVisibility(int view) {
        if (lastMenuVisibility == view && rootFrame != null && rootFrame.getVisibility() == view) {
            return;
        }
        lastMenuVisibility = view;
        if (rootFrame != null) rootFrame.setVisibility(view);
        updateHeaderWaveState();
        if (activeLoginHelper != null) {
            activeLoginHelper.onHostVisibilityChanged(view == View.VISIBLE && !isLoggedIn);
        }
    }

    public boolean isDestroyed() {
        return stopChecking || instance != this;
    }

    private static boolean isAttachedToWindowCompat(View v) {
        if (v == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            return v.isAttachedToWindow();
        }
        return v.getWindowToken() != null;
    }

    public void saveMenuUiState(boolean syncCommit) {
        if (getContext == null) return;
        boolean hasPos = (vmParams != null);
        int x = hasPos ? vmParams.x : 0;
        int y = hasPos ? vmParams.y : 0;
        int w = 0;
        int h = 0;
        if (menuFrame != null) {
            ViewGroup.LayoutParams lp = menuFrame.getLayoutParams();
            w = (lp != null && lp.width > 0) ? lp.width : menuFrame.getWidth();
            h = (lp != null && lp.height > 0) ? lp.height : menuFrame.getHeight();
        }
        boolean expanded = (menuFrame != null && menuFrame.getVisibility() == View.VISIBLE && !isViewCollapsed());
        String tab = getCurrentSelectedTabName();
        Preferences.saveMenuUiState(
                getContext,
                x, y, hasPos,
                w, h, loginUserResized,
                expanded, iconHiddenByUser,
                tab, syncCommit
        );
    }

    public void ensureAttachedAndVisible() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    ensureAttachedAndVisible();
                }
            });
            return;
        }
        if (isDestroyed() || rootFrame == null || mWindowManager == null) return;

        if (rootFrame.getParent() == null && !isAttachedToWindowCompat(rootFrame) && vmParams != null) {
            try {
                mWindowManager.addView(rootFrame, vmParams);
            } catch (Exception e) {
                if (BuildConfig.SEC_DIAG) {
                    SecurityNative.diagUi("ensureAttachedAndVisible addView failed: " + SecurityNative.diagException(e));
                }
            }
        }
        if (mRootContainer != null && mRootContainer.getParent() == null) {
            try {
                rootFrame.addView(mRootContainer);
            } catch (Exception ignored) { }
        }

        rootFrame.setVisibility(View.VISIBLE);
        lastMenuVisibility = View.VISIBLE;

        if (mCollapsed != null) mCollapsed.animate().cancel();
        if (menuFrame != null) menuFrame.animate().cancel();

        boolean shouldExpand = Preferences.hasSavedMenuExpanded(getContext)
                ? Preferences.isSavedMenuExpanded(getContext)
                : !isViewCollapsed();
        if (shouldExpand && menuFrame != null && mCollapsed != null) {
            mCollapsed.setVisibility(View.GONE);
            mCollapsed.setScaleX(1f);
            mCollapsed.setScaleY(1f);
            mCollapsed.setAlpha(ICON_ALPHA);
            menuFrame.setVisibility(View.VISIBLE);
            menuFrame.setAlpha(1f);
            menuFrame.setScaleX(1f);
            menuFrame.setScaleY(1f);
        } else if (mCollapsed != null && menuFrame != null) {
            menuFrame.setVisibility(View.GONE);
            menuFrame.setAlpha(1f);
            menuFrame.setScaleX(1f);
            menuFrame.setScaleY(1f);
            mCollapsed.setVisibility(View.VISIBLE);
            mCollapsed.setScaleX(1f);
            mCollapsed.setScaleY(1f);
            mCollapsed.setAlpha(iconHiddenByUser ? 0f : ICON_ALPHA);
        }

        keepInsideScreen();
        if (isLoggedIn) {
            updateHeaderWaveState();
        }
    }

    public void onHostBackgrounded() {
        if (isDestroyed()) return;
        hostInBackground = true;
        SecurityNative.setHostBackgrounded(true);
        cancelAllDrags();
        dismissCoachMarks(false);
        if (mTitleTitanic != null) {
            mTitleTitanic.setPaused(true);
        }
        if (mFocusLogoTitanic != null) {
            mFocusLogoTitanic.setPaused(true);
        }
        stopPeriodicSessionCheck();
        if (activeLoginHelper != null) {
            activeLoginHelper.onHostVisibilityChanged(false);
        }
        if (!isLoggedIn && windowIsFocusable) {
            setWindowFocusable(false);
        }
        saveMenuUiState(false);
        Preferences.flush("host_backgrounded");
    }

    public void onHostForegroundResumed() {
        if (isDestroyed()) return;
        hostInBackground = false;
        SecurityNative.setHostBackgrounded(false);
        ensureAttachedAndVisible();
        if (!isLoggedIn) {
            boolean expanded = (menuFrame != null && menuFrame.getVisibility() == View.VISIBLE && !isViewCollapsed());
            if (expanded) {
                setWindowFocusable(true);
                if (activeLoginHelper != null) {
                    activeLoginHelper.prepareActionModeHost();
                    activeLoginHelper.onHostVisibilityChanged(true);
                }
            }
        } else {
            updateHeaderWaveState();
            long nowElapsed = android.os.SystemClock.elapsedRealtime();
            long elapsed = (lastSessionVerifyElapsedMs > 0L)
                    ? (nowElapsed - lastSessionVerifyElapsedMs)
                    : SESSION_REVERIFY_INTERVAL_MS;
            if (elapsed >= SESSION_REVERIFY_INTERVAL_MS) {
                runPeriodicSessionCheck();
            } else {
                long remaining = Math.max(1000L, SESSION_REVERIFY_INTERVAL_MS - elapsed);
                startPeriodicSessionCheck(remaining);
            }
        }
    }

    public void onHostConfigurationChanged() {
        if (isDestroyed()) return;
        keepInsideScreen();
        if (menuFrame != null && menuFrame.getVisibility() == View.VISIBLE) {
            ViewGroup.LayoutParams mlp = menuFrame.getLayoutParams();
            int curW = (mlp != null && mlp.width > 0) ? mlp.width : menuFrame.getWidth();
            int curH = (mlp != null && mlp.height > 0) ? mlp.height : menuFrame.getHeight();
            if (curW > 0 && curH > 0) {
                applyResponsiveScale(curW, curH);
            }
        }
    }

private void setWindowFocusable(boolean focusable) {
    if (vmParams == null || mWindowManager == null || rootFrame == null) {
        if (BuildConfig.SEC_DIAG) {
            SecurityNative.diagUi("setWindowFocusable(" + focusable + ") skipped: wm="
                    + (mWindowManager != null) + " vmParams=" + (vmParams != null)
                    + " root=" + (rootFrame != null));
        }
        return;
    }
    try {
        if (focusable) {
            if (!windowIsFocusable) {
                int oldFlags = vmParams.flags;
                savedWindowFlags = oldFlags;

                vmParams.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
                vmParams.flags &= ~WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM;
                vmParams.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;

                vmParams.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
                                       | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN;

                windowIsFocusable = true;
                mWindowManager.updateViewLayout(rootFrame, vmParams);
                if (BuildConfig.SEC_DIAG) {
                    SecurityNative.diagUi("setWindowFocusable(true): oldFlags=0x"
                            + Integer.toHexString(oldFlags)
                            + " newFlags=0x" + Integer.toHexString(vmParams.flags)
                            + " softInput=0x" + Integer.toHexString(vmParams.softInputMode)
                            + " token=" + (rootFrame.getWindowToken() != null));
                }
            }
        } else {
            if (windowIsFocusable) {
                int oldFlags = vmParams.flags;
                try {
                    View focused = rootFrame.findFocus();
                    if (focused != null) focused.clearFocus();
                } catch (Exception ignored) { }

                vmParams.flags = savedWindowFlags;
                vmParams.softInputMode = 0;
                windowIsFocusable = false;
                mWindowManager.updateViewLayout(rootFrame, vmParams);
                if (BuildConfig.SEC_DIAG) {
                    SecurityNative.diagUi("setWindowFocusable(false): oldFlags=0x"
                            + Integer.toHexString(oldFlags)
                            + " newFlags=0x" + Integer.toHexString(vmParams.flags)
                            + " token=" + (rootFrame.getWindowToken() != null));
                }

                try {
                    InputMethodManager imm = (InputMethodManager)
                            getContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.hideSoftInputFromWindow(rootFrame.getWindowToken(), 0);
                } catch (Exception ignored) { }
            }
        }
    } catch (Exception e) {
        Log.e(TAG, "setWindowFocusable: " + e);
        if (BuildConfig.SEC_DIAG) {
            SecurityNative.diagUi("setWindowFocusable(" + focusable + ") failed: "
                    + SecurityNative.diagException(e));
        }
    }
}
    
    
    public void setTeleportPadVisible(boolean visible) {
        if (tpPadView != null) {
            tpPadView.setVisibility(visible ? View.VISIBLE : View.GONE);
            if (!visible && tpPadView instanceof TeleportPadTouchView) {
                ((TeleportPadTouchView) tpPadView).clearMarker();
            }
        }
        if (!visible && mMenuTeleportPad != null) {
            mMenuTeleportPad.clearMarker();
        }
    }

    private void syncTeleportMarkersFromFloating(float nx, float ny) {
        if (mSyncingTpMarkers) return;
        mSyncingTpMarkers = true;
        try {
            if (mMenuTeleportPad != null) {
                mMenuTeleportPad.setMarkerNorm(nx, ny);
            }
        } finally {
            mSyncingTpMarkers = false;
        }
    }

    private void syncTeleportMarkersFromMenu(float nx, float ny) {
        if (mSyncingTpMarkers) return;
        mSyncingTpMarkers = true;
        try {
            if (tpPadView instanceof TeleportPadTouchView) {
                ((TeleportPadTouchView) tpPadView).setMarkerNorm(nx, ny);
            }
        } finally {
            mSyncingTpMarkers = false;
        }
    }

    private void dismissAllTrackedDialogs() {
        if (activeColorPickerDialog != null) {
            try {
                if (activeColorPickerDialog.isShowing()) {
                    activeColorPickerDialog.dismiss();
                }
            } catch (Throwable ignored) { }
            activeColorPickerDialog = null;
        }
        ArrayList<AlertDialog> copy = new ArrayList<AlertDialog>(activeDialogs);
        activeDialogs.clear();
        for (int i = 0; i < copy.size(); i++) {
            AlertDialog d = copy.get(i);
            if (d != null) {
                try {
                    if (d.isShowing()) d.dismiss();
                } catch (Throwable ignored) { }
            }
        }
        if (BuildConfig.SEC_DIAG) {
            DiagLogViewer.dismissActive();
        }
    }

    private void cleanupMenuResources(String flushReason) {
        saveMenuUiState(true);
        Preferences.flush(flushReason);
        Preferences.onSessionCleared();
        hostInBackground = false;
        SecurityNative.setHostBackgrounded(false);
        stopChecking = true;
        isLoggedIn = false;
        if (mTitleTitanic != null) {
            mTitleTitanic.release();
            mTitleTitanic = null;
        }
        if (mFocusLogoTitanic != null) {
            mFocusLogoTitanic.release();
            mFocusLogoTitanic = null;
        }
        if (mFocusLogoView != null) {
            mFocusLogoView.release();
            mFocusLogoView = null;
        }
        if (mFocusLogoBox != null) {
            mFocusLogoBox.animate().cancel();
            mFocusLogoBox.setVisibility(View.GONE);
            mFocusLogoBox = null;
        }
        mFocusLogoTypeface = null;
        stopPeriodicSessionCheck();
        if (showMenuRunnable != null) {
            mainHandler.removeCallbacks(showMenuRunnable);
            showMenuRunnable = null;
        }
        if (subGuardRunnable != null) {
            mainHandler.removeCallbacks(subGuardRunnable);
            subGuardRunnable = null;
        }
        if (mMenuToastHideRunnable != null) {
            mainHandler.removeCallbacks(mMenuToastHideRunnable);
            mMenuToastHideRunnable = null;
        }
        cancelAllDrags();
        dismissCoachMarks(false);
        loginDragResetter = null;
        dismissUndoSnackbar(true);
        if (focusAnimator != null) {
            focusAnimator.cancel();
            focusAnimator = null;
        }
        if (mHideHoldProgress != null) {
            mHideHoldProgress.animate().cancel();
        }
        if (mFocusPillHideProgress != null) {
            mFocusPillHideProgress.animate().cancel();
        }
        if (mFocusToggleBtn != null) {
            mFocusToggleBtn.animate().cancel();
        }
        if (mFocusMiniPill != null) {
            mFocusMiniPill.animate().cancel();
        }
        if (mFocusTopFade != null) {
            mFocusTopFade.setVisibility(View.GONE);
        }
        if (mFocusPillTouchDelegate != null) {
            mFocusPillTouchDelegate.clear();
            mFocusPillTouchDelegate = null;
        }
        if (contentStage != null) {
            contentStage.setTouchDelegate(null);
        }
        if (contentLayout != null) {
            contentLayout.animate().cancel();
        }
        if (menuFrame != null) {
            menuFrame.animate().cancel();
        }
        if (mCollapsed != null) {
            mCollapsed.animate().cancel();
        }
        dismissAllTrackedDialogs();
        activeSessionToken = "";
        activeSessionUser = "";
        activeSessionDeviceId = "";
        detachLoginScrollListeners();
        if (rootFrame != null && rootGlobalLayoutListener != null) {
            try {
                android.view.ViewTreeObserver vto = rootFrame.getViewTreeObserver();
                if (vto.isAlive()) {
                    vto.removeOnGlobalLayoutListener(rootGlobalLayoutListener);
                }
            } catch (Exception ignored) { }
            rootGlobalLayoutListener = null;
        }
        if (activeLoginHelper != null) {
            activeLoginHelper.cleanup();
            activeLoginHelper = null;
        }
        if (rootFrame != null && mWindowManager != null) {
            try { rootFrame.removeView(mRootContainer); } catch (Exception ignored) { }
            try {
                mWindowManager.removeViewImmediate(rootFrame);
            } catch (Exception e1) {
                try { mWindowManager.removeView(rootFrame); } catch (Exception ignored) { }
            }
        }
        if (tpPadView != null && tpPadWindowManager != null) {
            try {
                tpPadWindowManager.removeViewImmediate(tpPadView);
            } catch (Exception e1) {
                try { tpPadWindowManager.removeView(tpPadView); } catch (Exception ignored) { }
            }
        }
        if (instance == this) {
            instance = null;
        }
    }

    public void onDestroy() {
        cleanupMenuResources("menu_onDestroy");
    }

    private Button dialogButton(String text, boolean primary) {
        Button b = new Button(getContext);
        b.setText(text);
        b.setAllCaps(false);
        b.setTypeface(fontBold);
        b.setTextSize(12.5f);
        b.setMinHeight(dp(42));
        b.setMinimumHeight(dp(42));
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        if (primary) {
            b.setTextColor(ModxTheme.onAccent(COLOR_ACCENT));
            b.setBackground(ModxTheme.primaryButtonBg(getContext, COLOR_ACCENT));
        } else {
            b.setTextColor(ModxTheme.FG);
            b.setBackground(ModxTheme.secondaryButtonBg(getContext));
        }
        flatten(b);
        addPressAnim(b);
        return b;
    }

    private AlertDialog showStyledDialog(String title, View body,
                                         String posText, final Runnable onPos,
                                         String negText, final Runnable onNeg) {
        final Context ctx = getContext;
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(16), dp(18), dp(14));
        box.setBackground(ModxTheme.dialogCardBg(ctx));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(ModxTheme.FG);
        t.setTypeface(fontBold);
        t.setTextSize(16f);
        t.setIncludeFontPadding(false);
        box.addView(t);

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        blp.setMargins(0, dp(12), 0, 0);
        box.addView(body, blp);

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.RIGHT);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        rlp.setMargins(0, dp(14), 0, 0);
        box.addView(row, rlp);

        final AlertDialog[] ref = new AlertDialog[1];

        if (negText != null) {
            Button neg = dialogButton(negText, false);
            neg.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ModxTheme.hapticTap(v);
                        if (onNeg != null) onNeg.run();
                        if (ref[0] != null) ref[0].dismiss();
                    }
                });
            row.addView(neg);
        }
        if (posText != null) {
            Button pos = dialogButton(posText, true);
            pos.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ModxTheme.hapticTap(v);
                        if (onPos != null) onPos.run();
                        if (ref[0] != null) ref[0].dismiss();
                    }
                });
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT);
            plp.setMargins(dp(8), 0, 0, 0);
            row.addView(pos, plp);
        }

        Context dialogCtx = (ctx instanceof Activity)
                ? ctx
                : new ContextThemeWrapper(ctx,
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP
                                ? android.R.style.Theme_Material_Dialog_Alert
                                : android.R.style.Theme_Holo_Dialog);
        AlertDialog.Builder builder = new AlertDialog.Builder(dialogCtx);
        builder.setView(box);
        final AlertDialog dialog = builder.create();
        ref[0] = dialog;
        activeDialogs.add(dialog);
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                activeDialogs.remove(dialog);
            }
        });
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            if (overlayRequired || !(ctx instanceof Activity)) {
                w.setType(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? 2038 : 2002);
            }
            w.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        }
        try {
            dialog.show();
            Window shownW = dialog.getWindow();
            if (shownW != null) {
                shownW.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            }
        } catch (Throwable ignored) {
            activeDialogs.remove(dialog);
        }
        return dialog;
    }

    private EditText makeEditText() {
        EditText e = new EditText(getContext);
        e.setTextColor(ModxTheme.FG);
        e.setHintTextColor(ModxTheme.SUBTLE);
        e.setTypeface(fontMedium);
        e.setTextSize(14f);
        e.setSingleLine(true);
        e.setBackground(ModxTheme.fieldBoxBg(getContext, COLOR_ACCENT, true));
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        return e;
    }

    // Shared keyboard behaviour for all input dialogs
    private void showInputDialog(String title, final EditText editText, final Runnable onOk) {
        editText.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    try {
                        InputMethodManager imm = (InputMethodManager) getContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            if (hasFocus) imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);
                            else imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                        }
                    } catch (Throwable ignored) { }
                }
            });
        editText.requestFocus();

        showStyledDialog(title, editText,
            "OK", new Runnable() {
                @Override
                public void run() {
                    onOk.run();
                    try {
                        InputMethodManager imm = (InputMethodManager) getContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                    } catch (Throwable ignored) { }
                }
            },
            "Cancel", new Runnable() {
                @Override
                public void run() {
                    try {
                        InputMethodManager imm = (InputMethodManager) getContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                    } catch (Throwable ignored) { }
                }
            });
    }

    // ================================================================
    // ColorPicker — visual color chart dialog (feature #108)
    // ================================================================
    private void ColorPicker(LinearLayout linLayout, final int featNum, final String featName, final String defaultHex) {
        final int[] PRESET_COLORS = ModxTheme.ESP_COLOR_PRESETS;
        final String[] COLOR_NAMES = {
            "ModX Emerald", "Magenta", "Cyan", "Red", "Green", "Sky Blue",
            "Yellow", "Orange", "Pink", "Purple", "Off White", "Obsidian",
            "Gold", "Azure", "Lime", "Coral",
            "Turquoise", "Mint", "Rose", "Indigo",
            "Teal", "Lemon", "Blush", "Silver"
        };

        final LinearLayout row = new LinearLayout(getContext);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setLayoutParams(rowLp(6, 4, 6, 4));
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        row.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                ModxTheme.withAlpha(ModxTheme.FG, 0x1A), ModxTheme.RADIUS_DP));
        addPressAnim(row);

        TextView labelTv = new TextView(getContext);
        labelTv.setText(featName);
        labelTv.setTextColor(ModxTheme.FG);
        labelTv.setTypeface(fontBold);
        labelTv.setTextSize(14f);
        labelTv.setIncludeFontPadding(false);
        labelTv.setSingleLine(true);
        labelTv.setMaxLines(1);
        labelTv.setEllipsize(TextUtils.TruncateAt.END);
        labelTv.setPadding(0, 0, dp(8), 0);
        labelTv.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

        final TextView hexView = new TextView(getContext);
        hexView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hexView.setTextSize(11f);
        hexView.setTextColor(ModxTheme.MUTED);
        hexView.setIncludeFontPadding(false);
        hexView.setSingleLine(true);
        hexView.setPadding(dp(7), dp(3), dp(7), dp(3));
        hexView.setBackground(ModxTheme.pillBadgeBg(getContext, ModxTheme.SURFACE, ModxTheme.LINE));
        LinearLayout.LayoutParams hxLp = new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT);
        hxLp.setMargins(0, 0, dp(8), 0);
        hexView.setLayoutParams(hxLp);

        final View dotView = new View(getContext);
        dotView.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));

        row.addView(labelTv);
        row.addView(hexView);
        row.addView(dotView);

        int defaultColor = ModxTheme.ACCENT;
        try { defaultColor = Color.parseColor(defaultHex); }
        catch (Exception ignored) { }
        final int defaultColorFinal = defaultColor;
        int savedColor = Preferences.readInitialColor(featName, featNum, defaultColorFinal);

        final ColorPickerHolder cpHolder = new ColorPickerHolder();
        cpHolder.featNum      = featNum;
        cpHolder.featName     = featName;
        cpHolder.row          = row;
        cpHolder.dotView      = dotView;
        cpHolder.hexView      = hexView;
        cpHolder.defaultColor = defaultColorFinal;
        cpHolder.currentColor = savedColor;
        mColorPickers.put(featNum, cpHolder);

        applyColorButton(cpHolder, savedColor);

        row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ModxTheme.hapticTap(view);
                    ScrollView scroll = new ScrollView(getContext);
                    LinearLayout grid = new LinearLayout(getContext);
                    grid.setOrientation(LinearLayout.VERTICAL);
                    grid.setPadding(dp(2), dp(2), dp(2), dp(2));

                    final AlertDialog[] dialogRef = new AlertDialog[1];

                    final int cols = 4;
                    for (int i = 0; i < PRESET_COLORS.length; i += cols) {
                        LinearLayout sRow = new LinearLayout(getContext);
                        sRow.setOrientation(LinearLayout.HORIZONTAL);
                        sRow.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

                        int added = 0;
                        for (int j = 0; j < cols && i + j < PRESET_COLORS.length; j++) {
                            final int color = PRESET_COLORS[i + j];
                            final String cname = COLOR_NAMES[i + j];

                            LinearLayout cell = new LinearLayout(getContext);
                            LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
                            cellLp.setMargins(dp(3), dp(4), dp(3), dp(4));
                            cell.setLayoutParams(cellLp);
                            cell.setOrientation(LinearLayout.VERTICAL);
                            cell.setGravity(Gravity.CENTER);
                            cell.setPadding(dp(4), dp(6), dp(4), dp(6));
                            cell.setBackground(ModxTheme.withInteractiveRipple(
                                    getContext,
                                    ModxTheme.roundRect(getContext, ModxTheme.SURFACE,
                                            (color == cpHolder.currentColor) ? COLOR_ACCENT : ModxTheme.LINE,
                                            (color == cpHolder.currentColor) ? 1.5f : 1f, ModxTheme.RADIUS_DP),
                                    ModxTheme.withAlpha(ModxTheme.FG, 0x1A), ModxTheme.RADIUS_DP));

                            View swatch = new View(getContext);
                            swatch.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
                            GradientDrawable sw = new GradientDrawable();
                            sw.setShape(GradientDrawable.OVAL);
                            sw.setColor(color);
                            sw.setStroke(dp(1), ModxTheme.LINE_STRONG);
                            swatch.setBackground(sw);

                            TextView label = new TextView(getContext);
                            label.setText(cname);
                            label.setTextColor(ModxTheme.MUTED);
                            label.setTypeface(fontRegular);
                            label.setTextSize(9.5f);
                            label.setGravity(Gravity.CENTER);
                            label.setMaxLines(1);
                            label.setEllipsize(TextUtils.TruncateAt.END);
                            LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
                            lblLp.setMargins(0, dp(4), 0, 0);
                            label.setLayoutParams(lblLp);

                            cell.addView(swatch);
                            cell.addView(label);
                            addPressAnim(cell);

                            cell.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v2) {
                                        ModxTheme.hapticTap(v2);
                                        onUserEditedWhileUndoPending();
                                        cpHolder.currentColor = color;
                                        applyColorButton(cpHolder, color);
                                        Preferences.changeFeatureColor(featName, featNum, color);
                                        showMenuToast(featName + ": " + cname);
                                        if (dialogRef[0] != null) dialogRef[0].dismiss();
                                    }
                                });

                            sRow.addView(cell);
                            added++;
                        }
                        for (int k = added; k < cols; k++) {
                            View empty = new View(getContext);
                            empty.setLayoutParams(new LinearLayout.LayoutParams(0, dp(42), 1f));
                            sRow.addView(empty);
                        }
                        grid.addView(sRow);
                    }

                    scroll.addView(grid);
                    dialogRef[0] = showStyledDialog("Pick ESP Color", scroll, null, null, "Cancel", null);
                }
            });

        linLayout.addView(row);
    }

    private void applyColorPickerMetrics(ModxTheme.MenuScaleTokens tokens) {
        if (tokens == null) return;
        boolean mini = (tokens.sizeClass == ModxTheme.SizeClass.MINI);
        int dotSize = mini ? dp(16) : dp(20);
        for (ColorPickerHolder cp : mColorPickers.values()) {
            if (cp == null) continue;
            if (cp.hexView != null) {
                cp.hexView.setVisibility(mini ? View.GONE : View.VISIBLE);
            }
            if (cp.dotView != null) {
                ViewGroup.LayoutParams dlp = cp.dotView.getLayoutParams();
                if (dlp != null && (dlp.width != dotSize || dlp.height != dotSize)) {
                    dlp.width = dotSize;
                    dlp.height = dotSize;
                    cp.dotView.setLayoutParams(dlp);
                }
            }
        }
    }

    private void applyColorButton(ColorPickerHolder holder, int color) {
        if (holder == null) return;
        if (holder.dotView != null) {
            GradientDrawable sw = new GradientDrawable();
            sw.setShape(GradientDrawable.OVAL);
            sw.setColor(0xFF000000 | color);
            sw.setStroke(Math.max(1, dp(1)), ModxTheme.LINE_STRONG);
            holder.dotView.setBackground(sw);
        }
        if (holder.hexView != null) {
            holder.hexView.setText(hex(color));
        }
    }

    private void featureList(String[] listFT, LinearLayout linearLayout) {
        int featNum, subFeat = 0;
        LinearLayout llBak = linearLayout;
        for (int i = 0; i < listFT.length; i++) {
            boolean switchedOn = false;
            String feature = listFT[i];
            if (feature.contains("_True")) { switchedOn = true; feature = feature.replaceFirst("_True", ""); }
            linearLayout = llBak;
            if (feature.contains("CollapseAdd_")) { linearLayout = mCollapse; feature = feature.replaceFirst("CollapseAdd_", ""); }
            String[] str = feature.split("_");
            if (TextUtils.isDigitsOnly(str[0]) || str[0].matches("-[0-9]*")) { featNum = Integer.parseInt(str[0]); feature = feature.replaceFirst(str[0] + "_", ""); subFeat++; } else { featNum = i - subFeat; }
            String[] strSplit = feature.split("_");
            switch (strSplit[0]) {
                case "Toggle": Switch(linearLayout, featNum, strSplit[1], switchedOn); break;
                case "SeekBar": SeekBar(linearLayout, featNum, strSplit[1],
                        Integer.parseInt(strSplit[2]),
                        Integer.parseInt(strSplit[3]),
                        strSplit.length > 4 ? Integer.parseInt(strSplit[4]) : Integer.parseInt(strSplit[2])); break;
                case "Button": Button(linearLayout, featNum, strSplit[1]); break;
                case "ButtonOnOff": ButtonOnOff(linearLayout, featNum, strSplit[1], switchedOn); break;
                case "Spinner": Spinner(linearLayout, featNum, strSplit[1], strSplit[2]); break;
                case "InputText": InputText(linearLayout, featNum, strSplit[1]); break;
                case "InputValue": if (strSplit.length == 3) InputNum(linearLayout, featNum, strSplit[2], Integer.parseInt(strSplit[1])); if (strSplit.length == 2) InputNum(linearLayout, featNum, strSplit[1], 0); break;
                case "InputLValue": if (strSplit.length == 3) InputLNum(linearLayout, featNum, strSplit[2], Long.parseLong(strSplit[1])); if (strSplit.length == 2) InputLNum(linearLayout, featNum, strSplit[1], 0); break;
                case "CheckBox": CheckBox(linearLayout, featNum, strSplit[1], switchedOn); break;
                case "RadioButton": RadioButton(linearLayout, featNum, strSplit[1], strSplit[2]); break;
                case "Collapse": Collapse(linearLayout, strSplit[1], switchedOn); subFeat++; break;
                case "ButtonLink": subFeat++; ButtonLink(linearLayout, strSplit[1], strSplit[2]); break;
                case "Category": subFeat++; Category(linearLayout, strSplit[1]);  break;
                case "RichTextView": subFeat++; TextView(linearLayout, strSplit[1]);  break;
                case "SmallTextView": subFeat++; TextView(linearLayout, featNum, strSplit[1], true); break;
                case "RichWebView": subFeat++; WebTextView(linearLayout, strSplit[1]); break;
                case "ColorPicker": subFeat++; ColorPicker(linearLayout, featNum, strSplit[1], strSplit.length > 2 ? strSplit[2] : ModxTheme.hex6(ModxTheme.ACCENT)); break;
            }
        }
    }


    private void Switch(LinearLayout linLayout, final int featNum, final String featName, boolean swiOn) {
        final String inlineNote = (featNum == 131 && !TextUtils.isEmpty(mPendingWallHackNote))
                ? mPendingWallHackNote : null;
        if (inlineNote != null) {
            mPendingWallHackNote = null;
        }
        final boolean hasDetail = (inlineNote != null);

        final LinearLayout card = new LinearLayout(getContext);
        card.setOrientation(hasDetail ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        if (!hasDetail) {
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setMinimumHeight(dp(48));
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
        }
        card.setLayoutParams(rowLp(6, 4, 6, 4));

        boolean initial = Preferences.readInitialBool(featName, featNum, swiOn);
        int initStroke = initial ? ModxTheme.accentLine(ToggleON) : ModxTheme.LINE;
        final GradientDrawable rowBg = ModxTheme.roundRect(
                getContext,
                ModxTheme.CARD,
                initStroke,
                1f,
                ModxTheme.RADIUS_DP);
        final GradientDrawable pressedBg = ModxTheme.roundRect(
                getContext,
                ModxTheme.CARD_HOVER,
                initStroke,
                1f,
                ModxTheme.RADIUS_DP);
        if (hasDetail) {
            card.setBackground(rowBg);
        } else {
            card.setBackground(ModxTheme.withInteractiveRipple(
                    getContext,
                    ModxTheme.cardToggleRowBg(getContext, rowBg, pressedBg),
                    ModxTheme.withAlpha(COLOR_ACCENT, 0x1F),
                    ModxTheme.RADIUS_DP));
        }

        final LinearLayout topRow;
        if (hasDetail) {
            topRow = new LinearLayout(getContext);
            topRow.setTag("first_card_safe_target");
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);
            topRow.setMinimumHeight(dp(48));
            topRow.setPadding(dp(12), dp(12), dp(12), dp(12));
            topRow.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
            topRow.setBackground(ModxTheme.withInteractiveRipple(
                    getContext,
                    ModxTheme.transparentPressedCardBg(getContext),
                    ModxTheme.withAlpha(COLOR_ACCENT, 0x1F),
                    ModxTheme.RADIUS_DP));
        } else {
            topRow = card;
        }

        final boolean isSavePref = (featNum == -1);
        LinearLayout textCol = new LinearLayout(getContext);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, dp(8), 0);

        TextView label = new TextView(getContext);
        label.setText(featName);
        label.setTextColor(ModxTheme.FG);
        label.setTypeface(fontBold);
        label.setTextSize(14f);
        label.setSingleLine(true);
        label.setMaxLines(1);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setIncludeFontPadding(false);
        textCol.addView(label);

        if (isSavePref) {
            TextView sub = new TextView(getContext);
            sub.setText("Keep settings on restart");
            sub.setTextColor(ModxTheme.MUTED);
            sub.setTypeface(fontRegular);
            sub.setTextSize(12f);
            sub.setSingleLine(true);
            sub.setMaxLines(1);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            sub.setIncludeFontPadding(false);
            sub.setPadding(0, dp(2), 0, 0);
            textCol.addView(sub);
        }

        final ToggleView toggle = new ToggleView(getContext, COLOR_ACCENT, COLOR_ACCENT_3, COLOR_TRACK);
        toggle.setChecked(initial, false);
        if (featNum == 710) {
            setTeleportPadVisible(initial);
        }

        final ToggleHolder holder = new ToggleHolder();
        holder.featNum    = featNum;
        holder.featName   = featName;
        holder.toggle     = toggle;
        holder.rowBg      = rowBg;
        holder.pressedBg  = pressedBg;
        holder.state      = new boolean[]{ initial };
        holder.defaultVal = swiOn;
        mToggles.put(featNum, holder);

        toggle.setListener(new ToggleView.Listener() {
            @Override
            public void onChanged(boolean bool) {
                holder.state[0] = bool;
                int targetStroke = bool ? ModxTheme.accentLine(ToggleON) : ModxTheme.LINE;
                animateStroke(rowBg,
                        bool ? ModxTheme.LINE : ModxTheme.accentLine(ToggleON),
                        targetStroke);
                pressedBg.setStroke(Math.max(1, dp(1)), targetStroke);

                if (!isProgrammaticUpdate()) {
                    onUserEditedWhileUndoPending();
                    Preferences.changeFeatureBool(featName, featNum, bool);
                }

                if (featNum == 710) {
                    setTeleportPadVisible(bool);
                }
            }
        });

        topRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                toggle.toggle();
            }
        });
        addPressAnim(topRow);

        topRow.addView(textCol);
        if (hasDetail) {
            final FrameLayout infoBtn = new FrameLayout(getContext);
            mDragIgnoredViews.put(infoBtn, Boolean.TRUE);
            LinearLayout.LayoutParams iBtnLp = new LinearLayout.LayoutParams(dp(26), dp(26));
            iBtnLp.setMargins(0, 0, dp(8), 0);
            infoBtn.setLayoutParams(iBtnLp);
            infoBtn.setClickable(true);
            infoBtn.setFocusable(true);
            infoBtn.setContentDescription(featName + " details");
            infoBtn.setBackground(ModxTheme.withInteractiveRipple(
                    getContext,
                    ModxTheme.roundRect(getContext, ModxTheme.badgeBg(ModxTheme.INFO), ModxTheme.badgeBorder(ModxTheme.INFO), 1f, ModxTheme.RADIUS_DP),
                    ModxTheme.withAlpha(ModxTheme.INFO, 0x26),
                    ModxTheme.RADIUS_DP));

            ImageView infoIv = new ImageView(getContext);
            infoIv.setImageDrawable(ModxIcons.info(ModxTheme.INFO, dp(14)));
            infoIv.setLayoutParams(new FrameLayout.LayoutParams(dp(14), dp(14), Gravity.CENTER));
            infoBtn.addView(infoIv);

            final LinearLayout detailWrap = new LinearLayout(getContext);
            mDragIgnoredViews.put(detailWrap, Boolean.TRUE);
            detailWrap.setOrientation(LinearLayout.VERTICAL);
            detailWrap.setVisibility(View.GONE);
            detailWrap.setPadding(dp(12), 0, dp(12), dp(12));

            View div = new View(getContext);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(MATCH_PARENT, Math.max(1, dp(1)));
            dLp.setMargins(0, 0, 0, dp(8));
            div.setLayoutParams(dLp);
            div.setBackgroundColor(ModxTheme.HAIRLINE);
            detailWrap.addView(div);
            addBulletLine(detailWrap, inlineNote, ModxTheme.INFO);

            infoBtn.setOnClickListener(new View.OnClickListener() {
                boolean open = false;
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    open = !open;
                    animateSection(detailWrap, open);
                }
            });

            topRow.addView(infoBtn);
            topRow.addView(toggle);
            card.addView(topRow);
            card.addView(detailWrap);
        } else {
            topRow.addView(toggle);
        }
        linLayout.addView(card);
    }

    private static String formatSeekBarChipText(int featNum, int internalVal) {
        if (featNum == 103) return String.valueOf(internalVal + 30);
        if (featNum == 162) return internalVal + "%";
        return String.valueOf(internalVal);
    }

    private static String getSeekBarSubtitle(int featNum) {
        if (featNum == 162) return "Scale 0.5x\u20132.0x (visual size, default 100%)";
        return null;
    }

    private void SeekBar(LinearLayout linLayout, final int featNum, final String featName, final int min, final int max) {
        SeekBar(linLayout, featNum, featName, min, max, min);
    }

    private void SeekBar(LinearLayout linLayout, final int featNum, final String featName, final int min, final int max, final int rawDefaultVal) {
        final int defaultVal = Math.max(min, Math.min(max, rawDefaultVal));

        int startVal = Preferences.readInitialInt(featName, featNum, defaultVal);
        if (startVal < min) startVal = min;
        if (startVal > max) startVal = max;

        LinearLayout card = new LinearLayout(getContext);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipChildren(false);
        card.setClipToPadding(false);
        card.setLayoutParams(rowLp(6, 4, 6, 4));
        card.setBackground(ModxTheme.cardSurface(getContext, ModxTheme.LINE));
        card.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout head = new LinearLayout(getContext);
        head.setTag("first_card_safe_target");
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setClipChildren(false);
        head.setClipToPadding(false);

        LinearLayout labelCol = new LinearLayout(getContext);
        labelCol.setOrientation(LinearLayout.VERTICAL);
        labelCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
        labelCol.setPadding(0, 0, dp(8), 0);

        TextView label = new TextView(getContext);
        label.setText(featName);
        label.setTextColor(ModxTheme.FG);
        label.setTypeface(fontBold);
        label.setTextSize(14f);
        label.setSingleLine(true);
        label.setMaxLines(1);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setIncludeFontPadding(false);
        labelCol.addView(label);

        String subtitleText = getSeekBarSubtitle(featNum);
        if (!TextUtils.isEmpty(subtitleText)) {
            TextView sub = new TextView(getContext);
            sub.setText(subtitleText);
            sub.setTextColor(ModxTheme.MUTED);
            sub.setTypeface(fontRegular);
            sub.setTextSize(12f);
            sub.setSingleLine(true);
            sub.setMaxLines(1);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            sub.setIncludeFontPadding(false);
            sub.setPadding(0, dp(2), 0, 0);
            labelCol.addView(sub);
        }

        final TextView chip = new TextView(getContext);
        mDragIgnoredViews.put(chip, Boolean.TRUE);
        chip.setTag("no_scale");
        chip.setLayoutParams(new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));
        chip.setText(formatSeekBarChipText(featNum, startVal));
        chip.setTextColor(COLOR_ACCENT);
        chip.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        chip.setTextSize(11.5f);
        chip.setGravity(Gravity.CENTER);
        chip.setIncludeFontPadding(false);
        chip.setMinHeight(dp(26));
        chip.setPadding(dp(9), dp(3), dp(9), dp(3));
        chip.setBackground(ModxTheme.pillBadgeBg(
                getContext, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT)));

        head.addView(labelCol);
        head.addView(chip);

        final SeekBar seekBar = new SeekBar(getContext);
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        sbLp.setMargins(0, dp(8), 0, 0);
        seekBar.setLayoutParams(sbLp);
        seekBar.setPadding(dp(8), dp(2), dp(8), dp(2));
        seekBar.setMinimumHeight(dp(26));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            seekBar.setMinHeight(dp(26));
            seekBar.setMaxHeight(dp(28));
        }

        seekBar.setMax(max);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) seekBar.setMin(min);
        SeekTrackDrawable trackDrawable = new SeekTrackDrawable(
                dpf(4f), COLOR_SLIDER_TRACK, COLOR_ACCENT, COLOR_ACCENT_3);
        seekBar.setProgressDrawable(trackDrawable);

        GradientDrawable thumbCore = makeSeekThumbDrawable();
        seekBar.setThumb(thumbCore);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) seekBar.setSplitTrack(false);
        seekBar.setProgress(startVal);

        final boolean[] isDraggingSeekBar = new boolean[]{ false };
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onStartTrackingTouch(SeekBar s) {
                    isDraggingSeekBar[0] = true;
                }
                @Override
                public void onStopTrackingTouch(SeekBar s) {
                    isDraggingSeekBar[0] = false;
                    if (Preferences.isSaveEnabled()) {
                        Preferences.flush("seekbar_stop");
                    }
                }
                @Override
                public void onProgressChanged(SeekBar s, int i, boolean z) {
                    int val = i < min ? min : i;
                    if (val != i) {
                        seekBar.setProgress(val);
                        return;
                    }
                    chip.setText(formatSeekBarChipText(featNum, val));
                    if (z) {
                        ModxTheme.hapticTick(s);
                    }
                    if (!isProgrammaticUpdate()) {
                        onUserEditedWhileUndoPending();
                        if (z && isDraggingSeekBar[0]) {
                            Preferences.changeFeatureIntDeferred(featName, featNum, val);
                        } else {
                            Preferences.changeFeatureInt(featName, featNum, val);
                        }
                    }
                }
            });

        chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    final int dMin = (featNum == 103) ? (min + 30) : min;
                    final int dMax = (featNum == 103) ? (max + 30) : max;
                    final EditText editText = makeEditText();
                    editText.setHint(dMin + " .. " + dMax);
                    editText.setInputType(InputType.TYPE_CLASS_NUMBER);
                    editText.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
                    String digitsOnly = chip.getText() != null
                            ? chip.getText().toString().replaceAll("[^0-9]", "") : "";
                    editText.setText(digitsOnly);
                    editText.setSelection(editText.getText().length());
                    showInputDialog(featName, editText, new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String raw = editText.getText().toString().trim();
                                    if (raw.isEmpty()) return;
                                    int entered = Integer.parseInt(raw);
                                    int internal = (featNum == 103) ? (entered - 30) : entered;
                                    if (internal < min) internal = min;
                                    if (internal > max) internal = max;
                                    onUserEditedWhileUndoPending();
                                    setSeekBarValue(featNum, internal, false);
                                } catch (NumberFormatException ignored) { }
                            }
                        });
                }
            });

        chip.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    ModxTheme.hapticTap(v);
                    onUserEditedWhileUndoPending();
                    setSeekBarValue(featNum, defaultVal, false);
                    showMenuToast("Reset " + featName + " to default");
                    return true;
                }
            });

        SeekBarHolder sbHolder = new SeekBarHolder();
        sbHolder.featNum       = featNum;
        sbHolder.featName      = featName;
        sbHolder.seekBar       = seekBar;
        sbHolder.chip          = chip;
        sbHolder.trackDrawable = trackDrawable;
        sbHolder.thumbCore     = thumbCore;
        sbHolder.min           = min;
        sbHolder.max           = max;
        sbHolder.defaultVal    = defaultVal;
        mSeekBars.put(featNum, sbHolder);

        card.addView(head);
        card.addView(seekBar);
        linLayout.addView(card);
    }

    private GradientDrawable makeSeekThumbDrawable() {
        GradientDrawable core = new GradientDrawable();
        core.setShape(GradientDrawable.OVAL);
        core.setColor(ModxTheme.FG);
        core.setStroke(Math.max(2, dp(2)), COLOR_ACCENT);
        int sz = dp(16);
        core.setSize(sz, sz);
        return core;
    }

    private void Button(LinearLayout linLayout, final int featNum, final String featName) {
        final Button button = new Button(getContext);
        button.setMinHeight(dp(44));
        button.setMinimumHeight(dp(44));
        button.setLayoutParams(rowLp(6, 4, 6, 4));
        button.setAllCaps(false);
        button.setText(Html.fromHtml(featName));
        button.setTypeface(fontBold);
        button.setTextSize(14f);
        button.setIncludeFontPadding(false);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setSingleLine(true);
        button.setMaxLines(1);
        button.setEllipsize(TextUtils.TruncateAt.END);

        if (featNum == -6) {
            button.setTextColor(ModxTheme.FG);
            button.setBackground(ModxTheme.secondaryButtonBg(getContext));
        } else {
            button.setTextColor(ModxTheme.onAccent(COLOR_ACCENT));
            button.setBackground(ModxTheme.primaryButtonBg(getContext, COLOR_ACCENT));
        }

        flatten(button);
        addPressAnim(button);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                if (featNum == 997) {
                    selectTabByName("Camera");
                    return;
                }
                switch (featNum) {
                    case -6:
                        if (categoryNames.size() > 0 && selectTabByName(categoryNames.get(0))) {
                            return;
                        }
                        collapseMenu(ICON_ALPHA);
                        return;
                    case -100:
                        stopChecking = true;
                        break;
                }
                onUserEditedWhileUndoPending();
                Preferences.triggerActionButton(featName, featNum);
            }
        });
        linLayout.addView(button);
    }

    private LinearLayout makeMenuColorButton(final int color, final String label, final int featNum) {
        if (featNum == -28) {
            final LinearLayout ghostBtn = new LinearLayout(getContext);
            ghostBtn.setOrientation(LinearLayout.HORIZONTAL);
            ghostBtn.setGravity(Gravity.CENTER);
            ghostBtn.setMinimumHeight(dp(44));
            ghostBtn.setLayoutParams(rowLp(6, 4, 6, 4));
            ghostBtn.setPadding(dp(12), dp(12), dp(12), dp(12));
            ghostBtn.setClickable(true);
            ghostBtn.setFocusable(true);
            ghostBtn.setBackground(ModxTheme.ghostButtonBg(getContext));

            ImageView icon = new ImageView(getContext);
            icon.setImageDrawable(ModxIcons.refreshCw(ModxTheme.MUTED, dp(16)));
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(16), dp(16));
            iLp.setMargins(0, 0, dp(8), 0);
            icon.setLayoutParams(iLp);

            TextView labelTv = new TextView(getContext);
            labelTv.setText(label);
            labelTv.setTextColor(ModxTheme.FG);
            labelTv.setTypeface(fontBold);
            labelTv.setTextSize(14f);
            labelTv.setIncludeFontPadding(false);
            labelTv.setSingleLine(true);
            labelTv.setMaxLines(1);
            labelTv.setEllipsize(TextUtils.TruncateAt.END);

            ghostBtn.addView(icon);
            ghostBtn.addView(labelTv);
            addPressAnim(ghostBtn);
            ghostBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    resetMenuColorToDefaultInPlace();
                }
            });
            return ghostBtn;
        }

        final LinearLayout row = new LinearLayout(getContext);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setLayoutParams(rowLp(6, 4, 6, 4));
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1F), ModxTheme.RADIUS_DP));

        LinearLayout textCol = new LinearLayout(getContext);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, dp(8), 0);

        TextView labelTv = new TextView(getContext);
        labelTv.setText(label);
        labelTv.setTextColor(ModxTheme.FG);
        labelTv.setTypeface(fontBold);
        labelTv.setTextSize(14f);
        labelTv.setIncludeFontPadding(false);
        labelTv.setSingleLine(true);
        labelTv.setMaxLines(1);
        labelTv.setEllipsize(TextUtils.TruncateAt.END);

        TextView hexTv = new TextView(getContext);
        hexTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hexTv.setTextSize(12f);
        hexTv.setTextColor(ModxTheme.MUTED);
        hexTv.setIncludeFontPadding(false);
        hexTv.setSingleLine(true);
        hexTv.setMaxLines(1);
        hexTv.setEllipsize(TextUtils.TruncateAt.END);
        hexTv.setPadding(0, dp(2), 0, 0);

        textCol.addView(labelTv);
        textCol.addView(hexTv);

        View dot = new View(getContext);
        dot.setLayoutParams(new LinearLayout.LayoutParams(dp(26), dp(26)));

        row.addView(textCol);
        row.addView(dot);

        applyMenuColorRowStyle(dot, hexTv, color);
        if (featNum == -29) {
            mMenuColorRow = row;
            mMenuColorDot = dot;
            mMenuColorHex = hexTv;
        }

        addPressAnim(row);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                if (featNum == -29) {
                    showMenuColorPickerDialog();
                }
            }
        });
        return row;
    }

    private void applyMenuColorRowStyle(View dot, TextView hexTv, int color) {
        if (dot != null) {
            GradientDrawable sw = new GradientDrawable();
            sw.setShape(GradientDrawable.OVAL);
            sw.setColor(0xFF000000 | color);
            sw.setStroke(Math.max(1, Math.round(dpf(1.5f))), ModxTheme.LINE_STRONG);
            dot.setBackground(sw);
        }
        if (hexTv != null) {
            hexTv.setText(hex(color));
        }
    }

    private LinearLayout makeResetSizeButton() {
        LinearLayout row = new LinearLayout(getContext);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setLayoutParams(rowLp(6, 4, 6, 4));
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1F), ModxTheme.RADIUS_DP));

        LinearLayout textCol = new LinearLayout(getContext);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, dp(8), 0);

        TextView labelTv = new TextView(getContext);
        labelTv.setText("Reset size");
        labelTv.setTextColor(ModxTheme.FG);
        labelTv.setTypeface(fontBold);
        labelTv.setTextSize(14f);
        labelTv.setIncludeFontPadding(false);
        labelTv.setSingleLine(true);
        labelTv.setMaxLines(1);
        labelTv.setEllipsize(TextUtils.TruncateAt.END);

        TextView subTv = new TextView(getContext);
        subTv.setText("Default width & height");
        subTv.setTextColor(ModxTheme.MUTED);
        subTv.setTypeface(fontRegular);
        subTv.setTextSize(12f);
        subTv.setIncludeFontPadding(false);
        subTv.setSingleLine(true);
        subTv.setMaxLines(1);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        subTv.setPadding(0, dp(2), 0, 0);

        textCol.addView(labelTv);
        textCol.addView(subTv);

        ImageView icon = new ImageView(getContext);
        icon.setImageDrawable(ModxIcons.refreshCw(COLOR_ACCENT, dp(18)));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));
        mResetSizeIcon = icon;

        row.addView(textCol);
        row.addView(icon);

        addPressAnim(row);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                resetWindowSizeToDefault();
                showMenuToast("Window size reset");
            }
        });
        return row;
    }

    private void ButtonLink(LinearLayout linLayout, final String featName, final String url) {
        final Button button = new Button(getContext);
        button.setMinHeight(dp(44));
        button.setMinimumHeight(dp(44));
        button.setLayoutParams(rowLp(6, 4, 6, 4));
        button.setAllCaps(false);
        button.setTextColor(COLOR_ACCENT);
        button.setText(featName);
        button.setTypeface(fontBold);
        button.setTextSize(14f);
        button.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        button.setIncludeFontPadding(false);
        button.setSingleLine(true);
        button.setMaxLines(1);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setBackground(ModxTheme.withInteractiveRipple(
                getContext,
                ModxTheme.pillBadgeBg(getContext, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT)),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x24),
                ModxTheme.RADIUS_DP));
        button.setCompoundDrawablesWithIntrinsicBounds(
                null, null, ModxIcons.externalLink(COLOR_ACCENT, dp(15)), null);
        button.setCompoundDrawablePadding(dp(8));
        flatten(button);
        addPressAnim(button);
        button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    intent.setData(Uri.parse(url));
                    getContext.startActivity(intent);
                }
            });
        mLinkButtons.add(button);
        linLayout.addView(button);
    }

    private void applyOnOffStyle(Button button, String name, boolean on) {
        if (on) {
            button.setBackground(ModxTheme.withInteractiveRipple(
                    getContext,
                    ModxTheme.roundRect(getContext, ModxTheme.accentSoft(ToggleON), ModxTheme.accentLine(ToggleON), 1f, ModxTheme.RADIUS_DP),
                    ModxTheme.withAlpha(ToggleON, 0x24), ModxTheme.RADIUS_DP));
            button.setText(Html.fromHtml(name + "  <font color='" + hex(ToggleON) + "'><b>ON</b></font>"));
        } else {
            button.setBackground(ModxTheme.withInteractiveRipple(
                    getContext,
                    ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                    ModxTheme.withAlpha(ModxTheme.FG, 0x1A), ModxTheme.RADIUS_DP));
            button.setText(Html.fromHtml(name + "  <font color='" + hex(ModxTheme.SUBTLE) + "'><b>OFF</b></font>"));
        }
    }

    private String modeSummaryFor(int featNum) {
        if (featNum == MODE_SIMPLE) return "Auto Revive \u00B7 Coins \u2026";
        if (featNum == MODE_MAX)    return "Simple + God Mode \u2026";
        if (featNum == MODE_ULTRA)  return "Max + Chams \u2026";
        return "";
    }

    private int estimateModeRowInnerWidthPx(ModeButtonHolder h, ModxTheme.MenuScaleTokens tokens) {
        int extraTitlePad = (h != null && h.titleRow != null)
                ? (h.titleRow.getPaddingLeft() + h.titleRow.getPaddingRight()) : 0;
        if (h != null && h.row != null && h.row.getWidth() > 0) {
            return Math.max(0, h.row.getWidth() - h.row.getPaddingLeft() - h.row.getPaddingRight() - extraTitlePad);
        }
        int menuW = (menuFrame != null && menuFrame.getWidth() > 0) ? menuFrame.getWidth() : dp(MENU_WIDTH);
        int sideW = effectiveSidebarWidthPx(tokens);
        int padH = (tokens != null) ? tokens.modeCardPadHPx : dp(12);
        return Math.max(dp(90), menuW - sideW - dp(24) - padH * 2 - extraTitlePad);
    }

    private void fitModeTitle(ModeButtonHolder h, ModxTheme.MenuScaleTokens tokens) {
        if (h == null || h.titleView == null || tokens == null) return;
        int minSpInt = Math.max(10, Math.round(tokens.modeTitleMinSp));
        int maxSpInt = Math.max(minSpInt + 1, Math.round(tokens.modeTitleMaxSp));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                h.titleView.setAutoSizeTextTypeUniformWithConfiguration(
                        minSpInt, maxSpInt, 1, TypedValue.COMPLEX_UNIT_SP);
            } catch (IllegalArgumentException ignored) {
                h.titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.modeTitleMaxSp);
            }
            return;
        }
        // Pre-O fallback: measure width against single-line available title space
        int innerW = estimateModeRowInnerWidthPx(h, tokens);
        int checkReserve = tokens.modeCheckSizePx + dp(8);
        int badgeReserve = (h.badgeView != null && h.badgeView.getVisibility() == View.VISIBLE)
                ? dp(54) : 0;
        int availW = Math.max(dp(64), innerW - checkReserve - badgeReserve);
        CharSequence cs = h.titleView.getText();
        String text = (cs != null) ? cs.toString() : "";
        float chosenSp = tokens.modeTitleMaxSp;
        if (text.length() > 0) {
            android.text.TextPaint tp = new android.text.TextPaint(h.titleView.getPaint());
            float dens = safeDisplayMetrics(getContext).scaledDensity;
            if (dens <= 0f) dens = safeDisplayMetrics(getContext).density;
            for (float sp = tokens.modeTitleMaxSp; sp >= tokens.modeTitleMinSp; sp -= 0.5f) {
                tp.setTextSize(sp * dens);
                if (tp.measureText(text) <= availW) {
                    chosenSp = sp;
                    break;
                }
                chosenSp = tokens.modeTitleMinSp;
            }
        }
        h.titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, chosenSp);
    }

    private void updateModeBadgeFit(ModeButtonHolder h, ModxTheme.MenuScaleTokens tokens) {
        if (h == null || h.badgeView == null) return;
        boolean on = h.state != null && h.state[0];
        if (!on || tokens == null || !tokens.modeAllowActiveTag) {
            h.badgeView.setVisibility(View.GONE);
            return;
        }
        int innerW = estimateModeRowInnerWidthPx(h, tokens);
        int textColW = innerW - tokens.modeCheckSizePx - dp(8);
        android.text.TextPaint badgePaint = new android.text.TextPaint(h.badgeView.getPaint());
        int badgeW = Math.round(badgePaint.measureText("Active")) + dp(14) + dp(8);
        int availForTitle = textColW - badgeW;
        if (availForTitle <= dp(60)) {
            h.badgeView.setVisibility(View.GONE);
            return;
        }
        CharSequence cs = (h.titleView != null) ? h.titleView.getText() : null;
        String title = (cs != null) ? cs.toString() : "";
        android.text.TextPaint titlePaint = new android.text.TextPaint(h.titleView.getPaint());
        float dens = safeDisplayMetrics(getContext).scaledDensity;
        if (dens <= 0f) dens = safeDisplayMetrics(getContext).density;
        titlePaint.setTextSize(tokens.modeTitleMinSp * dens);
        if (titlePaint.measureText(title) > availForTitle) {
            h.badgeView.setVisibility(View.GONE);
            return;
        }
        h.badgeView.setVisibility(View.VISIBLE);
        h.badgeView.setText("Active");
        h.badgeView.setTextColor(ModxTheme.onAccent(COLOR_ACCENT));
        h.badgeView.setBackground(ModxTheme.pillBadgeBg(getContext, COLOR_ACCENT, COLOR_ACCENT));
    }

    private void applyModeCardsMetrics(ModxTheme.MenuScaleTokens tokens) {
        if (tokens == null) return;
        for (ModeButtonHolder h : mModeButtons.values()) {
            if (h == null || h.row == null) continue;
            h.row.setMinimumHeight(tokens.modeCardMinHeightPx);
            h.row.setPadding(tokens.modeCardPadHPx, tokens.modeCardPadVPx,
                    tokens.modeCardPadHPx, tokens.modeCardPadVPx);
            if (h.checkCircle != null) {
                ViewGroup.LayoutParams clp = h.checkCircle.getLayoutParams();
                if (clp != null) {
                    clp.width = tokens.modeCheckSizePx;
                    clp.height = tokens.modeCheckSizePx;
                    h.checkCircle.setLayoutParams(clp);
                }
            }
            if (h.checkGlyph != null) {
                ViewGroup.LayoutParams glp = h.checkGlyph.getLayoutParams();
                if (glp != null) {
                    glp.width = tokens.modeCheckIconPx;
                    glp.height = tokens.modeCheckIconPx;
                    h.checkGlyph.setLayoutParams(glp);
                }
            }
            if (h.summaryView != null) {
                h.summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.modeDescSp);
            }
            applyModeCardStyle(h, h.state != null && h.state[0]);
        }
    }

    private void applyModeCardStyle(ModeButtonHolder h, boolean on) {
        if (h == null || h.row == null) return;
        ModxTheme.MenuScaleTokens tokens = ensureScaleTokens();
        if (on) {
            Drawable bg = ModxTheme.roundRect(
                    getContext, ModxTheme.accentSoft(COLOR_ACCENT),
                    ModxTheme.accentLine(COLOR_ACCENT), 1.5f, ModxTheme.RADIUS_DP);
            h.row.setBackground(ModxTheme.withInteractiveRipple(
                    getContext, bg, ModxTheme.withAlpha(COLOR_ACCENT, 0x24), ModxTheme.RADIUS_DP));
        } else {
            h.row.setBackground(ModxTheme.withInteractiveRipple(
                    getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                    ModxTheme.withAlpha(ModxTheme.FG, 0x1A), ModxTheme.RADIUS_DP));
        }
        if (h.checkCircle != null) {
            GradientDrawable circleBg = new GradientDrawable();
            circleBg.setShape(GradientDrawable.OVAL);
            if (on) {
                circleBg.setColor(COLOR_ACCENT);
                circleBg.setStroke(0, Color.TRANSPARENT);
            } else {
                circleBg.setColor(Color.TRANSPARENT);
                circleBg.setStroke(Math.max(1, Math.round(dpf(1.5f))), ModxTheme.MUTED);
            }
            h.checkCircle.setBackground(circleBg);
        }
        if (h.checkGlyph != null) {
            if (on) {
                h.checkGlyph.setVisibility(View.VISIBLE);
                h.checkGlyph.setImageDrawable(
                        ModxIcons.check(ModxTheme.onAccent(COLOR_ACCENT), tokens.modeCheckIconPx));
            } else {
                h.checkGlyph.setVisibility(View.GONE);
            }
        }
        if (h.titleView != null) {
            h.titleView.setTextColor(ModxTheme.FG);
        }
        if (h.summaryView != null) {
            h.summaryView.setTextColor(ModxTheme.MUTED);
        }
        updateModeBadgeFit(h, tokens);
        fitModeTitle(h, tokens);
    }

    private void ButtonOnOff(LinearLayout linLayout, final int featNum, String featName, final boolean switchedOn) {
        final String finalfeatName = featName.replace("OnOff_", "");
        final boolean isMode = (featNum == MODE_SIMPLE || featNum == MODE_MAX || featNum == MODE_ULTRA);
        final boolean isResetAll = (featNum == MODE_RESET);

        if (isMode) {
            ModxTheme.MenuScaleTokens tokens = ensureScaleTokens();
            final LinearLayout row = new LinearLayout(getContext);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(tokens.modeCardMinHeightPx);
            row.setLayoutParams(rowLp(6, 4, 6, 4));
            row.setPadding(tokens.modeCardPadHPx, tokens.modeCardPadVPx,
                    tokens.modeCardPadHPx, tokens.modeCardPadVPx);
            row.setClickable(true);
            row.setFocusable(true);
            addPressAnim(row);

            FrameLayout checkCircle = new FrameLayout(getContext);
            LinearLayout.LayoutParams ccLp = new LinearLayout.LayoutParams(
                    tokens.modeCheckSizePx, tokens.modeCheckSizePx);
            ccLp.setMargins(0, 0, dp(8), 0);
            checkCircle.setLayoutParams(ccLp);

            ImageView checkGlyph = new ImageView(getContext);
            checkGlyph.setScaleType(ImageView.ScaleType.FIT_CENTER);
            checkGlyph.setLayoutParams(new FrameLayout.LayoutParams(
                    tokens.modeCheckIconPx, tokens.modeCheckIconPx, Gravity.CENTER));
            checkCircle.addView(checkGlyph);

            LinearLayout textCol = new LinearLayout(getContext);
            textCol.setOrientation(LinearLayout.VERTICAL);
            textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

            LinearLayout titleRow = new LinearLayout(getContext);
            titleRow.setTag("first_card_safe_target");
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            titleRow.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

            TextView titleView = new TextView(getContext);
            titleView.setTag("no_scale");
            titleView.setText(finalfeatName);
            titleView.setTextColor(ModxTheme.FG);
            titleView.setTypeface(fontBold);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.modeTitleMaxSp);
            titleView.setSingleLine(true);
            titleView.setMaxLines(1);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            titleView.setIncludeFontPadding(false);
            titleView.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

            TextView badgeView = new TextView(getContext);
            badgeView.setTag("no_scale");
            badgeView.setTypeface(fontBold);
            badgeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            badgeView.setSingleLine(true);
            badgeView.setIncludeFontPadding(false);
            badgeView.setGravity(Gravity.CENTER);
            badgeView.setPadding(dp(7), dp(2), dp(7), dp(2));
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT);
            bLp.setMargins(dp(8), 0, 0, 0);
            badgeView.setLayoutParams(bLp);
            badgeView.setVisibility(View.GONE);

            titleRow.addView(titleView);
            titleRow.addView(badgeView);

            TextView summaryView = new TextView(getContext);
            summaryView.setTag("no_scale");
            summaryView.setText(modeSummaryFor(featNum));
            summaryView.setTextColor(ModxTheme.MUTED);
            summaryView.setTypeface(fontRegular);
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, tokens.modeDescSp);
            summaryView.setSingleLine(true);
            summaryView.setMaxLines(1);
            summaryView.setEllipsize(TextUtils.TruncateAt.END);
            summaryView.setIncludeFontPadding(false);
            summaryView.setPadding(0, dp(2), 0, 0);

            textCol.addView(titleRow);
            textCol.addView(summaryView);

            row.addView(checkCircle);
            row.addView(textCol);

            final boolean initialState = Preferences.readInitialBool(finalfeatName, featNum, switchedOn);
            final boolean[] state = new boolean[]{ initialState };

            final ModeButtonHolder h = new ModeButtonHolder();
            h.featNum     = featNum;
            h.name        = finalfeatName;
            h.row         = row;
            h.checkCircle = checkCircle;
            h.checkGlyph  = checkGlyph;
            h.titleRow    = titleRow;
            h.titleView   = titleView;
            h.summaryView = summaryView;
            h.badgeView   = badgeView;
            h.state       = state;
            mModeButtons.put(featNum, h);
            applyModeCardStyle(h, initialState);

            row.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    if ((right - left) != (oldRight - oldLeft)) {
                        ModxTheme.MenuScaleTokens tk = ensureScaleTokens();
                        updateModeBadgeFit(h, tk);
                        fitModeTitle(h, tk);
                    }
                }
            });

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    handleModeButtonToggle(h);
                }
            });
            linLayout.addView(row);
            return;
        }

        if (isResetAll) {
            final LinearLayout row = new LinearLayout(getContext);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(48));
            row.setLayoutParams(rowLp(6, 4, 6, 4));
            row.setPadding(dp(12), dp(12), dp(12), dp(12));
            row.setClickable(true);
            row.setFocusable(true);
            row.setBackground(ModxTheme.withInteractiveRipple(
                    getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                    ModxTheme.withAlpha(ModxTheme.FG, 0x1A), ModxTheme.RADIUS_DP));
            addPressAnim(row);

            final ImageView iconView = new ImageView(getContext);
            LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            iLp.setMargins(0, 0, dp(8), 0);
            iconView.setLayoutParams(iLp);
            iconView.setImageDrawable(ModxIcons.refreshCw(ModxTheme.MUTED, dp(18)));

            LinearLayout textCol = new LinearLayout(getContext);
            textCol.setOrientation(LinearLayout.VERTICAL);
            textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

            final TextView titleView = new TextView(getContext);
            titleView.setText(finalfeatName);
            titleView.setTextColor(ModxTheme.FG);
            titleView.setTypeface(fontBold);
            titleView.setTextSize(14f);
            titleView.setSingleLine(true);
            titleView.setMaxLines(1);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            titleView.setIncludeFontPadding(false);

            final TextView subView = new TextView(getContext);
            subView.setText("Tap to reset \u00B7 8s undo");
            subView.setTextColor(ModxTheme.MUTED);
            subView.setTypeface(fontRegular);
            subView.setTextSize(12f);
            subView.setSingleLine(true);
            subView.setMaxLines(1);
            subView.setEllipsize(TextUtils.TruncateAt.END);
            subView.setIncludeFontPadding(false);
            subView.setPadding(0, dp(2), 0, 0);

            textCol.addView(titleView);
            textCol.addView(subView);

            row.addView(iconView);
            row.addView(textCol);

            final Runnable resetDoneRevert = new Runnable() {
                @Override
                public void run() {
                    if (row.getParent() != null) {
                        row.setBackground(ModxTheme.withInteractiveRipple(
                                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                                ModxTheme.withAlpha(ModxTheme.FG, 0x1A), ModxTheme.RADIUS_DP));
                        titleView.setText(finalfeatName);
                        titleView.setTextColor(ModxTheme.FG);
                        subView.setText("Tap to reset \u00B7 8s undo");
                        iconView.setImageDrawable(ModxIcons.refreshCw(ModxTheme.MUTED, dp(18)));
                    }
                }
            };

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    resetAllFeaturesActionWithUndo(row, titleView, subView, iconView, finalfeatName, resetDoneRevert, true);
                }
            });
            linLayout.addView(row);
            return;
        }

        final Button button = new Button(getContext);
        button.setMinHeight(dp(44));
        button.setMinimumHeight(dp(44));
        button.setLayoutParams(rowLp(6, 4, 6, 4));
        button.setTextColor(ModxTheme.FG);
        button.setAllCaps(false);
        button.setTypeface(fontBold);
        button.setTextSize(14f);
        button.setIncludeFontPadding(false);
        button.setSingleLine(true);
        button.setMaxLines(1);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        flatten(button);
        addPressAnim(button);

        final boolean initialState = Preferences.readInitialBool(finalfeatName, featNum, switchedOn);
        final boolean[] state = new boolean[]{ initialState };
        applyOnOffStyle(button, finalfeatName, state[0]);

        OtherButtonOnOffHolder oh = new OtherButtonOnOffHolder();
        oh.featNum    = featNum;
        oh.name       = finalfeatName;
        oh.button     = button;
        oh.state      = state;
        oh.defaultVal = switchedOn;
        mOtherButtonOnOffs.put(featNum, oh);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                onUserEditedWhileUndoPending();
                state[0] = !state[0];
                Preferences.changeFeatureBool(finalfeatName, featNum, state[0]);
                applyOnOffStyle(button, finalfeatName, state[0]);
            }
        });
        linLayout.addView(button);
    }

    private void runOnMainThread(Runnable r) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            mainHandler.post(r);
        }
    }

    private void handleModeButtonToggle(final ModeButtonHolder holder) {
        if (holder == null) return;
        final int featNum = holder.featNum;
        final String featName = holder.name;
        final boolean[] state = holder.state;
        runOnMainThread(new Runnable() {
            @Override
            public void run() {
                if (isProgrammaticUpdate()) return;
                onUserEditedWhileUndoPending();
                beginProgrammaticUpdate();
                Preferences.beginBatch();
                try {
                    boolean newState = !state[0];

                    if (newState) {
                        // Build lookup of features controlled by the NEW mode
                        PresetItem[] newItems = MODE_PRESETS.get(featNum);
                        HashMap<Integer, PresetItem> newItemMap = new HashMap<Integer, PresetItem>();
                        if (newItems != null) {
                            for (int i = 0; i < newItems.length; i++) {
                                newItemMap.put(newItems[i].featNum, newItems[i]);
                            }
                        }

                        // Step 1: Turn any other active Mode OFF in UI + Store (no Changes(other, false)),
                        // and reset ONLY features belonging to the old Mode that are NOT in the new Mode.
                        for (int fn : MODE_FEATNUMS) {
                            if (fn == featNum) continue;
                            ModeButtonHolder other = mModeButtons.get(fn);
                            if (other != null && other.state[0]) {
                                other.state[0] = false;
                                applyModeCardStyle(other, false);
                                Preferences.forceSyncBool(other.name, other.featNum, false, false);

                                PresetItem[] oldItems = MODE_PRESETS.get(fn);
                                if (oldItems != null) {
                                    for (int i = 0; i < oldItems.length; i++) {
                                        PresetItem oi = oldItems[i];
                                        if (!newItemMap.containsKey(oi.featNum)) {
                                            applyPresetItem(oi, false, true);
                                        }
                                    }
                                }
                            } else {
                                Preferences.forceSyncBool("", fn, false, false);
                            }
                        }

                        // Step 2: Update clicked Mode card (UI + Store + single native Changes(newMode, true))
                        state[0] = true;
                        applyModeCardStyle(holder, true);
                        Preferences.forceSyncBool(featName, featNum, true, true);

                        // Step 3: Reconcile all preset items in UI + Store (callNative=false; Changes(newMode, true) already set native!)
                        applyModeToMenuInternal(featNum, true, false);
                    } else {
                        // Turning active Mode OFF: UI + Store + single native Changes(featNum, false)
                        state[0] = false;
                        applyModeCardStyle(holder, false);
                        Preferences.forceSyncBool(featName, featNum, false, true);
                        applyModeToMenuInternal(featNum, false, false);
                    }
                } finally {
                    Preferences.endBatch(true);
                    endProgrammaticUpdate();
                }
            }
        });
    }

    private void applyPresetItem(PresetItem item, boolean enabled, boolean callNative) {
        if (item == null) return;
        int targetVal = enabled ? item.onValue : item.offValue;
        switch (item.type) {
            case PRESET_TOGGLE:
                setToggleState(item.featNum, targetVal != 0, true, callNative);
                break;
            case PRESET_SEEKBAR:
                setSeekBarValue(item.featNum, targetVal, true, callNative);
                break;
            case PRESET_SPINNER:
                setSpinnerValue(item.featNum, targetVal, true, callNative);
                break;
            case PRESET_COLOR:
                setColorPickerValue(item.featNum, targetVal, true, callNative);
                break;
        }
    }

    private void resetAllFeaturesActionWithUndo(final LinearLayout resetRow, final TextView titleView,
                                                final TextView subView, final ImageView iconView,
                                                final String resetName, final Runnable revertRunnable,
                                                final boolean showUndo) {
        runOnMainThread(new Runnable() {
            @Override
            public void run() {
                if (isProgrammaticUpdate()) return;
                final MenuResetSnapshot snap = showUndo ? captureResetSnapshot() : null;
                beginProgrammaticUpdate();
                Preferences.beginBatch();
                try {
                    // 1. Turn all Mode cards OFF (UI + Store; native 803 resets all game globals)
                    for (int fn : MODE_FEATNUMS) {
                        ModeButtonHolder mh = mModeButtons.get(fn);
                        if (mh != null) {
                            mh.state[0] = false;
                            applyModeCardStyle(mh, false);
                            Preferences.forceSyncBool(mh.name, mh.featNum, false, false);
                        } else {
                            Preferences.forceSyncBool("", fn, false, false);
                        }
                    }

                    // 2. Reset any non-mode ButtonOnOff controls
                    for (OtherButtonOnOffHolder oh : mOtherButtonOnOffs.values()) {
                        setOtherButtonOnOffState(oh.featNum, oh.defaultVal, true, !isResetByNative803(oh.featNum));
                    }

                    // 3. Reset all Toggles (NEVER touch featNum -1 "Save features preference")
                    for (ToggleHolder th : mToggles.values()) {
                        if (th.featNum == -1) continue;
                        setToggleState(th.featNum, th.defaultVal, true, !isResetByNative803(th.featNum));
                    }

                    // 4. Reset all SeekBars to default
                    for (SeekBarHolder sb : mSeekBars.values()) {
                        setSeekBarValue(sb.featNum, sb.defaultVal, true, !isResetByNative803(sb.featNum));
                    }

                    // 5. Reset all Spinners to index 0 (native 803 resets 161, NOT 125/126)
                    for (SpinnerHolder sp : mSpinners.values()) {
                        setSpinnerValue(sp.featNum, 0, true, !isResetByNative803(sp.featNum));
                    }

                    // 6. Reset all CheckBoxes to default
                    for (CheckBoxHolder cb : mCheckBoxes.values()) {
                        setCheckBoxState(cb.featNum, cb.defaultVal, true, !isResetByNative803(cb.featNum));
                    }

                    // 7. Reset all RadioGroups to 0 (unselected)
                    for (RadioGroupHolder rg : mRadioGroups.values()) {
                        setRadioGroupValue(rg.featNum, 0, true, !isResetByNative803(rg.featNum));
                    }

                    // 8. Reset all ColorPickers to defaultColor
                    for (ColorPickerHolder cp : mColorPickers.values()) {
                        setColorPickerValue(cp.featNum, cp.defaultColor, true, !isResetByNative803(cp.featNum));
                    }

                    // 9. Reset all InputNum / InputLNum / InputText controls
                    for (InputHolder ih : mInputNums.values()) {
                        ih.currentValueText = "0";
                        ih.button.setText(Html.fromHtml(ih.featName + ": <font color='" + NumberTxtColor + "'>0</font>"));
                        Preferences.forceSyncInt(ih.featName, ih.featNum, 0, !isResetByNative803(ih.featNum));
                    }
                    for (InputHolder ih : mInputLNums.values()) {
                        ih.currentValueText = "0";
                        ih.button.setText(Html.fromHtml(ih.featName + ": <font color='" + NumberTxtColor + "'>0</font>"));
                        Preferences.forceSyncLong(ih.featName, ih.featNum, 0L, !isResetByNative803(ih.featNum));
                    }
                    for (InputHolder ih : mInputTexts.values()) {
                        ih.currentValueText = "";
                        ih.button.setText(Html.fromHtml(ih.featName + ": <font color='" + NumberTxtColor + "'></font>"));
                        Preferences.forceSyncString(ih.featName, ih.featNum, "", !isResetByNative803(ih.featNum));
                    }

                    // 10. Clear any stale feature keys in Store/Disk while preserving Save flag, Menu Color, Tab Order & Focus Mode
                    Preferences.resetAllFeaturesInStore();
                    setTeleportPadVisible(false);

                    // 11. Trigger native Reset All (803) and keep 803 itself unlatched (OFF)
                    Preferences.triggerResetAllButton(resetName, MODE_RESET);
                } finally {
                    Preferences.endBatch(true);
                    endProgrammaticUpdate();
                }

                if (showUndo) {
                    mPendingResetUndo = snap;
                    showUndoSnackbar();
                } else {
                    dismissUndoSnackbar(true);
                    showMenuToast("All features reset");
                }
                if (revertRunnable != null && resetRow != null) {
                    resetRow.removeCallbacks(revertRunnable);
                    resetRow.setBackground(ModxTheme.pillBadgeBg(
                            getContext, ModxTheme.badgeBg(ModxTheme.SUCCESS), ModxTheme.badgeBorder(ModxTheme.SUCCESS)));
                    if (titleView != null) {
                        titleView.setText("Done");
                        titleView.setTextColor(ModxTheme.SUCCESS);
                    }
                    if (subView != null) {
                        subView.setText("Defaults restored");
                    }
                    if (iconView != null) {
                        iconView.setImageDrawable(ModxIcons.checkCircle(ModxTheme.SUCCESS, dp(18)));
                    }
                    resetRow.postDelayed(revertRunnable, 900);
                }
            }
        });
    }

    // ================================================================
    // Telegram button — Sky blue (#229ED9) + Telegram paper-plane icon
    // ================================================================
    private void ButtonTelegram(LinearLayout linLayout, final String label, final String url) {
        final LinearLayout row = new LinearLayout(getContext);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setMinimumHeight(dp(44));
        row.setLayoutParams(rowLp(6, 4, 6, 4));
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(ModxTheme.telegramButtonBg(getContext));

        ImageView icon = new ImageView(getContext);
        icon.setImageDrawable(ModxIcons.telegramPlane(ModxTheme.FG, dp(18)));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        iLp.setMargins(0, 0, dp(8), 0);
        icon.setLayoutParams(iLp);

        final TextView tv = new TextView(getContext);
        tv.setTag("no_scale");
        tv.setText(label);
        tv.setTextColor(ModxTheme.FG);
        tv.setTypeface(fontBold);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tv.setSingleLine(true);
        tv.setMaxLines(1);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setIncludeFontPadding(false);
        tv.setGravity(Gravity.CENTER_VERTICAL);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            tv.setAutoSizeTextTypeUniformWithConfiguration(
                    9, 14, 1, TypedValue.COMPLEX_UNIT_SP);
        } else {
            row.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    int w = (right - left) - row.getPaddingLeft() - row.getPaddingRight() - dp(28);
                    if (w <= 0) return;
                    android.text.TextPaint tp = new android.text.TextPaint(tv.getPaint());
                    float dens = safeDisplayMetrics(getContext).scaledDensity;
                    if (dens <= 0f) dens = safeDisplayMetrics(getContext).density;
                    float chosen = 9f;
                    for (float sp = 14f; sp >= 9f; sp -= 0.5f) {
                        tp.setTextSize(sp * dens);
                        if (tp.measureText(label) <= w) {
                            chosen = sp;
                            break;
                        }
                    }
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, chosen);
                }
            });
        }

        row.addView(icon);
        row.addView(tv);
        addPressAnim(row);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    intent.setData(Uri.parse(url));
                    getContext.startActivity(intent);
                } catch (Exception ignored) { }
            }
        });
        linLayout.addView(row);
    }

    private void setToggleState(int featNum, boolean newState) {
        setToggleState(featNum, newState, false, true);
    }

    private void setToggleState(int featNum, boolean newState, boolean forceSync) {
        setToggleState(featNum, newState, forceSync, true);
    }

    private void setToggleState(int featNum, boolean newState, boolean forceSync, boolean callNative) {
        ToggleHolder h = mToggles.get(featNum);
        if (h == null) {
            if (forceSync) {
                Preferences.forceSyncBool("", featNum, newState, callNative);
            }
            return;
        }
        beginProgrammaticUpdate();
        try {
            boolean prev = h.state[0];
            h.state[0] = newState;
            if (h.toggle.isChecked() != newState) {
                h.toggle.setChecked(newState, true);
            } else {
                h.toggle.setChecked(newState, false);
            }
            int targetStroke = newState ? ModxTheme.accentLine(ToggleON) : ModxTheme.LINE;
            if (prev != newState) {
                animateStroke(h.rowBg,
                        newState ? ModxTheme.LINE : ModxTheme.accentLine(ToggleON),
                        targetStroke);
            } else if (h.rowBg != null) {
                h.rowBg.setStroke(Math.max(1, dp(1)), targetStroke);
            }
            if (h.pressedBg != null) {
                h.pressedBg.setStroke(Math.max(1, dp(1)), targetStroke);
            }
            if (featNum == 710) setTeleportPadVisible(newState);
        } finally {
            endProgrammaticUpdate();
        }
        if (forceSync) {
            Preferences.forceSyncBool(h.featName, featNum, newState, callNative);
        } else {
            Preferences.changeFeatureBool(h.featName, featNum, newState);
        }
    }

    private void setOtherButtonOnOffState(int featNum, boolean newState, boolean forceSync, boolean callNative) {
        OtherButtonOnOffHolder h = mOtherButtonOnOffs.get(featNum);
        if (h == null) {
            if (forceSync) {
                Preferences.forceSyncBool("", featNum, newState, callNative);
            }
            return;
        }
        h.state[0] = newState;
        applyOnOffStyle(h.button, h.name, newState);
        if (forceSync) {
            Preferences.forceSyncBool(h.name, featNum, newState, callNative);
        } else {
            Preferences.changeFeatureBool(h.name, featNum, newState);
        }
    }

    private void setCheckBoxState(int featNum, boolean newState, boolean forceSync) {
        setCheckBoxState(featNum, newState, forceSync, true);
    }

    private void setCheckBoxState(int featNum, boolean newState, boolean forceSync, boolean callNative) {
        CheckBoxHolder h = mCheckBoxes.get(featNum);
        if (h == null) {
            if (forceSync) {
                Preferences.forceSyncBool("", featNum, newState, callNative);
            }
            return;
        }
        beginProgrammaticUpdate();
        try {
            boolean prev = h.checkBox.isChecked();
            h.checkBox.setChecked(newState);
            int targetStroke = newState ? ModxTheme.accentLine(CheckBoxColor) : ModxTheme.LINE;
            if (prev != newState) {
                animateStroke(h.bg,
                        newState ? ModxTheme.LINE : ModxTheme.accentLine(CheckBoxColor),
                        targetStroke);
            } else if (h.bg != null) {
                h.bg.setStroke(Math.max(1, dp(1)), targetStroke);
            }
            if (h.pressedBg != null) {
                h.pressedBg.setStroke(Math.max(1, dp(1)), targetStroke);
            }
        } finally {
            endProgrammaticUpdate();
        }
        if (forceSync) {
            Preferences.forceSyncBool(h.featName, featNum, newState, callNative);
        } else {
            Preferences.changeFeatureBool(h.featName, featNum, newState);
        }
    }

    private void setSeekBarValue(int featNum, int value) {
        setSeekBarValue(featNum, value, false, true);
    }

    private void setSeekBarValue(int featNum, int value, boolean forceSync) {
        setSeekBarValue(featNum, value, forceSync, true);
    }

    private void setSeekBarValue(int featNum, int value, boolean forceSync, boolean callNative) {
        SeekBarHolder h = mSeekBars.get(featNum);
        if (h == null) {
            if (forceSync) {
                Preferences.forceSyncInt("", featNum, value, callNative);
            }
            return;
        }
        int clamped = value;
        if (clamped < h.min) clamped = h.min;
        if (clamped > h.max) clamped = h.max;
        beginProgrammaticUpdate();
        try {
            h.seekBar.setProgress(clamped);
            h.chip.setText(formatSeekBarChipText(featNum, clamped));
        } finally {
            endProgrammaticUpdate();
        }
        if (forceSync) {
            Preferences.forceSyncInt(h.featName, featNum, clamped, callNative);
        } else {
            Preferences.changeFeatureInt(h.featName, featNum, clamped);
        }
    }

    private void setSpinnerValue(int featNum, int index) {
        setSpinnerValue(featNum, index, false, true);
    }

    private void setSpinnerValue(int featNum, int index, boolean forceSync) {
        setSpinnerValue(featNum, index, forceSync, true);
    }

    private void setSpinnerValue(int featNum, int index, boolean forceSync, boolean callNative) {
        SpinnerHolder h = mSpinners.get(featNum);
        if (h == null) {
            if (forceSync) {
                Preferences.forceSyncInt("", featNum, index, callNative);
            }
            return;
        }
        if (h.items == null || h.items.length == 0) return;
        int clamped = Math.max(0, Math.min(index, h.items.length - 1));

        h.currentIdx = clamped;
        h.nameView.setText(h.featName + ": " + h.items[clamped]);
        for (int j = 0; j < h.dropdownList.getChildCount(); j++) {
            View child = h.dropdownList.getChildAt(j);
            if (child instanceof TextView) {
                TextView t = (TextView) child;
                if (j == clamped) {
                    t.setTextColor(COLOR_ACCENT);
                    t.setBackground(ModxTheme.roundRect(getContext, ModxTheme.accentSoft(COLOR_ACCENT), 0, 0f, ModxTheme.RADIUS_DP));
                } else {
                    t.setTextColor(ModxTheme.FG);
                    t.setBackground(null);
                }
            }
        }
        if (forceSync) {
            Preferences.forceSyncInt(h.featName, featNum, clamped, callNative);
        } else {
            Preferences.changeFeatureInt(h.featName, featNum, clamped);
        }
    }

    private void setRadioGroupValue(int featNum, int index, boolean forceSync, boolean callNative) {
        RadioGroupHolder h = mRadioGroups.get(featNum);
        if (h == null) {
            if (forceSync) {
                Preferences.forceSyncInt("", featNum, index, callNative);
            }
            return;
        }
        beginProgrammaticUpdate();
        int resolvedIndex = index;
        try {
            if (resolvedIndex <= 0 || resolvedIndex >= h.radioGroup.getChildCount()) {
                resolvedIndex = 0;
                h.radioGroup.clearCheck();
                h.selectedName = null;
                h.currentIndex = 0;
                h.titleView.setText(h.featName + ":");
            } else {
                View child = h.radioGroup.getChildAt(resolvedIndex);
                if (child instanceof RadioButton) {
                    ((RadioButton) child).setChecked(true);
                    String radioName = ((RadioButton) child).getText().toString();
                    h.selectedName = radioName;
                    h.currentIndex = resolvedIndex;
                    h.titleView.setText(Html.fromHtml(h.featName + ": <font color='" + NumberTxtColor + "'>"
                            + TextUtils.htmlEncode(radioName) + "</font>"));
                } else {
                    resolvedIndex = 0;
                    h.radioGroup.clearCheck();
                    h.selectedName = null;
                    h.currentIndex = 0;
                    h.titleView.setText(h.featName + ":");
                }
            }
        } finally {
            endProgrammaticUpdate();
        }
        if (forceSync) {
            Preferences.forceSyncInt(h.featName, featNum, resolvedIndex, callNative);
        } else {
            Preferences.changeFeatureInt(h.featName, featNum, resolvedIndex);
        }
    }

    private void setColorPickerValue(int featNum, int color, boolean forceSync) {
        setColorPickerValue(featNum, color, forceSync, true);
    }

    private void setColorPickerValue(int featNum, int color, boolean forceSync, boolean callNative) {
        ColorPickerHolder h = mColorPickers.get(featNum);
        if (h == null) {
            if (forceSync) {
                Preferences.forceSyncColor("", featNum, color, callNative);
            }
            return;
        }
        h.currentColor = color;
        applyColorButton(h, color);
        if (forceSync) {
            Preferences.forceSyncColor(h.featName, featNum, color, callNative);
        } else {
            Preferences.changeFeatureColor(h.featName, featNum, color);
        }
    }

    private void applyModeToMenu(final int modeFeatNum, final boolean enabled) {
        runOnMainThread(new Runnable() {
            @Override
            public void run() {
                if (isProgrammaticUpdate()) return;
                beginProgrammaticUpdate();
                Preferences.beginBatch();
                try {
                    applyModeToMenuInternal(modeFeatNum, enabled, true);
                } finally {
                    Preferences.endBatch(true);
                    endProgrammaticUpdate();
                }
            }
        });
    }

    private void applyModeToMenuInternal(int modeFeatNum, boolean enabled, boolean callNative) {
        PresetItem[] items = MODE_PRESETS.get(modeFeatNum);
        if (items == null) return;
        for (int i = 0; i < items.length; i++) {
            applyPresetItem(items[i], enabled, callNative);
        }
    }
    // ================================================================
    // Inline Dropdown (ModX Theme)
    // ================================================================
    private void Spinner(LinearLayout linLayout, final int featNum, final String featName, final String list) {
        final Context ctx = getContext;
        final List<String> lists = new LinkedList<String>(Arrays.asList(list.split(",")));

        final LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutParams(rowLp(6, 4, 6, 4));

        final LinearLayout spinnerRow = new LinearLayout(ctx);
        spinnerRow.setTag("first_card_safe_target");
        spinnerRow.setBackground(ModxTheme.withInteractiveRipple(
                ctx, ModxTheme.cardInteractiveSurface(ctx, ModxTheme.LINE),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1A), ModxTheme.RADIUS_DP));
        spinnerRow.setGravity(Gravity.CENTER_VERTICAL);
        spinnerRow.setMinimumHeight(dp(48));
        spinnerRow.setPadding(dp(12), dp(12), dp(12), dp(12));
        spinnerRow.setOrientation(LinearLayout.HORIZONTAL);

        final TextView tvName = new TextView(ctx);
        tvName.setTextColor(ModxTheme.FG);
        tvName.setTypeface(fontBold);
        tvName.setTextSize(14f);
        tvName.setIncludeFontPadding(false);
        tvName.setSingleLine(true);
        tvName.setMaxLines(1);
        tvName.setEllipsize(TextUtils.TruncateAt.END);
        tvName.setPadding(0, 0, dp(8), 0);
        tvName.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

        final ImageView arrowIv = new ImageView(ctx);
        final SvgIcon chevIcon = ModxIcons.chevronDown(COLOR_ACCENT, dp(18));
        arrowIv.setImageDrawable(chevIcon);
        arrowIv.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));

        spinnerRow.addView(tvName);
        spinnerRow.addView(arrowIv);

        final int savedIdx = Preferences.readInitialInt(featName, featNum, 0);
        final int initIdx = (savedIdx >= 0 && savedIdx < lists.size()) ? savedIdx : 0;
        tvName.setText(featName + ": " + lists.get(initIdx));

        final LinearLayout dropdownList = new LinearLayout(ctx);
        mDragIgnoredViews.put(dropdownList, Boolean.TRUE);
        dropdownList.setOrientation(LinearLayout.VERTICAL);
        dropdownList.setVisibility(View.GONE);
        dropdownList.setBackground(ModxTheme.roundRect(
                ctx, ModxTheme.SURFACE, ModxTheme.LINE, 1f, ModxTheme.RADIUS_DP));
        dropdownList.setPadding(dp(4), dp(4), dp(4), dp(4));

        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        listLp.setMargins(0, dp(4), 0, 0);
        dropdownList.setLayoutParams(listLp);

        for (int i = 0; i < lists.size(); i++) {
            final int index = i;
            TextView tv = new TextView(ctx);
            tv.setText(lists.get(i));
            tv.setTextColor(ModxTheme.FG);
            tv.setTypeface(fontMedium);
            tv.setTextSize(12f);
            tv.setIncludeFontPadding(false);
            tv.setSingleLine(true);
            tv.setMaxLines(1);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setGravity(Gravity.CENTER_VERTICAL);
            tv.setMinimumHeight(dp(40));
            tv.setPadding(dp(12), dp(9), dp(12), dp(9));

            if (index == initIdx) {
                tv.setTextColor(COLOR_ACCENT);
                tv.setBackground(ModxTheme.roundRect(ctx, ModxTheme.accentSoft(COLOR_ACCENT), 0, 0f, ModxTheme.RADIUS_DP));
            }

            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    onUserEditedWhileUndoPending();
                    setSpinnerValue(featNum, index);
                    dropdownList.setVisibility(View.GONE);
                    arrowIv.animate().rotation(0f).setDuration(200).start();
                }
            });
            dropdownList.addView(tv);
        }

        spinnerRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                if (dropdownList.getVisibility() == View.VISIBLE) {
                    dropdownList.setVisibility(View.GONE);
                    arrowIv.animate().rotation(0f).setDuration(200).start();
                } else {
                    dropdownList.setVisibility(View.VISIBLE);
                    arrowIv.animate().rotation(180f).setDuration(200).start();
                }
            }
        });
        addPressAnim(spinnerRow);

        SpinnerHolder spHolder = new SpinnerHolder();
        spHolder.featNum      = featNum;
        spHolder.featName     = featName;
        spHolder.nameView     = tvName;
        spHolder.dropdownList = dropdownList;
        spHolder.chevIcon     = chevIcon;
        spHolder.items        = lists.toArray(new String[0]);
        spHolder.currentIdx   = initIdx;
        mSpinners.put(featNum, spHolder);

        container.addView(spinnerRow);
        container.addView(dropdownList);
        linLayout.addView(container);
    }

    private void InputNum(LinearLayout linLayout, final int featNum, final String featName, final int maxValue) {
        final Button button = new Button(getContext);
        button.setMinHeight(dp(44));
        button.setMinimumHeight(dp(44));
        int num = Preferences.readInitialInt(featName, featNum, 0);
        button.setText(Html.fromHtml(featName + ": <font color='" + NumberTxtColor + "'>" + num + "</font>"));
        button.setAllCaps(false);
        button.setLayoutParams(rowLp(6, 4, 6, 4));
        button.setTypeface(fontBold);
        button.setTextSize(14f);
        button.setSingleLine(true);
        button.setMaxLines(1);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setIncludeFontPadding(false);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1A), ModxTheme.RADIUS_DP));
        button.setTextColor(ModxTheme.FG);
        flatten(button);
        addPressAnim(button);
        final InputHolder inHolder = new InputHolder();
        inHolder.featNum          = featNum;
        inHolder.featName         = featName;
        inHolder.button           = button;
        inHolder.currentValueText = String.valueOf(num);
        mInputNums.put(featNum, inHolder);
        button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ModxTheme.hapticTap(view);
                    final EditText editText = makeEditText();
                    if (maxValue != 0) editText.setHint("Max: " + maxValue);
                    editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
                    editText.setKeyListener(DigitsKeyListener.getInstance("0123456789-"));
                    editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(11)});
                    if (!TextUtils.isEmpty(inHolder.currentValueText)) {
                        editText.setText(inHolder.currentValueText);
                        editText.setSelection(editText.getText().length());
                    }
                    showInputDialog("Input number", editText, new Runnable() {
                            @Override
                            public void run() {
                                int parsed;
                                String inp = editText.getText().toString().trim();
                                if (inp.isEmpty()) {
                                    parsed = 0;
                                } else if ("-".equals(inp)) {
                                    try { parsed = Integer.parseInt(inHolder.currentValueText); }
                                    catch (NumberFormatException ex) { parsed = 0; }
                                } else {
                                    try {
                                        parsed = Integer.parseInt(inp);
                                        if (maxValue != 0 && parsed > maxValue) parsed = maxValue;
                                    } catch (NumberFormatException ex) {
                                        if (inp.startsWith("-")) {
                                            parsed = Integer.MIN_VALUE;
                                        } else {
                                            parsed = maxValue != 0 ? maxValue : Integer.MAX_VALUE;
                                        }
                                    }
                                }
                                onUserEditedWhileUndoPending();
                                inHolder.currentValueText = String.valueOf(parsed);
                                button.setText(Html.fromHtml(featName + ": <font color='" + NumberTxtColor + "'>" + parsed + "</font>"));
                                Preferences.changeFeatureInt(featName, featNum, parsed);
                            }
                        });
                }
            });
        linLayout.addView(button);
    }

    private void InputLNum(LinearLayout linLayout, final int featNum, final String featName, final long maxValue) {
        final Button button = new Button(getContext);
        button.setMinHeight(dp(44));
        button.setMinimumHeight(dp(44));
        long num = Preferences.readInitialLong(featName, featNum, 0L);
        button.setText(Html.fromHtml(featName + ": <font color='" + NumberTxtColor + "'>" + num + "</font>"));
        button.setAllCaps(false);
        button.setLayoutParams(rowLp(6, 4, 6, 4));
        button.setTypeface(fontBold);
        button.setTextSize(14f);
        button.setSingleLine(true);
        button.setMaxLines(1);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setIncludeFontPadding(false);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1A), ModxTheme.RADIUS_DP));
        button.setTextColor(ModxTheme.FG);
        flatten(button);
        addPressAnim(button);
        final InputHolder ilHolder = new InputHolder();
        ilHolder.featNum          = featNum;
        ilHolder.featName         = featName;
        ilHolder.button           = button;
        ilHolder.currentValueText = String.valueOf(num);
        mInputLNums.put(featNum, ilHolder);
        button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ModxTheme.hapticTap(view);
                    final EditText editText = makeEditText();
                    if (maxValue != 0) editText.setHint("Max: " + maxValue);
                    editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
                    editText.setKeyListener(DigitsKeyListener.getInstance("0123456789-"));
                    editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(20)});
                    if (!TextUtils.isEmpty(ilHolder.currentValueText)) {
                        editText.setText(ilHolder.currentValueText);
                        editText.setSelection(editText.getText().length());
                    }
                    showInputDialog("Input number", editText, new Runnable() {
                            @Override
                            public void run() {
                                long parsed;
                                String inp = editText.getText().toString().trim();
                                if (inp.isEmpty()) {
                                    parsed = 0L;
                                } else if ("-".equals(inp)) {
                                    try { parsed = Long.parseLong(ilHolder.currentValueText); }
                                    catch (NumberFormatException ex) { parsed = 0L; }
                                } else {
                                    try {
                                        parsed = Long.parseLong(inp);
                                        if (maxValue != 0 && parsed > maxValue) parsed = maxValue;
                                    } catch (NumberFormatException ex) {
                                        if (inp.startsWith("-")) {
                                            parsed = Long.MIN_VALUE;
                                        } else {
                                            parsed = maxValue != 0 ? maxValue : Long.MAX_VALUE;
                                        }
                                    }
                                }
                                onUserEditedWhileUndoPending();
                                ilHolder.currentValueText = String.valueOf(parsed);
                                button.setText(Html.fromHtml(featName + ": <font color='" + NumberTxtColor + "'>" + parsed + "</font>"));
                                Preferences.changeFeatureLong(featName, featNum, parsed);
                            }
                        });
                }
            });
        linLayout.addView(button);
    }

    private void InputText(LinearLayout linLayout, final int featNum, final String featName) {
        final Button button = new Button(getContext);
        button.setMinHeight(dp(44));
        button.setMinimumHeight(dp(44));
        String string = Preferences.readInitialString(featName, featNum, "");
        String safeText = (string != null) ? string : "";
        button.setText(Html.fromHtml(featName + ": <font color='" + NumberTxtColor + "'>"
                + TextUtils.htmlEncode(safeText) + "</font>"));
        button.setAllCaps(false);
        button.setLayoutParams(rowLp(6, 4, 6, 4));
        button.setTypeface(fontBold);
        button.setTextSize(14f);
        button.setSingleLine(true);
        button.setMaxLines(1);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setIncludeFontPadding(false);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1A), ModxTheme.RADIUS_DP));
        button.setTextColor(ModxTheme.FG);
        flatten(button);
        addPressAnim(button);
        final InputHolder itHolder = new InputHolder();
        itHolder.featNum          = featNum;
        itHolder.featName         = featName;
        itHolder.button           = button;
        itHolder.currentValueText = safeText;
        mInputTexts.put(featNum, itHolder);
        button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ModxTheme.hapticTap(view);
                    final EditText editText = makeEditText();
                    if (!TextUtils.isEmpty(itHolder.currentValueText)) {
                        editText.setText(itHolder.currentValueText);
                        editText.setSelection(editText.getText().length());
                    }
                    showInputDialog("Input text", editText, new Runnable() {
                            @Override
                            public void run() {
                                onUserEditedWhileUndoPending();
                                String str = editText.getText().toString();
                                itHolder.currentValueText = str;
                                button.setText(Html.fromHtml(featName + ": <font color='" + NumberTxtColor + "'>"
                                        + TextUtils.htmlEncode(str) + "</font>"));
                                Preferences.changeFeatureString(featName, featNum, str);
                            }
                        });
                }
            });
        linLayout.addView(button);
    }

    private void CheckBox(LinearLayout linLayout, final int featNum, final String featName, boolean switchedOn) {
        final CheckBox checkBox = new CheckBox(getContext);
        boolean initial = Preferences.readInitialBool(featName, featNum, switchedOn);
        int initStroke = initial ? ModxTheme.accentLine(CheckBoxColor) : ModxTheme.LINE;
        final GradientDrawable cbBg = ModxTheme.roundRect(
                getContext, ModxTheme.CARD,
                initStroke,
                1f, ModxTheme.RADIUS_DP);
        final GradientDrawable pressedBg = ModxTheme.roundRect(
                getContext, ModxTheme.CARD_HOVER,
                initStroke,
                1f, ModxTheme.RADIUS_DP);
        checkBox.setLayoutParams(rowLp(6, 4, 6, 4));
        checkBox.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardToggleRowBg(getContext, cbBg, pressedBg),
                ModxTheme.withAlpha(CheckBoxColor, 0x1A), ModxTheme.RADIUS_DP));
        checkBox.setText(featName);
        checkBox.setTextColor(ModxTheme.FG);
        checkBox.setTypeface(fontBold);
        checkBox.setTextSize(14f);
        checkBox.setSingleLine(true);
        checkBox.setMaxLines(1);
        checkBox.setEllipsize(TextUtils.TruncateAt.END);
        checkBox.setMinimumHeight(dp(44));
        checkBox.setPadding(dp(12), dp(12), dp(12), dp(12));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) checkBox.setButtonTintList(ColorStateList.valueOf(CheckBoxColor));
        checkBox.setChecked(initial);

        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton bv, boolean isChecked) {
                    if (!isProgrammaticUpdate()) {
                        ModxTheme.hapticTap(bv);
                        onUserEditedWhileUndoPending();
                        int targetStroke = isChecked ? ModxTheme.accentLine(CheckBoxColor) : ModxTheme.LINE;
                        animateStroke(cbBg,
                                isChecked ? ModxTheme.LINE : ModxTheme.accentLine(CheckBoxColor),
                                targetStroke);
                        pressedBg.setStroke(Math.max(1, dp(1)), targetStroke);
                        Preferences.changeFeatureBool(featName, featNum, isChecked);
                    }
                }
            });
        CheckBoxHolder cbHolder = new CheckBoxHolder();
        cbHolder.featNum    = featNum;
        cbHolder.featName   = featName;
        cbHolder.checkBox   = checkBox;
        cbHolder.bg         = cbBg;
        cbHolder.pressedBg  = pressedBg;
        cbHolder.defaultVal = switchedOn;
        mCheckBoxes.put(featNum, cbHolder);
        linLayout.addView(checkBox);
    }

    private void RadioButton(LinearLayout linLayout, final int featNum, String featName, final String list) {
        final List<String> lists = new LinkedList<String>(Arrays.asList(list.split(",")));
        final TextView textView = new TextView(getContext);
        textView.setText(featName + ":");
        textView.setTextColor(ModxTheme.FG);
        textView.setTypeface(fontBold);
        textView.setTextSize(14f);
        textView.setSingleLine(true);
        textView.setMaxLines(1);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setPadding(0, 0, 0, dp(4));
        final RadioGroup radioGroup = new RadioGroup(getContext);
        radioGroup.setLayoutParams(rowLp(6, 4, 6, 4));
        radioGroup.setBackground(ModxTheme.cardSurface(getContext, ModxTheme.LINE));
        radioGroup.setPadding(dp(12), dp(12), dp(12), dp(12));
        radioGroup.setOrientation(LinearLayout.VERTICAL);
        radioGroup.addView(textView);
        final RadioGroupHolder rgHolder = new RadioGroupHolder();
        rgHolder.featNum    = featNum;
        rgHolder.featName   = featName;
        rgHolder.radioGroup = radioGroup;
        rgHolder.titleView  = textView;
        rgHolder.currentIndex = 0;
        for (int i = 0; i < lists.size(); i++) {
            final RadioButton Radioo = new RadioButton(getContext);
            final String finalfeatName = featName, radioName = lists.get(i);
            View.OnClickListener rl = new View.OnClickListener() {
                public void onClick(View v) {
                    if (isProgrammaticUpdate()) return;
                    ModxTheme.hapticTap(v);
                    onUserEditedWhileUndoPending();
                    int idx = radioGroup.indexOfChild(Radioo);
                    rgHolder.selectedName = radioName;
                    rgHolder.currentIndex = idx;
                    textView.setText(Html.fromHtml(finalfeatName + ": <font color='" + NumberTxtColor + "'>"
                            + TextUtils.htmlEncode(radioName) + "</font>"));
                    Preferences.changeFeatureInt(finalfeatName, featNum, idx);
                }
            };
            Radioo.setText(lists.get(i));
            Radioo.setTextColor(ModxTheme.MUTED);
            Radioo.setTypeface(fontRegular);
            Radioo.setTextSize(12f);
            Radioo.setSingleLine(true);
            Radioo.setMaxLines(1);
            Radioo.setEllipsize(TextUtils.TruncateAt.END);
            Radioo.setMinimumHeight(dp(40));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) Radioo.setButtonTintList(ColorStateList.valueOf(RadioColor));
            Radioo.setOnClickListener(rl);
            radioGroup.addView(Radioo);
        }
        int index = Preferences.readInitialInt(featName, featNum, 0);
        if (index > 0 && index <= lists.size() && index < radioGroup.getChildCount()) {
            rgHolder.selectedName = lists.get(index - 1);
            rgHolder.currentIndex = index;
            textView.setText(Html.fromHtml(featName + ": <font color='" + NumberTxtColor + "'>"
                    + TextUtils.htmlEncode(lists.get(index - 1)) + "</font>"));
            ((RadioButton) radioGroup.getChildAt(index)).setChecked(true);
        }
        mRadioGroups.put(featNum, rgHolder);
        linLayout.addView(radioGroup);
    }

    // Smooth height animation for collapsible sections
    private void animateSection(final View sub, boolean expand) {
        Object old = sub.getTag();
        if (old instanceof ValueAnimator) {
            ((ValueAnimator) old).removeAllListeners();
            ((ValueAnimator) old).cancel();
        }
        final ViewGroup.LayoutParams lp = sub.getLayoutParams();
        View parent = (View) sub.getParent();
        int from = sub.getVisibility() == View.VISIBLE ? sub.getHeight() : 0;
        int to = 0;
        if (expand) {
            int pw = parent != null ? parent.getWidth() : 0;
            if (pw <= 0) {
                sub.setVisibility(View.VISIBLE);
                lp.height = WRAP_CONTENT;
                sub.requestLayout();
                return;
            }
            sub.measure(View.MeasureSpec.makeMeasureSpec(pw, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            to = sub.getMeasuredHeight();
            lp.height = from;
            sub.setVisibility(View.VISIBLE);
            sub.requestLayout();
        }

        final boolean exp = expand;
        ValueAnimator va = ValueAnimator.ofInt(from, to);
        va.setDuration(230);
        va.setInterpolator(new DecelerateInterpolator(1.5f));
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    lp.height = (Integer) a.getAnimatedValue();
                    sub.requestLayout();
                }
            });
        va.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    lp.height = WRAP_CONTENT;
                    if (!exp) sub.setVisibility(View.GONE);
                    sub.requestLayout();
                    sub.setTag(null);
                }
            });
        sub.setTag(va);
        va.start();
    }

    private void Collapse(LinearLayout linLayout, final String text, final boolean expanded) {
        LinearLayout.LayoutParams llp = rowLp(6, 4, 6, 4);
        LinearLayout collapse = new LinearLayout(getContext);
        collapse.setLayoutParams(llp);
        collapse.setOrientation(LinearLayout.VERTICAL);

        final LinearLayout collapseSub = new LinearLayout(getContext);
        collapseSub.setPadding(0, dp(4), 0, dp(2));
        collapseSub.setOrientation(LinearLayout.VERTICAL);
        collapseSub.setVisibility(View.GONE);
        mCollapse = collapseSub;

        LinearLayout headRow = new LinearLayout(getContext);
        headRow.setOrientation(LinearLayout.HORIZONTAL);
        headRow.setGravity(Gravity.CENTER_VERTICAL);
        headRow.setMinimumHeight(dp(48));
        headRow.setPadding(dp(12), dp(12), dp(12), dp(12));
        headRow.setBackground(ModxTheme.withInteractiveRipple(
                getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1A), ModxTheme.RADIUS_DP));

        final TextView textView = new TextView(getContext);
        textView.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
        textView.setText(text);
        textView.setGravity(Gravity.CENTER_VERTICAL);
        textView.setTextColor(ModxTheme.FG);
        textView.setTypeface(fontBold);
        textView.setTextSize(14f);
        textView.setSingleLine(true);
        textView.setMaxLines(1);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setIncludeFontPadding(false);
        textView.setPadding(0, 0, dp(8), 0);

        final ImageView chevron = new ImageView(getContext);
        SvgIcon chevIcon = ModxIcons.chevronDown(COLOR_ACCENT, dp(18));
        chevron.setImageDrawable(chevIcon);
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        chevron.setLayoutParams(chLp);

        if (expanded) {
            collapseSub.setVisibility(View.VISIBLE);
            chevron.setRotation(180f);
        }

        headRow.setOnClickListener(new View.OnClickListener() {
                boolean isChecked = expanded;
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    isChecked = !isChecked;
                    chevron.animate().rotation(isChecked ? 180f : 0f).setDuration(230).setInterpolator(new DecelerateInterpolator()).start();
                    animateSection(collapseSub, isChecked);
                }
            });
        addPressAnim(headRow);

        CollapseHolder ch = new CollapseHolder();
        ch.headRow   = headRow;
        ch.titleView = textView;
        ch.chevIcon  = chevIcon;
        mCollapseHolders.add(ch);

        headRow.addView(textView);
        headRow.addView(chevron);
        collapse.addView(headRow);
        collapse.addView(collapseSub);
        linLayout.addView(collapse);
    }

    private void Category(LinearLayout linLayout, String text) {
        LinearLayout wrap = new LinearLayout(getContext);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutParams(rowLp(6, 4, 6, 4));

        TextView textView = new TextView(getContext);
        String plain = Html.fromHtml(text).toString().trim().toUpperCase(java.util.Locale.US);
        textView.setText(plain);
        textView.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        textView.setTextColor(ModxTheme.SUBTLE);
        textView.setTypeface(fontBold);
        textView.setTextSize(10.5f);
        textView.setSingleLine(true);
        textView.setMaxLines(1);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            textView.setLetterSpacing(0.06f);
        }
        textView.setIncludeFontPadding(false);
        textView.setPadding(dp(2), dp(8), dp(2), dp(4));

        View divider = new View(getContext);
        divider.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, Math.max(1, dp(1))));
        divider.setBackgroundColor(ModxTheme.HAIRLINE);

        mCategoryViews.add(textView);
        mCategoryLines.add(divider);
        wrap.addView(textView);
        wrap.addView(divider);
        linLayout.addView(wrap);
    }

    private String cleanDetailNoteText(String raw) {
        if (raw == null) return "";
        String plain = Html.fromHtml(raw).toString();
        plain = plain.replace("\u26A0", "").replace("Click here", "").trim();
        while (plain.endsWith(".") && plain.contains("Use 'Follow Camera'")) {
            break;
        }
        return plain.replaceAll("\\s+", " ").trim();
    }

    private String formatPresetItemDetail(PresetItem item) {
        if (item == null) return "";
        String name = mFeatureNamesByNum.get(item.featNum);
        if (TextUtils.isEmpty(name)) {
            name = "Feature #" + item.featNum;
        }
        if (item.type == PRESET_SEEKBAR) {
            int dispVal = (item.featNum == 103) ? (item.onValue + 30) : item.onValue;
            return name + " (" + dispVal + ")";
        }
        if (item.type == PRESET_SPINNER) {
            String[] opts = mSpinnerOptionsByNum.get(item.featNum);
            if (opts != null && item.onValue >= 0 && item.onValue < opts.length) {
                return name + " (" + opts[item.onValue].trim() + ")";
            }
            return name;
        }
        if (item.type == PRESET_COLOR) {
            return name + " (" + ModxTheme.hex6(item.onValue) + ")";
        }
        return name;
    }

    private void addBulletLine(LinearLayout parent, String text, int bulletColor) {
        if (parent == null || TextUtils.isEmpty(text)) return;
        LinearLayout line = new LinearLayout(getContext);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.TOP);
        line.setPadding(0, dp(2), 0, dp(2));

        TextView bulletTv = new TextView(getContext);
        bulletTv.setText("\u2022 ");
        bulletTv.setTextColor(bulletColor);
        bulletTv.setTypeface(fontBold);
        bulletTv.setTextSize(12f);
        bulletTv.setIncludeFontPadding(false);

        TextView msgTv = new TextView(getContext);
        msgTv.setText(text);
        msgTv.setTextColor(ModxTheme.MUTED);
        msgTv.setTypeface(fontRegular);
        msgTv.setTextSize(12f);
        msgTv.setIncludeFontPadding(false);
        msgTv.setLineSpacing(dpf(1.5f), 1.0f);
        msgTv.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

        line.addView(bulletTv);
        line.addView(msgTv);
        parent.addView(line);
    }

    private void addModeDetailSection(LinearLayout parent, String modeTitle, String includesNote,
                                      PresetItem[] items, boolean topMargin) {
        TextView titleTv = new TextView(getContext);
        titleTv.setText(modeTitle);
        titleTv.setTextColor(ModxTheme.FG);
        titleTv.setTypeface(fontBold);
        titleTv.setTextSize(12.5f);
        titleTv.setIncludeFontPadding(false);
        titleTv.setPadding(0, topMargin ? dp(10) : 0, 0, dp(3));
        parent.addView(titleTv);

        if (!TextUtils.isEmpty(includesNote)) {
            TextView noteTv = new TextView(getContext);
            noteTv.setText(includesNote);
            noteTv.setTextColor(ModxTheme.MUTED);
            noteTv.setTypeface(fontRegular);
            noteTv.setTextSize(12f);
            noteTv.setIncludeFontPadding(false);
            noteTv.setPadding(0, 0, 0, dp(3));
            parent.addView(noteTv);
        }

        if (items != null) {
            for (int i = 0; i < items.length; i++) {
                addBulletLine(parent, formatPresetItemDetail(items[i]), COLOR_ACCENT);
            }
        }
    }

    private void rebuildModeDetailsBody(LinearLayout bodyWrap) {
        if (bodyWrap == null) return;
        bodyWrap.removeAllViews();

        View div = new View(getContext);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(MATCH_PARENT, Math.max(1, dp(1)));
        dLp.setMargins(0, 0, 0, dp(8));
        div.setLayoutParams(dLp);
        div.setBackgroundColor(ModxTheme.HAIRLINE);
        bodyWrap.addView(div);

        addModeDetailSection(bodyWrap, "Simple Mode", null, SIMPLE_PRESET_ITEMS, false);
        addModeDetailSection(bodyWrap, "Max Mode", "Includes everything in Simple Mode, plus:", MAX_EXTRA_ITEMS, true);
        addModeDetailSection(bodyWrap, "Ultra Max Mode", "Includes everything in Max Mode, plus:", ULTRA_EXTRA_ITEMS, true);

        if (Math.abs(currentScale - 1.0f) >= 0.01f) {
            scaleTextViewsIn(bodyWrap);
        }
    }

    private void addCollapsibleDetailsCard(LinearLayout linLayout, String title, String subtitle,
                                           String detailText, boolean showCameraShortcut) {
        if (linLayout == null || TextUtils.isEmpty(detailText)) return;
        LinearLayout accordion = new LinearLayout(getContext);
        accordion.setOrientation(LinearLayout.VERTICAL);
        accordion.setLayoutParams(rowLp(6, 4, 6, 4));
        accordion.setBackground(ModxTheme.cardSurface(getContext, ModxTheme.LINE));

        LinearLayout headRow = new LinearLayout(getContext);
        headRow.setOrientation(LinearLayout.HORIZONTAL);
        headRow.setGravity(Gravity.CENTER_VERTICAL);
        headRow.setMinimumHeight(dp(48));
        headRow.setPadding(dp(12), dp(12), dp(12), dp(12));
        headRow.setBackground(ModxTheme.withInteractiveRipple(
                getContext,
                ModxTheme.roundRect(getContext, Color.TRANSPARENT, 0, 0f, ModxTheme.RADIUS_DP),
                ModxTheme.withAlpha(COLOR_ACCENT, 0x1A), ModxTheme.RADIUS_DP));

        ImageView infoIv = new ImageView(getContext);
        infoIv.setImageDrawable(ModxIcons.info(ModxTheme.INFO, dp(16)));
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        iLp.setMargins(0, 0, dp(8), 0);
        infoIv.setLayoutParams(iLp);

        LinearLayout textCol = new LinearLayout(getContext);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, dp(8), 0);

        TextView headTitle = new TextView(getContext);
        headTitle.setText(title);
        headTitle.setTextColor(ModxTheme.FG);
        headTitle.setTypeface(fontBold);
        headTitle.setTextSize(14f);
        headTitle.setSingleLine(true);
        headTitle.setMaxLines(1);
        headTitle.setEllipsize(TextUtils.TruncateAt.END);
        headTitle.setIncludeFontPadding(false);
        textCol.addView(headTitle);

        if (!TextUtils.isEmpty(subtitle)) {
            TextView headSub = new TextView(getContext);
            headSub.setText(subtitle);
            headSub.setTextColor(ModxTheme.MUTED);
            headSub.setTypeface(fontRegular);
            headSub.setTextSize(12f);
            headSub.setSingleLine(true);
            headSub.setMaxLines(1);
            headSub.setEllipsize(TextUtils.TruncateAt.END);
            headSub.setIncludeFontPadding(false);
            headSub.setPadding(0, dp(2), 0, 0);
            textCol.addView(headSub);
        }

        final ImageView chevIv = new ImageView(getContext);
        chevIv.setImageDrawable(ModxIcons.chevronDown(ModxTheme.SUBTLE, dp(16)));
        chevIv.setLayoutParams(new LinearLayout.LayoutParams(dp(16), dp(16)));

        headRow.addView(infoIv);
        headRow.addView(textCol);
        headRow.addView(chevIv);

        final LinearLayout bodyWrap = new LinearLayout(getContext);
        mDragIgnoredViews.put(bodyWrap, Boolean.TRUE);
        bodyWrap.setOrientation(LinearLayout.VERTICAL);
        bodyWrap.setVisibility(View.GONE);
        bodyWrap.setPadding(dp(12), 0, dp(12), dp(12));

        View div = new View(getContext);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(MATCH_PARENT, Math.max(1, dp(1)));
        dLp.setMargins(0, 0, 0, dp(8));
        div.setLayoutParams(dLp);
        div.setBackgroundColor(ModxTheme.HAIRLINE);
        bodyWrap.addView(div);

        addBulletLine(bodyWrap, detailText, ModxTheme.INFO);

        if (showCameraShortcut) {
            TextView camBtn = new TextView(getContext);
            mDragIgnoredViews.put(camBtn, Boolean.TRUE);
            mInfoCardAccentViews.add(camBtn);
            camBtn.setText("Open Camera tab");
            camBtn.setTextColor(COLOR_ACCENT);
            camBtn.setTypeface(fontBold);
            camBtn.setTextSize(12f);
            camBtn.setSingleLine(true);
            camBtn.setMaxLines(1);
            camBtn.setEllipsize(TextUtils.TruncateAt.END);
            camBtn.setGravity(Gravity.CENTER);
            camBtn.setMinHeight(dp(34));
            camBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
            camBtn.setBackground(ModxTheme.withInteractiveRipple(
                    getContext,
                    ModxTheme.pillBadgeBg(getContext, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT)),
                    ModxTheme.withAlpha(COLOR_ACCENT, 0x24),
                    ModxTheme.RADIUS_DP));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT);
            cLp.setMargins(0, dp(8), 0, 0);
            camBtn.setLayoutParams(cLp);
            camBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    selectTabByName("Camera");
                }
            });
            bodyWrap.addView(camBtn);
        }

        addPressAnim(headRow);
        headRow.setOnClickListener(new View.OnClickListener() {
            boolean open = false;
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                open = !open;
                chevIv.animate().rotation(open ? 180f : 0f).setDuration(200).start();
                animateSection(bodyWrap, open);
            }
        });

        accordion.addView(headRow);
        accordion.addView(bodyWrap);
        linLayout.addView(accordion);
    }

    private void TextView(LinearLayout linLayout, String text) {
        TextView(linLayout, -1, text, false);
    }

    private void TextView(LinearLayout linLayout, int featNum, String text, boolean small) {
        if (featNum == 992) {
            LinearLayout accordion = new LinearLayout(getContext);
            accordion.setOrientation(LinearLayout.VERTICAL);
            accordion.setLayoutParams(rowLp(6, 4, 6, 4));
            accordion.setBackground(ModxTheme.cardSurface(getContext, ModxTheme.LINE));

            LinearLayout headRow = new LinearLayout(getContext);
            headRow.setOrientation(LinearLayout.HORIZONTAL);
            headRow.setGravity(Gravity.CENTER_VERTICAL);
            headRow.setMinimumHeight(dp(48));
            headRow.setPadding(dp(12), dp(12), dp(12), dp(12));
            headRow.setBackground(ModxTheme.withInteractiveRipple(
                    getContext,
                    ModxTheme.roundRect(getContext, Color.TRANSPARENT, 0, 0f, ModxTheme.RADIUS_DP),
                    ModxTheme.withAlpha(COLOR_ACCENT, 0x1A), ModxTheme.RADIUS_DP));

            ImageView infoIv = new ImageView(getContext);
            infoIv.setImageDrawable(ModxIcons.info(ModxTheme.INFO, dp(16)));
            LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(16), dp(16));
            iLp.setMargins(0, 0, dp(8), 0);
            infoIv.setLayoutParams(iLp);

            LinearLayout textCol = new LinearLayout(getContext);
            textCol.setOrientation(LinearLayout.VERTICAL);
            textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
            textCol.setPadding(0, 0, dp(8), 0);

            TextView headTitle = new TextView(getContext);
            headTitle.setText("What do the modes do?");
            headTitle.setTextColor(ModxTheme.FG);
            headTitle.setTypeface(fontBold);
            headTitle.setTextSize(14f);
            headTitle.setSingleLine(true);
            headTitle.setMaxLines(1);
            headTitle.setEllipsize(TextUtils.TruncateAt.END);
            headTitle.setIncludeFontPadding(false);

            TextView headSub = new TextView(getContext);
            headSub.setText("Simple, Max & Ultra Max features");
            headSub.setTextColor(ModxTheme.MUTED);
            headSub.setTypeface(fontRegular);
            headSub.setTextSize(12f);
            headSub.setSingleLine(true);
            headSub.setMaxLines(1);
            headSub.setEllipsize(TextUtils.TruncateAt.END);
            headSub.setIncludeFontPadding(false);
            headSub.setPadding(0, dp(2), 0, 0);

            textCol.addView(headTitle);
            textCol.addView(headSub);

            final ImageView chevIv = new ImageView(getContext);
            chevIv.setImageDrawable(ModxIcons.chevronDown(ModxTheme.SUBTLE, dp(16)));
            chevIv.setLayoutParams(new LinearLayout.LayoutParams(dp(16), dp(16)));

            headRow.addView(infoIv);
            headRow.addView(textCol);
            headRow.addView(chevIv);

            final LinearLayout bodyWrap = new LinearLayout(getContext);
            mDragIgnoredViews.put(bodyWrap, Boolean.TRUE);
            mModeDetailsBodyWrap = bodyWrap;
            bodyWrap.setOrientation(LinearLayout.VERTICAL);
            bodyWrap.setVisibility(View.GONE);
            bodyWrap.setPadding(dp(12), 0, dp(12), dp(12));
            rebuildModeDetailsBody(bodyWrap);

            addPressAnim(headRow);
            headRow.setOnClickListener(new View.OnClickListener() {
                boolean open = false;
                @Override
                public void onClick(View v) {
                    ModxTheme.hapticTap(v);
                    open = !open;
                    chevIv.animate().rotation(open ? 180f : 0f).setDuration(200).start();
                    animateSection(bodyWrap, open);
                }
            });

            accordion.addView(headRow);
            accordion.addView(bodyWrap);
            linLayout.addView(accordion);
            return;
        }

        if (featNum == 993 || featNum == 996) {
            addCollapsibleDetailsCard(linLayout, "Details", null, cleanDetailNoteText(text), featNum == 993);
            return;
        }

        TextView textView = new TextView(getContext);
        textView.setText(Html.fromHtml(text));
        textView.setTextColor(ModxTheme.MUTED);
        textView.setTypeface(fontRegular);
        textView.setTextSize(small ? 12f : 14f);
        textView.setSingleLine(true);
        textView.setMaxLines(1);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setPadding(dp(12), dp(6), dp(12), dp(6));
        linLayout.addView(textView);
    }

    private void WebTextView(LinearLayout linLayout, String text) {
        WebView wView = new WebView(getContext);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            wView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                    ViewParent parent = view.getParent();
                    if (parent instanceof ViewGroup) {
                        ((ViewGroup) parent).removeView(view);
                    }
                    view.destroy();
                    return true;
                }
            });
        }
        wView.loadData(text, "text/html", "utf-8");
        wView.setBackgroundColor(0x00000000);
        wView.setPadding(0, dp(4), 0, dp(4));
        wView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        linLayout.addView(wView);
    }

    /**
     * Live preview — applies accent tokens in-place without rebuilding views or writing to disk.
     */
    private void applyMenuColorLive(int baseColor) {
        int safeColor = ensureReadableAccent(baseColor);
        COLOR_ACCENT   = safeColor;
        COLOR_ACCENT_2 = ModxTheme.accentPress(safeColor);
        COLOR_ACCENT_3 = ModxTheme.accentHover(safeColor);
        TEXT_COLOR = safeColor;
        BTN_COLOR  = safeColor;
        BTN_GRAD_1 = safeColor;
        BTN_GRAD_2 = COLOR_ACCENT_2;
        SeekBarColor = safeColor;
        SeekBarProgressColor = safeColor;
        CheckBoxColor = safeColor;
        RadioColor    = safeColor;
        ToggleON      = safeColor;
        BtnON         = safeColor;
        NumberTxtColor = ModxTheme.hex6(safeColor);

        updateHeaderColors();

        if (resizeHandle != null) {
            resizeHandle.setColors(ModxTheme.withAlpha(ModxTheme.SUBTLE, 0x99), COLOR_ACCENT);
        }

        for (TabHolder h : tabHolders) styleTab(h, isTabSelected(h));

        updateThemedControlsInPlace();
    }

    private void updateThemedControlsInPlace() {
        if (mMenuColorDot != null || mMenuColorHex != null) {
            applyMenuColorRowStyle(mMenuColorDot, mMenuColorHex, COLOR_ACCENT);
        }
        for (ToggleHolder th : mToggles.values()) {
            if (th.toggle != null) {
                th.toggle.setColors(COLOR_ACCENT, COLOR_ACCENT_3, COLOR_TRACK);
            }
            if (th.state != null && th.state[0]) {
                int stroke = ModxTheme.accentLine(ToggleON);
                if (th.rowBg != null) {
                    th.rowBg.setStroke(Math.max(1, dp(1)), stroke);
                }
                if (th.pressedBg != null) {
                    th.pressedBg.setStroke(Math.max(1, dp(1)), stroke);
                }
            }
        }
        for (ModeButtonHolder mh : mModeButtons.values()) {
            if (mh != null && mh.state != null) {
                applyModeCardStyle(mh, mh.state[0]);
            }
        }
        for (OtherButtonOnOffHolder oh : mOtherButtonOnOffs.values()) {
            if (oh != null && oh.button != null && oh.state != null) {
                applyOnOffStyle(oh.button, oh.name, oh.state[0]);
            }
        }
        for (SeekBarHolder sb : mSeekBars.values()) {
            if (sb.trackDrawable != null) {
                sb.trackDrawable.setColors(COLOR_ACCENT, COLOR_ACCENT_3);
            }
            if (sb.thumbCore != null) {
                sb.thumbCore.setStroke(Math.max(2, dp(2)), COLOR_ACCENT);
            }
            if (sb.seekBar != null) {
                sb.seekBar.invalidate();
            }
            if (sb.chip != null) {
                sb.chip.setTextColor(COLOR_ACCENT);
                sb.chip.setBackground(ModxTheme.pillBadgeBg(
                        getContext, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT)));
            }
        }
        for (SpinnerHolder sp : mSpinners.values()) {
            if (sp.chevIcon != null) {
                sp.chevIcon.setColor(COLOR_ACCENT);
            }
            if (sp.dropdownList != null) {
                sp.dropdownList.setBackground(ModxTheme.roundRect(
                        getContext, ModxTheme.SURFACE, ModxTheme.LINE, 1f, ModxTheme.RADIUS_DP));
                for (int j = 0; j < sp.dropdownList.getChildCount(); j++) {
                    View child = sp.dropdownList.getChildAt(j);
                    if (child instanceof TextView) {
                        TextView tv = (TextView) child;
                        if (j == sp.currentIdx) {
                            tv.setTextColor(COLOR_ACCENT);
                            tv.setBackground(ModxTheme.roundRect(getContext, ModxTheme.accentSoft(COLOR_ACCENT), 0, 0f, ModxTheme.RADIUS_DP));
                        } else {
                            tv.setTextColor(ModxTheme.FG);
                            tv.setBackground(null);
                        }
                    }
                }
            }
        }
        for (CheckBoxHolder cb : mCheckBoxes.values()) {
            if (cb.checkBox != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    cb.checkBox.setButtonTintList(ColorStateList.valueOf(CheckBoxColor));
                }
                if (cb.checkBox.isChecked()) {
                    int stroke = ModxTheme.accentLine(CheckBoxColor);
                    if (cb.bg != null) {
                        cb.bg.setStroke(Math.max(1, dp(1)), stroke);
                    }
                    if (cb.pressedBg != null) {
                        cb.pressedBg.setStroke(Math.max(1, dp(1)), stroke);
                    }
                }
            }
        }
        for (RadioGroupHolder rg : mRadioGroups.values()) {
            if (rg.radioGroup != null) {
                for (int i = 0; i < rg.radioGroup.getChildCount(); i++) {
                    View c = rg.radioGroup.getChildAt(i);
                    if (c instanceof RadioButton && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        ((RadioButton) c).setButtonTintList(ColorStateList.valueOf(RadioColor));
                    }
                }
            }
            if (rg.titleView != null && rg.selectedName != null) {
                rg.titleView.setText(Html.fromHtml(rg.featName + ": <font color='" + NumberTxtColor + "'>"
                        + TextUtils.htmlEncode(rg.selectedName) + "</font>"));
            }
        }
        updateInputHoldersTheme(mInputNums);
        updateInputHoldersTheme(mInputLNums);
        updateInputHoldersTheme(mInputTexts);

        for (TextView catTv : mCategoryViews) {
            if (catTv != null) {
                catTv.setTextColor(ModxTheme.SUBTLE);
            }
        }
        for (View div : mCategoryLines) {
            if (div != null) {
                div.setBackgroundColor(ModxTheme.HAIRLINE);
            }
        }
        for (CollapseHolder ch : mCollapseHolders) {
            if (ch.headRow != null) {
                ch.headRow.setBackground(ModxTheme.withInteractiveRipple(
                        getContext, ModxTheme.cardInteractiveSurface(getContext, ModxTheme.LINE),
                        ModxTheme.withAlpha(COLOR_ACCENT, 0x1A), ModxTheme.RADIUS_DP));
            }
            if (ch.titleView != null) {
                ch.titleView.setTextColor(ModxTheme.FG);
            }
            if (ch.chevIcon != null) {
                ch.chevIcon.setColor(COLOR_ACCENT);
            }
        }
        for (Button lb : mLinkButtons) {
            if (lb != null) {
                lb.setTextColor(COLOR_ACCENT);
                lb.setBackground(ModxTheme.withInteractiveRipple(
                        getContext,
                        ModxTheme.pillBadgeBg(getContext, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT)),
                        ModxTheme.withAlpha(COLOR_ACCENT, 0x24),
                        ModxTheme.RADIUS_DP));
                lb.setCompoundDrawablesWithIntrinsicBounds(
                        null, null, ModxIcons.externalLink(COLOR_ACCENT, dp(15)), null);
            }
        }
        if (mModeDetailsBodyWrap != null) {
            rebuildModeDetailsBody(mModeDetailsBodyWrap);
        }
        for (TextView btn : mInfoCardAccentViews) {
            if (btn != null) {
                btn.setTextColor(COLOR_ACCENT);
                btn.setBackground(ModxTheme.withInteractiveRipple(
                        getContext,
                        ModxTheme.pillBadgeBg(getContext, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT)),
                        ModxTheme.withAlpha(COLOR_ACCENT, 0x24),
                        ModxTheme.RADIUS_DP));
            }
        }
        if (mMenuTeleportPad != null) {
            mMenuTeleportPad.setAccentColor(COLOR_ACCENT);
        }
    }

    private void updateInputHoldersTheme(HashMap<Integer, InputHolder> map) {
        for (InputHolder ih : map.values()) {
            if (ih.button != null) {
                ih.button.setText(Html.fromHtml(ih.featName + ": <font color='" + NumberTxtColor + "'>"
                        + TextUtils.htmlEncode(ih.currentValueText != null ? ih.currentValueText : "") + "</font>"));
            }
        }
    }

    private void resetMenuColorToDefaultInPlace() {
        onUserEditedWhileUndoPending();
        int defAccent = ensureReadableAccent(FeatureStateStore.DEFAULT_MENU_COLOR);
        mCurrentHueF = getHueFromColor(defAccent);
        applyMenuColorLive(defAccent);
        Preferences.setMenuAccentColor(defAccent);
        showMenuToast(Preferences.isSaveEnabled() ? "Menu color reset & saved" : "Menu color reset");
    }

    /**
     * Commit — Apply button commits theme in-place and persists if Save is enabled.
     */
    private void applyMenuColor(final int baseColor) {
        onUserEditedWhileUndoPending();
        int safeAccent = ensureReadableAccent(baseColor);
        mCurrentHueF = getHueFromColor(safeAccent);
        applyMenuColorLive(safeAccent);
        Preferences.recordMenuColorUsed(safeAccent);
        Preferences.setMenuAccentColor(safeAccent);
        showMenuToast(Preferences.isSaveEnabled() ? "Menu color saved" : "Menu color applied");
    }

    private boolean isTabSelected(TabHolder h) {
        for (TabHolder t : tabHolders) {
            LinearLayout catView = categoryViewsMap.get(t.name);
            if (catView != null && catView.getParent() == contentLayout) {
                return t == h;
            }
        }
        return false;
    }

    /**
     * Header (ModX Lab / status dot / gear / footer buttons) live token update.
     */
    private void updateHeaderColors() {
        ModxTheme.MenuScaleTokens tokens = ensureScaleTokens();
        if (mTitleView != null) {
            mTitleView.setTextColor(ModxTheme.FG);
        }
        if (mFocusLogoBox != null) {
            mFocusLogoBox.setBackground(
                    ModxTheme.pillBadgeBg(getContext, ModxTheme.SURFACE, ModxTheme.CONTROL_STROKE));
        }
        if (mFocusLogoView != null) {
            mFocusLogoView.setTextColor(COLOR_ACCENT);
        }
        updateHeaderWaveState();
        if (mTitleDot != null) {
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(ModxTheme.SUCCESS);
            mTitleDot.setBackground(dotBg);
        }
        if (mSubTitleView != null) {
            mSubTitleView.setTextColor(ModxTheme.MUTED);
        }

        if (mSettingsBox != null) {
            mSettingsBox.setBackground(ModxTheme.ghostIconBg(getContext, COLOR_ACCENT));
        }
        if (mSettingsIcon != null) {
            mSettingsIcon.setImageDrawable(ModxIcons.settings(COLOR_ACCENT, tokens.gearIconPx));
        }

        if (mResetSizeIcon != null) {
            mResetSizeIcon.setImageDrawable(ModxIcons.refreshCw(COLOR_ACCENT, dp(18)));
        }
        if (mResetTabOrderIcon != null) {
            mResetTabOrderIcon.setImageDrawable(ModxIcons.rotateCcw(COLOR_ACCENT, dp(18)));
        }
        if (mShowTutorialIcon != null) {
            mShowTutorialIcon.setImageDrawable(ModxIcons.info(COLOR_ACCENT, dp(18)));
        }

        if (mFocusToggleBtn != null) {
            mFocusToggleBtn.setBackground(ModxTheme.floatingIconBg(getContext, COLOR_ACCENT));
        }
        if (mFocusToggleIcon != null) {
            int toggleIconPx = (tokens.sizeClass == ModxTheme.SizeClass.MINI) ? dp(13)
                    : ((tokens.sizeClass == ModxTheme.SizeClass.COMPACT) ? dp(14) : dp(16));
            mFocusToggleIcon.setImageDrawable(ModxIcons.maximize2(COLOR_ACCENT, toggleIconPx));
        }
        if (mFocusMiniPill != null) {
            mFocusMiniPill.setBackground(
                    ModxTheme.pillBadgeBg(getContext, ModxTheme.SURFACE, ModxTheme.CONTROL_STROKE));
        }
        if (mFocusPillGripIcon != null) {
            mFocusPillGripIcon.setImageDrawable(ModxIcons.gripVertical(ModxTheme.MUTED, dp(18)));
        }
        if (mFocusPillExitBtn != null) {
            mFocusPillExitBtn.setBackground(ModxTheme.withInteractiveRipple(
                    getContext, ModxTheme.transparentBg(), ModxTheme.withAlpha(COLOR_ACCENT, 0x26), ModxTheme.RADIUS_DP));
        }
        if (mFocusPillExitIcon != null) {
            mFocusPillExitIcon.setImageDrawable(ModxIcons.minimize2(COLOR_ACCENT, dp(18)));
        }
        if (mFocusPillMinIcon != null) {
            mFocusPillMinIcon.setImageDrawable(ModxIcons.minimize(ModxTheme.MUTED, dp(18)));
        }
        if (mFocusPillHideBtn != null) {
            mFocusPillHideBtn.setBackground(ModxTheme.withInteractiveRipple(
                    getContext, ModxTheme.transparentBg(), ModxTheme.withAlpha(ModxTheme.DANGER, 0x26), ModxTheme.RADIUS_DP));
        }
        if (mFocusPillHideIcon != null) {
            mFocusPillHideIcon.setImageDrawable(ModxIcons.power(ModxTheme.MUTED, dp(18)));
        }
        if (mFocusPillHideProgress != null) {
            mFocusPillHideProgress.setBackgroundColor(COLOR_ACCENT);
        }
        if (mFocusTopFade != null) {
            mFocusTopFade.invalidate();
        }
        if (mUndoBtnView != null) {
            mUndoBtnView.setTextColor(COLOR_ACCENT);
            mUndoBtnView.setBackground(ModxTheme.withInteractiveRipple(
                    getContext,
                    ModxTheme.pillBadgeBg(getContext, ModxTheme.accentSoft(COLOR_ACCENT), ModxTheme.accentLine(COLOR_ACCENT)),
                    ModxTheme.withAlpha(COLOR_ACCENT, 0x24),
                    ModxTheme.RADIUS_DP));
        }
        if (mUndoProgressView != null) {
            mUndoProgressView.setBackgroundColor(COLOR_ACCENT);
        }

        if (mMinimizeBtn != null) {
            mMinimizeBtn.setBackground(ModxTheme.secondaryButtonBg(getContext));
        }
        if (mMinimizeLabel != null) {
            mMinimizeLabel.setTextColor(ModxTheme.FG);
        }
        if (mMinimizeIcon != null) {
            mMinimizeIcon.setImageDrawable(ModxIcons.minimize(ModxTheme.MUTED, tokens.footerBtnIconPx));
        }

        if (mHideBtn != null) {
            mHideBtn.setBackground(ModxTheme.secondaryButtonBg(getContext));
        }
        if (mHideLabel != null) {
            mHideLabel.setTextColor(ModxTheme.FG);
        }
        if (mHideIcon != null) {
            mHideIcon.setImageDrawable(ModxIcons.power(ModxTheme.MUTED, tokens.footerBtnIconPx));
        }
        if (mHideHoldProgress != null) {
            mHideHoldProgress.setBackgroundColor(COLOR_ACCENT);
        }

        if (mShimmerViewRef != null) {
            mShimmerViewRef.setBackgroundColor(ModxTheme.LINE);
        }
        if (sidebarDivider != null) {
            sidebarDivider.setBackgroundColor(ModxTheme.LINE);
        }
        if (mBottomDivider != null) {
            mBottomDivider.setBackgroundColor(ModxTheme.LINE);
        }
        if (sidebarScroll instanceof SlimScrollView) {
            ((SlimScrollView) sidebarScroll).setAccentColor(COLOR_ACCENT);
        }
        if (contentScrollView instanceof SlimScrollView) {
            ((SlimScrollView) contentScrollView).setAccentColor(COLOR_ACCENT);
        }
    }

// ================================================================
// Hue Ring View (strict ring hit-test, zero onDraw allocations)
// ================================================================
private static class ColorWheelView extends View {
    interface Listener {
        void onHueChanged(float hueDegrees, boolean fromCancel);
    }

    private static final int[] HUE_RING_COLORS = new int[13];
    static {
        float[] tmp = new float[]{ 0f, 1f, 1f };
        for (int i = 0; i <= 12; i++) {
            tmp[0] = (i == 12) ? 0f : (i * 30f);
            HUE_RING_COLORS[i] = Color.HSVToColor(tmp);
        }
    }

    private final Paint ringPaint       = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerPaint     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerWhitePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerDarkPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] markerHsv = new float[]{ 0f, 1f, 1f };

    private final float density;
    private SweepGradient sweepShader;
    private float cx, cy, outerR, ringWidth, ringMidR, innerR, swatchR, hitInnerR, hitOuterR;
    private float currentHue = 145f;
    private float preDragHue = 145f;
    private int previewColor = ModxTheme.ACCENT;
    private int lastHapticStep = -1;
    private boolean dragging = false;
    private Listener listener;

    ColorWheelView(Context ctx, float initialHue, int initialColor) {
        super(ctx);
        this.density = safeDisplayMetrics(ctx).density;
        this.currentHue = normalizeHue(initialHue);
        this.previewColor = 0xFF000000 | initialColor;
        setHapticFeedbackEnabled(true);

        ringPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.2f * density);
        borderPaint.setColor(ModxTheme.withAlpha(ModxTheme.SURFACE, 0xCC));

        centerPaint.setStyle(Paint.Style.FILL);
        centerRingPaint.setStyle(Paint.Style.STROKE);
        centerRingPaint.setStrokeWidth(1.5f * density);
        centerRingPaint.setColor(ModxTheme.withAlpha(ModxTheme.FG, 0x44));

        markerFillPaint.setStyle(Paint.Style.FILL);
        markerWhitePaint.setStyle(Paint.Style.STROKE);
        markerWhitePaint.setStrokeWidth(2.6f * density);
        markerWhitePaint.setColor(ModxTheme.FG);

        markerDarkPaint.setStyle(Paint.Style.STROKE);
        markerDarkPaint.setStrokeWidth(1.4f * density);
        markerDarkPaint.setColor(ModxTheme.withAlpha(ModxTheme.SURFACE, 0xDD));
    }

    private static float normalizeHue(float h) {
        float r = h % 360f;
        return (r < 0f) ? (r + 360f) : r;
    }

    void setListener(Listener l) {
        this.listener = l;
    }

    void setState(float hue, int previewColor) {
        this.currentHue = normalizeHue(hue);
        this.previewColor = 0xFF000000 | previewColor;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        cx = w * 0.5f;
        cy = h * 0.5f;
        outerR = Math.min(w, h) * 0.5f - 10f * density;
        if (outerR < 24f * density) outerR = 24f * density;
        ringWidth = Math.max(22f * density, Math.min(28f * density, outerR * 0.27f));
        ringPaint.setStrokeWidth(ringWidth);
        ringMidR = outerR - ringWidth * 0.5f;
        innerR = outerR - ringWidth;
        swatchR = Math.max(0f, innerR - 9f * density);

        // Strict hit band around the ring only (ignores center swatch & outside dead zones)
        hitInnerR = Math.max(swatchR + 2f * density, innerR - 6f * density);
        hitOuterR = outerR + 8f * density;

        sweepShader = new SweepGradient(cx, cy, HUE_RING_COLORS, null);
        ringPaint.setShader(sweepShader);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (sweepShader == null || outerR <= 0f) return;

        // 1. Hue Ring
        canvas.drawCircle(cx, cy, ringMidR, ringPaint);
        canvas.drawCircle(cx, cy, outerR, borderPaint);
        canvas.drawCircle(cx, cy, innerR, borderPaint);

        // 2. Center live preview swatch (dead zone for ring touch)
        if (swatchR > 2f * density) {
            centerPaint.setColor(previewColor);
            canvas.drawCircle(cx, cy, swatchR, centerPaint);
            canvas.drawCircle(cx, cy, swatchR, centerRingPaint);
        }

        // 3. Large high-contrast marker on hue ring
        double rad = Math.toRadians(currentHue);
        float mx = cx + (float) Math.cos(rad) * ringMidR;
        float my = cy + (float) Math.sin(rad) * ringMidR;
        float mr = Math.max(9.5f * density, ringWidth * 0.43f);

        markerHsv[0] = currentHue;
        markerHsv[1] = 1f;
        markerHsv[2] = 1f;
        markerFillPaint.setColor(Color.HSVToColor(markerHsv));
        canvas.drawCircle(mx, my, mr, markerFillPaint);
        canvas.drawCircle(mx, my, mr, markerWhitePaint);
        canvas.drawCircle(mx, my, mr + 1.6f * density, markerDarkPaint);
    }

    private float angleFromPoint(float x, float y) {
        float deg = (float) Math.toDegrees(Math.atan2(y - cy, x - cx));
        return normalizeHue(deg);
    }

    private void tickHaptic(boolean force) {
        int step = Math.round(currentHue / 15f);
        if (force || step != lastHapticStep) {
            lastHapticStep = step;
            try {
                performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            } catch (Throwable ignored) { }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                float dx = event.getX() - cx;
                float dy = event.getY() - cy;
                float dist = (float) Math.hypot(dx, dy);
                // Ignore center swatch, gap, and outside corners completely
                if (dist < hitInnerR || dist > hitOuterR) {
                    return false;
                }
                dragging = true;
                preDragHue = currentHue;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                currentHue = angleFromPoint(event.getX(), event.getY());
                tickHaptic(true);
                invalidate();
                if (listener != null) listener.onHueChanged(currentHue, false);
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (!dragging) return false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                currentHue = angleFromPoint(event.getX(), event.getY());
                tickHaptic(false);
                invalidate();
                if (listener != null) listener.onHueChanged(currentHue, false);
                return true;
            }
            case MotionEvent.ACTION_UP: {
                if (!dragging) return false;
                dragging = false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                currentHue = angleFromPoint(event.getX(), event.getY());
                invalidate();
                if (listener != null) listener.onHueChanged(currentHue, false);
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                if (!dragging) return false;
                dragging = false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                currentHue = preDragHue;
                invalidate();
                if (listener != null) listener.onHueChanged(preDragHue, true);
                return true;
            }
        }
        return false;
    }
}

// ================================================================
// 2D Saturation / Brightness Square (zero onDraw allocations)
// ================================================================
private static class SatValSquareView extends View {
    interface Listener {
        void onSatValChanged(float sat, float val, boolean fromCancel);
    }

    private final Paint satPaint           = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valPaint           = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint        = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerFillPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerWhitePaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerDarkPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF boxRect            = new RectF();
    private final float[] tmpHsv           = new float[]{ 0f, 1f, 1f };

    private final float density;
    private final float cornerR;
    private final float pad;
    private LinearGradient horizShader;
    private LinearGradient vertShader;
    private float hue = 145f;
    private float shaderHue = -1f;
    private float sat = 0.72f;
    private float val = 0.86f;
    private float preDragSat = 0.72f;
    private float preDragVal = 0.86f;
    private boolean dragging = false;
    private Listener listener;

    SatValSquareView(Context ctx, float hue, float sat, float val) {
        super(ctx);
        this.density = safeDisplayMetrics(ctx).density;
        this.cornerR = ModxTheme.RADIUS_DP * density;
        this.pad = 10f * density;
        this.hue = hue;
        this.sat = clamp01(sat);
        this.val = clamp01(val);
        setHapticFeedbackEnabled(true);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.2f * density);
        borderPaint.setColor(ModxTheme.LINE_STRONG);

        markerFillPaint.setStyle(Paint.Style.FILL);
        markerWhitePaint.setStyle(Paint.Style.STROKE);
        markerWhitePaint.setStrokeWidth(2.5f * density);
        markerWhitePaint.setColor(ModxTheme.FG);

        markerDarkPaint.setStyle(Paint.Style.STROKE);
        markerDarkPaint.setStrokeWidth(1.4f * density);
        markerDarkPaint.setColor(ModxTheme.withAlpha(ModxTheme.SURFACE, 0xDD));
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    void setListener(Listener l) {
        this.listener = l;
    }

    void setHSV(float h, float s, float v) {
        float nh = ((h % 360f) + 360f) % 360f;
        boolean hueChanged = Math.abs(nh - this.hue) > 0.01f;
        this.hue = nh;
        this.sat = clamp01(s);
        this.val = clamp01(v);
        if (hueChanged) {
            rebuildHorizShader();
        }
        invalidate();
    }

    private void rebuildHorizShader() {
        if (boxRect.width() <= 0f) return;
        tmpHsv[0] = hue;
        tmpHsv[1] = 1f;
        tmpHsv[2] = 1f;
        int pureHue = Color.HSVToColor(tmpHsv);
        horizShader = new LinearGradient(
                boxRect.left, 0f, boxRect.right, 0f,
                0xFFFFFFFF, pureHue, Shader.TileMode.CLAMP);
        satPaint.setShader(horizShader);
        shaderHue = hue;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        boxRect.set(pad, pad, Math.max(pad + 1f, w - pad), Math.max(pad + 1f, h - pad));
        vertShader = new LinearGradient(
                0f, boxRect.top, 0f, boxRect.bottom,
                0x00000000, 0xFF000000, Shader.TileMode.CLAMP);
        valPaint.setShader(vertShader);
        rebuildHorizShader();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (horizShader == null || vertShader == null || boxRect.width() <= 0f) return;
        if (Math.abs(shaderHue - hue) > 0.01f) {
            rebuildHorizShader();
        }

        // Exact HSV rendering via cached White->Hue + Transparent->Black gradients
        canvas.drawRoundRect(boxRect, cornerR, cornerR, satPaint);
        canvas.drawRoundRect(boxRect, cornerR, cornerR, valPaint);
        canvas.drawRoundRect(boxRect, cornerR, cornerR, borderPaint);

        // Large double-bordered marker
        float mx = boxRect.left + sat * boxRect.width();
        float my = boxRect.top + (1f - val) * boxRect.height();
        float mr = 9.5f * density;

        tmpHsv[0] = hue;
        tmpHsv[1] = sat;
        tmpHsv[2] = val;
        markerFillPaint.setColor(Color.HSVToColor(tmpHsv));
        canvas.drawCircle(mx, my, mr, markerFillPaint);
        canvas.drawCircle(mx, my, mr, markerWhitePaint);
        canvas.drawCircle(mx, my, mr + 1.5f * density, markerDarkPaint);
    }

    private void updateFromPoint(float x, float y) {
        float w = boxRect.width();
        float h = boxRect.height();
        if (w <= 0f || h <= 0f) return;
        sat = clamp01((x - boxRect.left) / w);
        val = 1f - clamp01((y - boxRect.top) / h);
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                float x = event.getX();
                float y = event.getY();
                if (x < 0f || x > getWidth() || y < 0f || y > getHeight()) {
                    return false;
                }
                dragging = true;
                preDragSat = sat;
                preDragVal = val;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                try {
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                } catch (Throwable ignored) { }
                updateFromPoint(x, y);
                if (listener != null) listener.onSatValChanged(sat, val, false);
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (!dragging) return false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                updateFromPoint(event.getX(), event.getY());
                if (listener != null) listener.onSatValChanged(sat, val, false);
                return true;
            }
            case MotionEvent.ACTION_UP: {
                if (!dragging) return false;
                dragging = false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                updateFromPoint(event.getX(), event.getY());
                if (listener != null) listener.onSatValChanged(sat, val, false);
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                if (!dragging) return false;
                dragging = false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                sat = preDragSat;
                val = preDragVal;
                invalidate();
                if (listener != null) listener.onSatValChanged(preDragSat, preDragVal, true);
                return true;
            }
        }
        return false;
    }
}

private static class PickerMaxHeightScrollView extends ScrollView {
    private int maxHeightPx;

    PickerMaxHeightScrollView(Context ctx, int maxHeightPx) {
        super(ctx);
        this.maxHeightPx = maxHeightPx;
        setVerticalScrollBarEnabled(false);
        setOverScrollMode(OVER_SCROLL_NEVER);
    }

    void setMaxHeightPx(int maxHeightPx) {
        if (this.maxHeightPx != maxHeightPx) {
            this.maxHeightPx = maxHeightPx;
            requestLayout();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (maxHeightPx > 0) {
            int mode = MeasureSpec.getMode(heightMeasureSpec);
            int size = MeasureSpec.getSize(heightMeasureSpec);
            int capped = (mode == MeasureSpec.UNSPECIFIED)
                    ? maxHeightPx
                    : Math.min(size, maxHeightPx);
            heightMeasureSpec = MeasureSpec.makeMeasureSpec(capped, MeasureSpec.AT_MOST);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }
}

private static final int[] CURATED_ACCENT_PRESETS = ModxTheme.MENU_ACCENT_PRESETS;

private static Integer parseHexColorStrict(String raw) {
    if (raw == null) return null;
    String s = raw.trim();
    if (s.startsWith("#")) s = s.substring(1);
    if (s.length() == 8) {
        s = s.substring(2);
    }
    if (s.length() != 6) return null;
    for (int i = 0; i < 6; i++) {
        char ch = s.charAt(i);
        boolean ok = (ch >= '0' && ch <= '9')
                || (ch >= 'a' && ch <= 'f')
                || (ch >= 'A' && ch <= 'F');
        if (!ok) return null;
    }
    try {
        int rgb = Integer.parseInt(s, 16);
        return 0xFF000000 | rgb;
    } catch (Exception e) {
        return null;
    }
}

private static class SwatchRingHolder {
    final GradientDrawable bg;
    final int color;

    SwatchRingHolder(GradientDrawable bg, int color) {
        this.bg = bg;
        this.color = color;
    }
}

private View makeSwatchItem(final int color, final View.OnClickListener onClick,
                            final ArrayList<SwatchRingHolder> ringsOut) {
    FrameLayout hitBox = new FrameLayout(getContext);
    LinearLayout.LayoutParams hitLp = new LinearLayout.LayoutParams(0, dp(42), 1f);
    hitBox.setLayoutParams(hitLp);
    hitBox.setClickable(true);
    hitBox.setFocusable(true);
    hitBox.setContentDescription("Color " + hex(color));

    View dot = new View(getContext);
    int dotSize = dp(26);
    FrameLayout.LayoutParams dotLp = new FrameLayout.LayoutParams(dotSize, dotSize, Gravity.CENTER);
    dot.setLayoutParams(dotLp);

    GradientDrawable gd = new GradientDrawable();
    gd.setShape(GradientDrawable.OVAL);
    gd.setColor(0xFF000000 | color);
    gd.setStroke(dp(1), ModxTheme.LINE_STRONG);
    dot.setBackground(gd);

    if (ringsOut != null) {
        ringsOut.add(new SwatchRingHolder(gd, 0xFF000000 | color));
    }

    hitBox.addView(dot);
    addPressAnim(hitBox);
    hitBox.setOnClickListener(onClick);
    return hitBox;
}

// ================================================================
// Professional Color Palette Dialog
//  • Preview swatch + #RRGGBB + Original compare chip + Reset
//  • Hue ring (strict hit-test) + 2D S/V square (zero onDraw allocs)
//  • Hex input with validation (overlay + standalone keyboard safe)
//  • 12 curated presets + last 5 recent colors
//  • Live preview (no persist); persist ONLY on Apply (Save-gated)
// ================================================================
private void showMenuColorPickerDialog() {
    if (activeColorPickerDialog != null && activeColorPickerDialog.isShowing()) {
        return;
    }
    mColorPickerOriginalColor = COLOR_ACCENT;

    final AlertDialog[] dialogRef = new AlertDialog[1];
    final float[] curHsv = new float[3];
    Color.colorToHSV(0xFF000000 | COLOR_ACCENT, curHsv);
    final int[] rawPickedHolder = new int[]{ 0xFF000000 | COLOR_ACCENT };
    final boolean[] updatingHex = new boolean[]{ false };

    final int swInit = screenW();
    final int shInit = screenH();
    final boolean isLandscapeInit = (swInit > shInit && swInit >= dp(440));

    final PickerMaxHeightScrollView scroll = new PickerMaxHeightScrollView(getContext, (int) (shInit * 0.88f));

    final LinearLayout box = new LinearLayout(getContext);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setGravity(Gravity.CENTER_HORIZONTAL);
    box.setPadding(dp(16), dp(14), dp(16), dp(14));
    // Prevent Hex EditText from auto-opening keyboard on dialog launch
    box.setFocusable(true);
    box.setFocusableInTouchMode(true);
    box.requestFocus();

    final GradientDrawable boxBg = ModxTheme.roundRect(
            getContext, ModxTheme.CARD, ModxTheme.LINE, 1f, ModxTheme.RADIUS_DP);
    box.setBackground(boxBg);

    // ---- 1. Top Header Bar (Title + Reset button) ----
    LinearLayout headerRow = new LinearLayout(getContext);
    headerRow.setOrientation(LinearLayout.HORIZONTAL);
    headerRow.setGravity(Gravity.CENTER_VERTICAL);
    headerRow.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

    View titleDot = new View(getContext);
    LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(8), dp(8));
    dotLp.setMargins(0, 0, dp(8), 0);
    titleDot.setLayoutParams(dotLp);
    final GradientDrawable titleDotBg = new GradientDrawable();
    titleDotBg.setShape(GradientDrawable.OVAL);
    titleDotBg.setColor(COLOR_ACCENT);
    titleDot.setBackground(titleDotBg);

    final TextView title = new TextView(getContext);
    title.setText("Menu Color Palette");
    title.setTextColor(ModxTheme.FG);
    title.setTypeface(fontBold);
    title.setTextSize(15f);
    title.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

    Button resetBtn = new Button(getContext);
    resetBtn.setText("Reset");
    resetBtn.setAllCaps(false);
    resetBtn.setTypeface(fontMedium);
    resetBtn.setTextSize(11f);
    resetBtn.setTextColor(ModxTheme.FG);
    resetBtn.setMinHeight(dp(34));
    resetBtn.setMinimumHeight(dp(34));
    resetBtn.setMinWidth(0);
    resetBtn.setMinimumWidth(0);
    resetBtn.setPadding(dp(12), dp(4), dp(12), dp(4));
    resetBtn.setBackground(ModxTheme.secondaryButtonBg(getContext));
    flatten(resetBtn);
    addPressAnim(resetBtn);

    headerRow.addView(titleDot);
    headerRow.addView(title);
    headerRow.addView(resetBtn);
    box.addView(headerRow);

    // ---- 2. Large Preview Swatch Banner ----
    LinearLayout previewBanner = new LinearLayout(getContext);
    previewBanner.setOrientation(LinearLayout.HORIZONTAL);
    previewBanner.setGravity(Gravity.CENTER_VERTICAL);
    previewBanner.setPadding(dp(12), dp(10), dp(12), dp(10));
    LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
    prevLp.setMargins(0, dp(10), 0, dp(10));
    previewBanner.setLayoutParams(prevLp);

    final GradientDrawable previewBg = new GradientDrawable();
    previewBg.setCornerRadius(dpf(ModxTheme.RADIUS_DP));
    previewBg.setColor(rawPickedHolder[0]);
    previewBg.setStroke(dp(1), ModxTheme.LINE_STRONG);
    previewBanner.setBackground(previewBg);

    LinearLayout previewTextCol = new LinearLayout(getContext);
    previewTextCol.setOrientation(LinearLayout.VERTICAL);
    previewTextCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

    final TextView previewHexTv = new TextView(getContext);
    previewHexTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
    previewHexTv.setTextSize(15f);
    previewHexTv.setText(hex(rawPickedHolder[0]));
    previewHexTv.setTextColor(ModxTheme.onAccent(rawPickedHolder[0]));

    final TextView previewSubTv = new TextView(getContext);
    previewSubTv.setTypeface(fontRegular);
    previewSubTv.setTextSize(10f);
    previewSubTv.setText("Live Preview");
    previewSubTv.setTextColor(ModxTheme.withAlpha(ModxTheme.onAccent(rawPickedHolder[0]), 0xCC));

    previewTextCol.addView(previewHexTv);
    previewTextCol.addView(previewSubTv);

    // Original color compare chip (tap to jump back to original without closing)
    LinearLayout origChip = new LinearLayout(getContext);
    origChip.setOrientation(LinearLayout.HORIZONTAL);
    origChip.setGravity(Gravity.CENTER_VERTICAL);
    origChip.setPadding(dp(8), dp(5), dp(8), dp(5));
    origChip.setBackground(ModxTheme.withInteractiveRipple(
            getContext,
            ModxTheme.roundRect(getContext,
                    ModxTheme.withAlpha(ModxTheme.SURFACE, 0xCC),
                    ModxTheme.withAlpha(ModxTheme.FG, 0x44),
                    1f, ModxTheme.RADIUS_DP),
            ModxTheme.withAlpha(ModxTheme.FG, 0x26),
            ModxTheme.RADIUS_DP));
    origChip.setClickable(true);
    origChip.setFocusable(true);

    View origDot = new View(getContext);
    origDot.setLayoutParams(new LinearLayout.LayoutParams(dp(14), dp(14)));
    GradientDrawable origDotBg = new GradientDrawable();
    origDotBg.setShape(GradientDrawable.OVAL);
    origDotBg.setColor(mColorPickerOriginalColor);
    origDotBg.setStroke(dp(1), ModxTheme.FG);
    origDot.setBackground(origDotBg);

    TextView origLbl = new TextView(getContext);
    origLbl.setText("Orig");
    origLbl.setTextColor(ModxTheme.FG);
    origLbl.setTypeface(fontMedium);
    origLbl.setTextSize(10f);
    LinearLayout.LayoutParams origLblLp = new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT);
    origLblLp.setMargins(dp(5), 0, 0, 0);
    origLbl.setLayoutParams(origLblLp);

    origChip.addView(origDot);
    origChip.addView(origLbl);
    addPressAnim(origChip);

    previewBanner.addView(previewTextCol);
    previewBanner.addView(origChip);
    box.addView(previewBanner);

    // ---- 3. Hue Ring + S/V Square ----
    int wheelSize = isLandscapeInit
            ? Math.min(dp(168), Math.max(dp(136), shInit - dp(180)))
            : Math.min(dp(196), Math.max(dp(150), Math.min(swInit - dp(100), (int) (shInit * 0.30f))));

    final ColorWheelView wheel = new ColorWheelView(getContext, curHsv[0], rawPickedHolder[0]);
    LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(wheelSize, wheelSize);
    wlp.gravity = Gravity.CENTER;
    wheel.setLayoutParams(wlp);

    final SatValSquareView svSquare = new SatValSquareView(getContext, curHsv[0], curHsv[1], curHsv[2]);
    int svHeight = isLandscapeInit ? dp(116) : Math.min(dp(116), Math.max(dp(88), (int) (shInit * 0.16f)));
    LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(MATCH_PARENT, svHeight);
    if (!isLandscapeInit) {
        svLp.setMargins(0, dp(6), 0, 0);
    }
    svSquare.setLayoutParams(svLp);

    // ---- 4. Hex Input + Validation ----
    LinearLayout hexContainer = new LinearLayout(getContext);
    hexContainer.setOrientation(LinearLayout.VERTICAL);
    LinearLayout.LayoutParams hexContLp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
    hexContLp.setMargins(0, dp(8), 0, 0);
    hexContainer.setLayoutParams(hexContLp);

    LinearLayout hexRow = new LinearLayout(getContext);
    hexRow.setOrientation(LinearLayout.HORIZONTAL);
    hexRow.setGravity(Gravity.CENTER_VERTICAL);

    TextView hexLabel = new TextView(getContext);
    hexLabel.setText("HEX");
    hexLabel.setTextColor(ModxTheme.MUTED);
    hexLabel.setTypeface(fontBold);
    hexLabel.setTextSize(11f);
    hexLabel.setPadding(0, 0, dp(10), 0);

    final EditText hexInput = new EditText(getContext);
    hexInput.setTextColor(ModxTheme.FG);
    hexInput.setHintTextColor(ModxTheme.SUBTLE);
    hexInput.setHint(ModxTheme.hex6(ModxTheme.ACCENT));
    hexInput.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
    hexInput.setTextSize(13f);
    hexInput.setSingleLine(true);
    hexInput.setMinHeight(dp(42));
    hexInput.setPadding(dp(12), dp(8), dp(12), dp(8));
    hexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
    hexInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
    hexInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(9)});
    hexInput.setHighlightColor(ModxTheme.accentFocusRing(COLOR_ACCENT));
    final GradientDrawable hexInputBg = ModxTheme.roundRect(
            getContext, ModxTheme.INPUT, ModxTheme.LINE_STRONG, 1f, ModxTheme.RADIUS_DP);
    hexInput.setBackground(hexInputBg);
    hexInput.setText(hex(rawPickedHolder[0]));
    hexInput.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

    final TextView hexErrorTv = new TextView(getContext);
    hexErrorTv.setTextColor(ModxTheme.DANGER);
    hexErrorTv.setTypeface(fontRegular);
    hexErrorTv.setTextSize(10f);
    hexErrorTv.setPadding(dp(2), dp(3), 0, 0);
    hexErrorTv.setVisibility(View.GONE);

    hexRow.addView(hexLabel);
    hexRow.addView(hexInput);
    hexContainer.addView(hexRow);
    hexContainer.addView(hexErrorTv);

    if (isLandscapeInit) {
        LinearLayout pickerArea = new LinearLayout(getContext);
        pickerArea.setOrientation(LinearLayout.HORIZONTAL);
        pickerArea.setGravity(Gravity.CENTER_VERTICAL);
        pickerArea.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

        LinearLayout rightCol = new LinearLayout(getContext);
        rightCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rcLp = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
        rcLp.setMargins(dp(12), 0, 0, 0);
        rightCol.setLayoutParams(rcLp);
        rightCol.addView(svSquare);
        rightCol.addView(hexContainer);

        pickerArea.addView(wheel);
        pickerArea.addView(rightCol);
        box.addView(pickerArea);
    } else {
        box.addView(wheel);
        box.addView(svSquare);
        box.addView(hexContainer);
    }

    // Track swatch rings so active color highlights immediately
    final ArrayList<SwatchRingHolder> allSwatchRings = new ArrayList<SwatchRingHolder>();
    final Button okBtn = dialogButton("Apply", true);

    final Runnable[] syncUiRunnable = new Runnable[1];
    syncUiRunnable[0] = new Runnable() {
        @Override
        public void run() {
            int raw = rawPickedHolder[0];
            int safe = ensureReadableAccent(raw);
            int onPreview = ModxTheme.onAccent(raw);

            previewBg.setColor(raw);
            previewHexTv.setText(hex(raw));
            previewHexTv.setTextColor(onPreview);
            if (safe != raw) {
                previewSubTv.setText("Adjusted for readability: " + hex(safe));
            } else {
                previewSubTv.setText("Live Preview");
            }
            previewSubTv.setTextColor(ModxTheme.withAlpha(onPreview, 0xCC));

            boxBg.setStroke(dp(1), ModxTheme.accentLine(safe));
            titleDotBg.setColor(safe);

            okBtn.setBackground(ModxTheme.primaryButtonBg(getContext, safe));
            okBtn.setTextColor(ModxTheme.onAccent(safe));

            if (!hexInput.hasFocus()) {
                updatingHex[0] = true;
                hexInput.setText(hex(raw));
                hexInput.setSelection(hexInput.getText().length());
                updatingHex[0] = false;
                hexErrorTv.setVisibility(View.GONE);
                hexInputBg.setStroke(dp(1), ModxTheme.LINE_STRONG);
            }

            for (int i = 0; i < allSwatchRings.size(); i++) {
                SwatchRingHolder h = allSwatchRings.get(i);
                boolean match = (h.color == raw || h.color == safe);
                h.bg.setStroke(dp(match ? 2 : 1), match ? ModxTheme.FG : ModxTheme.LINE_STRONG);
            }

            // Live preview across the menu (never persists)
            mCurrentHueF = curHsv[0];
            applyMenuColorLive(safe);
        }
    };

    // Wheel & S/V square listeners
    wheel.setListener(new ColorWheelView.Listener() {
        @Override
        public void onHueChanged(float hueDegrees, boolean fromCancel) {
            curHsv[0] = hueDegrees;
            rawPickedHolder[0] = 0xFF000000 | Color.HSVToColor(curHsv);
            svSquare.setHSV(curHsv[0], curHsv[1], curHsv[2]);
            wheel.setState(curHsv[0], rawPickedHolder[0]);
            if (hexInput.hasFocus()) hexInput.clearFocus();
            syncUiRunnable[0].run();
        }
    });

    svSquare.setListener(new SatValSquareView.Listener() {
        @Override
        public void onSatValChanged(float sat, float val, boolean fromCancel) {
            curHsv[1] = sat;
            curHsv[2] = val;
            rawPickedHolder[0] = 0xFF000000 | Color.HSVToColor(curHsv);
            wheel.setState(curHsv[0], rawPickedHolder[0]);
            if (hexInput.hasFocus()) hexInput.clearFocus();
            syncUiRunnable[0].run();
        }
    });

    // Hex input click/focus/watcher
    hexInput.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            hexInput.requestFocus();
            try {
                InputMethodManager imm = (InputMethodManager) getContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(hexInput, InputMethodManager.SHOW_IMPLICIT);
            } catch (Throwable ignored) { }
        }
    });

    hexInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
        @Override
        public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                Integer parsed = parseHexColorStrict(hexInput.getText().toString());
                if (parsed == null) {
                    hexErrorTv.setText("Enter 6 hex digits (e.g. " + ModxTheme.hex6(ModxTheme.ACCENT) + ")");
                    hexErrorTv.setVisibility(View.VISIBLE);
                    hexInputBg.setStroke(dp(1), ModxTheme.LINE_STRONG);
                } else {
                    hexInput.clearFocus();
                    box.requestFocus();
                    syncUiRunnable[0].run();
                    try {
                        InputMethodManager imm = (InputMethodManager) getContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) imm.hideSoftInputFromWindow(hexInput.getWindowToken(), 0);
                    } catch (Throwable ignored) { }
                }
                return true;
            }
            return false;
        }
    });

    hexInput.addTextChangedListener(new TextWatcher() {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
        @Override
        public void afterTextChanged(Editable s) {
            if (updatingHex[0]) return;
            String txt = s.toString().trim();
            Integer parsed = parseHexColorStrict(txt);
            if (parsed != null) {
                hexErrorTv.setVisibility(View.GONE);
                hexInputBg.setStroke(dp(1), COLOR_ACCENT);
                rawPickedHolder[0] = parsed;
                Color.colorToHSV(parsed, curHsv);
                wheel.setState(curHsv[0], parsed);
                svSquare.setHSV(curHsv[0], curHsv[1], curHsv[2]);
                syncUiRunnable[0].run();
            } else {
                hexErrorTv.setText("Enter 6 hex digits (e.g. " + ModxTheme.hex6(ModxTheme.ACCENT) + ")");
                hexErrorTv.setVisibility(View.VISIBLE);
                hexInputBg.setStroke(dp(1), ModxTheme.LINE_STRONG);
            }
        }
    });

    // Helper to jump to a picked preset/recent/reset color (live preview only)
    final android.view.View.OnClickListener[] selectColorAction = new android.view.View.OnClickListener[1];
    final java.util.HashMap<View, Integer> viewColorMap = new java.util.HashMap<View, Integer>();
    selectColorAction[0] = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            Integer cObj = viewColorMap.get(v);
            if (cObj == null) return;
            ModxTheme.hapticTap(v);
            int c = cObj;
            if (hexInput.hasFocus()) {
                hexInput.clearFocus();
                box.requestFocus();
            }
            rawPickedHolder[0] = c;
            Color.colorToHSV(c, curHsv);
            wheel.setState(curHsv[0], c);
            svSquare.setHSV(curHsv[0], curHsv[1], curHsv[2]);
            syncUiRunnable[0].run();
        }
    };

    // Original chip click jumps back to original
    viewColorMap.put(origChip, mColorPickerOriginalColor);
    origChip.setOnClickListener(selectColorAction[0]);

    // Reset button resets picker to default accent #20C997 (still Cancelable!)
    resetBtn.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            ModxTheme.hapticTap(v);
            int def = FeatureStateStore.DEFAULT_MENU_COLOR;
            if (hexInput.hasFocus()) {
                hexInput.clearFocus();
                box.requestFocus();
            }
            rawPickedHolder[0] = def;
            Color.colorToHSV(def, curHsv);
            wheel.setState(curHsv[0], def);
            svSquare.setHSV(curHsv[0], curHsv[1], curHsv[2]);
            syncUiRunnable[0].run();
        }
    });

    // ---- 5. Curated Presets (12 swatches: 2 rows of 6) ----
    TextView presetsLbl = new TextView(getContext);
    presetsLbl.setText("Presets");
    presetsLbl.setTextColor(ModxTheme.MUTED);
    presetsLbl.setTypeface(fontBold);
    presetsLbl.setTextSize(11f);
    LinearLayout.LayoutParams pLblLp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
    pLblLp.setMargins(0, dp(10), 0, dp(4));
    presetsLbl.setLayoutParams(pLblLp);
    box.addView(presetsLbl);

    for (int rowStart = 0; rowStart < CURATED_ACCENT_PRESETS.length; rowStart += 6) {
        LinearLayout swatchRow = new LinearLayout(getContext);
        swatchRow.setOrientation(LinearLayout.HORIZONTAL);
        swatchRow.setGravity(Gravity.CENTER_VERTICAL);
        swatchRow.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        for (int j = 0; j < 6 && rowStart + j < CURATED_ACCENT_PRESETS.length; j++) {
            int pc = CURATED_ACCENT_PRESETS[rowStart + j];
            View sw = makeSwatchItem(pc, selectColorAction[0], allSwatchRings);
            viewColorMap.put(sw, pc);
            swatchRow.addView(sw);
        }
        box.addView(swatchRow);
    }

    // ---- 6. Recent Used Colors (last 5) ----
    int[] recentColors = Preferences.getRecentMenuColors();
    if (recentColors != null && recentColors.length > 0) {
        TextView recentLbl = new TextView(getContext);
        recentLbl.setText("Recent");
        recentLbl.setTextColor(ModxTheme.MUTED);
        recentLbl.setTypeface(fontBold);
        recentLbl.setTextSize(11f);
        LinearLayout.LayoutParams rLblLp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        rLblLp.setMargins(0, dp(6), 0, dp(2));
        recentLbl.setLayoutParams(rLblLp);
        box.addView(recentLbl);

        LinearLayout recentRow = new LinearLayout(getContext);
        recentRow.setOrientation(LinearLayout.HORIZONTAL);
        recentRow.setGravity(Gravity.CENTER_VERTICAL);
        recentRow.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        for (int i = 0; i < 5; i++) {
            if (i < recentColors.length) {
                int rc = recentColors[i];
                View sw = makeSwatchItem(rc, selectColorAction[0], allSwatchRings);
                viewColorMap.put(sw, rc);
                recentRow.addView(sw);
            } else {
                View spacer = new View(getContext);
                spacer.setLayoutParams(new LinearLayout.LayoutParams(0, dp(42), 1f));
                recentRow.addView(spacer);
            }
        }
        box.addView(recentRow);
    }

    // ---- 7. Cancel & Apply Buttons ----
    LinearLayout btnRow = new LinearLayout(getContext);
    btnRow.setOrientation(LinearLayout.HORIZONTAL);
    btnRow.setGravity(Gravity.CENTER);
    LinearLayout.LayoutParams btnRowLp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
    btnRowLp.setMargins(0, dp(12), 0, 0);
    btnRow.setLayoutParams(btnRowLp);

    Button cancelBtn = dialogButton("Cancel", false);
    cancelBtn.setMinimumHeight(dp(46));
    LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
    cLp.setMargins(0, 0, dp(6), 0);
    cancelBtn.setLayoutParams(cLp);
    cancelBtn.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            ModxTheme.hapticTap(v);
            if (dialogRef[0] != null) dialogRef[0].cancel();
        }
    });

    okBtn.setMinimumHeight(dp(46));
    LinearLayout.LayoutParams oLp = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
    oLp.setMargins(dp(6), 0, 0, 0);
    okBtn.setLayoutParams(oLp);
    okBtn.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            ModxTheme.hapticTap(v);
            if (hexInput.hasFocus()) {
                Integer typed = parseHexColorStrict(hexInput.getText().toString());
                if (typed == null) {
                    hexErrorTv.setText("Enter 6 hex digits (e.g. " + ModxTheme.hex6(ModxTheme.ACCENT) + ")");
                    hexErrorTv.setVisibility(View.VISIBLE);
                    hexInputBg.setStroke(dp(1), ModxTheme.LINE_STRONG);
                    return;
                }
                rawPickedHolder[0] = typed;
            }
            try {
                InputMethodManager imm = (InputMethodManager) getContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(hexInput.getWindowToken(), 0);
            } catch (Throwable ignored) { }

            if (dialogRef[0] != null) dialogRef[0].dismiss();
            applyMenuColor(rawPickedHolder[0]);
        }
    });

    btnRow.addView(cancelBtn);
    btnRow.addView(okBtn);
    box.addView(btnRow);

    scroll.addView(box, new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

    // Sync initial visual state (including initial swatch ring & contrast)
    syncUiRunnable[0].run();

    // ---- Build & Show Dialog (safe for both Activity & Service overlay) ----
    Context dialogCtx = (getContext instanceof Activity)
            ? getContext
            : new ContextThemeWrapper(getContext,
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP
                            ? android.R.style.Theme_Material_Dialog_Alert
                            : android.R.style.Theme_Holo_Dialog);
    AlertDialog.Builder builder = new AlertDialog.Builder(dialogCtx);
    builder.setView(scroll);
    final AlertDialog dialog = builder.create();
    dialogRef[0] = dialog;
    activeColorPickerDialog = dialog;
    dialog.setCancelable(true);
    dialog.setCanceledOnTouchOutside(true);

    dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
        @Override
        public void onCancel(DialogInterface d) {
            mCurrentHueF = getHueFromColor(mColorPickerOriginalColor);
            applyMenuColorLive(mColorPickerOriginalColor);
        }
    });
    dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
        @Override
        public void onDismiss(DialogInterface d) {
            if (activeColorPickerDialog == dialog) {
                activeColorPickerDialog = null;
            }
            try {
                InputMethodManager imm = (InputMethodManager) getContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(box.getWindowToken(), 0);
            } catch (Throwable ignored) { }
        }
    });

    Window w = dialog.getWindow();
    if (w != null) {
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        if (overlayRequired) {
            w.setType(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? 2038 : 2002);
        }
        w.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
    }

    dialog.show();

    final Window shownW = dialog.getWindow();
    if (shownW != null) {
        shownW.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        shownW.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        int capW = isLandscapeInit
                ? Math.min(dp(500), (int) (swInit * 0.88f))
                : Math.min(dp(360), (int) (swInit * 0.92f));
        WindowManager.LayoutParams lp = shownW.getAttributes();
        lp.width = capW;
        lp.height = WRAP_CONTENT;
        shownW.setAttributes(lp);

        final int[] lastDims = new int[]{ swInit, shInit };
        shownW.getDecorView().addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                int sw = screenW();
                int sh = screenH();
                if (sw != lastDims[0] || sh != lastDims[1]) {
                    lastDims[0] = sw;
                    lastDims[1] = sh;
                    boolean land = (sw > sh && sw >= dp(440));
                    scroll.setMaxHeightPx((int) (sh * 0.88f));
                    WindowManager.LayoutParams nlp = shownW.getAttributes();
                    nlp.width = land
                            ? Math.min(dp(500), (int) (sw * 0.88f))
                            : Math.min(dp(360), (int) (sw * 0.92f));
                    shownW.setAttributes(nlp);
                }
            }
        });
    }
}

/** Hex color থেকে hue বের করে (0..360) */
private static float getHueFromColor(int color) {
    float[] hsv = new float[3];
    Color.colorToHSV(color, hsv);
    return hsv[0];
}
// ==================================================================
// Teleport Pad Touch Overlay
// ---------------------------------------------------------------
// Pad-টি native ESP overlay-এ আঁকা হয় (bottom-left corner)।
// এই View টি ঠিক সেই position/size এ বসে এবং touches গুলো native
// এর TeleportPadTouch() এ forward করে। Pad-এর বাইরের কোনো touch
// consume করে না (FLAG_NOT_TOUCH_MODAL)।
// ==================================================================
// ==================================================================
// Floating Teleport Pad — rectangular, draggable, safe center
// ==================================================================
private static class TeleportPadTouchView extends View {
    private static final int PAD_W_DP = 165;    // ★ 25% ছোট
private static final int PAD_H_DP = 100;    // ★ 23% ছোট
    private static final int DRAG_BAR_DP = 14;

    private final Paint bgPaint       = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint framePaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint crossPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint whitePaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handlePaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint coordPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final float density;
    private final int slop;

    private float markerNX = -1f;
    private float markerNY = -1f;

    private boolean dragging;
    private float dragStartX, dragStartY;
    private int winStartX, winStartY;

    private boolean padTouched;

    TeleportPadTouchView(Context ctx) {
        super(ctx);
        density = safeDisplayMetrics(ctx).density;
        slop = ViewConfiguration.get(ctx).getScaledTouchSlop();

        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setColor(ModxTheme.withAlpha(ModxTheme.SURFACE, 0xE6));

        framePaint.setStyle(Paint.Style.STROKE);
        framePaint.setStrokeWidth(dp(1.5f));
        framePaint.setColor(ModxTheme.ACCENT);

        crossPaint.setStyle(Paint.Style.STROKE);
        crossPaint.setStrokeWidth(dpf(1f));
        crossPaint.setColor(ModxTheme.withAlpha(ModxTheme.ACCENT, 0x66));

        markerPaint.setStyle(Paint.Style.FILL);
        markerPaint.setColor(ModxTheme.ACCENT);

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(dpf(2f));
        glowPaint.setColor(ModxTheme.withAlpha(ModxTheme.ACCENT, 0x55));

        whitePaint.setStyle(Paint.Style.FILL);
        whitePaint.setColor(ModxTheme.FG);

        labelPaint.setColor(ModxTheme.SUBTLE);
        labelPaint.setTextSize(dp(9));
        labelPaint.setAntiAlias(true);
        labelPaint.setFakeBoldText(true);

        coordPaint.setColor(ModxTheme.FG);
        coordPaint.setTextSize(dp(10));
        coordPaint.setTextAlign(Paint.Align.CENTER);
        coordPaint.setAntiAlias(true);
        coordPaint.setFakeBoldText(true);

        handlePaint.setStyle(Paint.Style.FILL);
        handlePaint.setColor(ModxTheme.withAlpha(ModxTheme.ACCENT, 0x80));

        setClickable(true);
        setFocusable(false);
    }

    private float dp(float v)  { return v * density; }
    private float dpf(float v) { return v * density; }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        setMeasuredDimension((int)dp(PAD_W_DP), (int)dp(PAD_H_DP));
    }

    // Content area (excludes drag bar at top)
    private float contentTop()    { return dp(DRAG_BAR_DP + 6); }
    private float contentBottom() { return getHeight() - dp(6); }
    private float contentLeft()   { return dp(6); }
    private float contentRight()  { return getWidth() - dp(6); }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Rounded background
        RectF bg = new RectF(0, 0, w, h);
        canvas.drawRoundRect(bg, dp(ModxTheme.RADIUS_DP), dp(ModxTheme.RADIUS_DP), bgPaint);

        // Drag bar at top (visual only)
        RectF handle = new RectF(dp(50), dp(3), w - dp(50), dp(8));
        canvas.drawRoundRect(handle, dp(3), dp(3), handlePaint);

        // Content area
        float l = contentLeft(),  t = contentTop();
        float r = contentRight(), b = contentBottom();
        RectF content = new RectF(l, t, r, b);

        // Frame
        canvas.drawRoundRect(content, dp(ModxTheme.RADIUS_DP), dp(ModxTheme.RADIUS_DP), framePaint);

        // Crosshair
        float cx = (l + r) / 2f;
        float cy = (t + b) / 2f;
        canvas.drawLine(l, cy, r, cy, crossPaint);
        canvas.drawLine(cx, t, cx, b, crossPaint);

        // Tiny corner labels
        canvas.drawText("NW", l + dp(4), t + dp(11), labelPaint);
        canvas.drawText("NE", r - dp(4) - labelPaint.measureText("NE"),
                        t + dp(11), labelPaint);
        canvas.drawText("SW", l + dp(4), b - dp(3), labelPaint);
        canvas.drawText("SE", r - dp(4) - labelPaint.measureText("SE"),
                        b - dp(3), labelPaint);

        // Marker
        if (markerNX >= 0f && markerNY >= 0f) {
            float mx = l + markerNX * (r - l);
            float my = t + markerNY * (b - t);

            canvas.drawCircle(mx, my, dp(15), glowPaint);
            canvas.drawCircle(mx, my, dp(9), markerPaint);
            canvas.drawCircle(mx, my, dp(3.5f), whitePaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX();
        float y = e.getY();

        boolean onDragBar = (y < dp(DRAG_BAR_DP));

        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (onDragBar) {
                    dragging = true;
                    padTouched = false;
                    dragStartX = e.getRawX();
                    dragStartY = e.getRawY();
                    if (Menu.instance != null && Menu.instance.tpPadParams != null) {
                        winStartX = Menu.instance.tpPadParams.x;
                        winStartY = Menu.instance.tpPadParams.y;
                    }
                } else {
                    dragging = false;
                    padTouched = true;
                    handlePadTouch(x, y);
                }
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                return true;

            case MotionEvent.ACTION_MOVE:
                if (dragging) {
                    int dx = (int)(e.getRawX() - dragStartX);
                    int dy = (int)(e.getRawY() - dragStartY);
                    if (Menu.instance != null
                            && Menu.instance.tpPadWindowManager != null
                            && Menu.instance.tpPadParams != null) {
                        Menu.instance.tpPadParams.x = winStartX + dx;
                        Menu.instance.tpPadParams.y = winStartY + dy;
                        try {
                            Menu.instance.tpPadWindowManager
                                .updateViewLayout(this, Menu.instance.tpPadParams);
                        } catch (Exception ignored) { }
                    }
                } else if (padTouched) {
                    handlePadTouch(x, y);
                }
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                padTouched = false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                return true;
        }
        return super.onTouchEvent(e);
    }

    void clearMarker() {
        markerNX = -1f;
        markerNY = -1f;
        invalidate();
    }

    void setMarkerNorm(float nx, float ny) {
        markerNX = nx;
        markerNY = ny;
        invalidate();
    }

    private void handlePadTouch(float x, float y) {
    float l = contentLeft(),  t = contentTop();
    float r = contentRight(), b = contentBottom();
    if (r <= l || b <= t) return;

    if (x < l) x = l; if (x > r) x = r;
    if (y < t) y = t; if (y > b) y = b;

    float nx = (x - l) / (r - l);
    float ny = (y - t) / (b - t);

    // ★ NEW: visual marker-ও safe range-এ clamp করি
    final float MARGIN = 0.18f;
    if (nx < MARGIN)          nx = MARGIN;
    if (nx > 1.0f - MARGIN)   nx = 1.0f - MARGIN;
    if (ny < MARGIN)          ny = MARGIN;
    if (ny > 1.0f - MARGIN)   ny = 1.0f - MARGIN;

    markerNX = nx; markerNY = ny;
    invalidate();

    if (Menu.instance != null) {
        Menu.instance.onUserEditedWhileUndoPending();
        Menu.instance.syncTeleportMarkersFromFloating(nx, ny);
    }
    try { Menu.SetTeleportTargetNorm(nx, ny); }
    catch (Throwable ignored) { }
}
}
private void TeleportPad(LinearLayout linLayout) {
    LinearLayout card = new LinearLayout(getContext);
    card.setOrientation(LinearLayout.VERTICAL);
    card.setLayoutParams(rowLp(6, 4, 6, 4));
    card.setPadding(dp(12), dp(12), dp(12), dp(12));
    card.setBackground(ModxTheme.cardSurface(getContext, ModxTheme.LINE));

    LinearLayout headRow = new LinearLayout(getContext);
    headRow.setOrientation(LinearLayout.HORIZONTAL);
    headRow.setGravity(Gravity.CENTER_VERTICAL);
    headRow.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

    LinearLayout textCol = new LinearLayout(getContext);
    textCol.setOrientation(LinearLayout.VERTICAL);
    textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));
    textCol.setPadding(0, 0, dp(8), 0);

    TextView titleTv = new TextView(getContext);
    titleTv.setText("Teleport Pad");
    titleTv.setTextColor(ModxTheme.FG);
    titleTv.setTypeface(fontBold);
    titleTv.setTextSize(14f);
    titleTv.setSingleLine(true);
    titleTv.setMaxLines(1);
    titleTv.setEllipsize(TextUtils.TruncateAt.END);
    titleTv.setIncludeFontPadding(false);

    TextView subTv = new TextView(getContext);
    subTv.setText("Tap inside to teleport");
    subTv.setTextColor(ModxTheme.MUTED);
    subTv.setTypeface(fontRegular);
    subTv.setTextSize(12f);
    subTv.setSingleLine(true);
    subTv.setMaxLines(1);
    subTv.setEllipsize(TextUtils.TruncateAt.END);
    subTv.setIncludeFontPadding(false);
    subTv.setPadding(0, dp(2), 0, 0);

    textCol.addView(titleTv);
    textCol.addView(subTv);

    FrameLayout infoBtn = new FrameLayout(getContext);
    mDragIgnoredViews.put(infoBtn, Boolean.TRUE);
    infoBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(26), dp(26)));
    infoBtn.setClickable(true);
    infoBtn.setFocusable(true);
    infoBtn.setContentDescription("Teleport pad details");
    infoBtn.setBackground(ModxTheme.withInteractiveRipple(
            getContext,
            ModxTheme.roundRect(getContext, ModxTheme.badgeBg(ModxTheme.INFO), ModxTheme.badgeBorder(ModxTheme.INFO), 1f, ModxTheme.RADIUS_DP),
            ModxTheme.withAlpha(ModxTheme.INFO, 0x26),
            ModxTheme.RADIUS_DP));

    ImageView infoIv = new ImageView(getContext);
    infoIv.setImageDrawable(ModxIcons.info(ModxTheme.INFO, dp(14)));
    infoIv.setLayoutParams(new FrameLayout.LayoutParams(dp(14), dp(14), Gravity.CENTER));
    infoBtn.addView(infoIv);

    headRow.addView(textCol);
    headRow.addView(infoBtn);
    card.addView(headRow);

    final LinearLayout tipWrap = new LinearLayout(getContext);
    mDragIgnoredViews.put(tipWrap, Boolean.TRUE);
    tipWrap.setOrientation(LinearLayout.VERTICAL);
    tipWrap.setVisibility(View.GONE);
    tipWrap.setPadding(0, dp(8), 0, 0);
    addBulletLine(tipWrap, "Drag the floating pad top bar to move it.", ModxTheme.INFO);
    card.addView(tipWrap);

    infoBtn.setOnClickListener(new View.OnClickListener() {
        boolean open = false;
        @Override
        public void onClick(View v) {
            ModxTheme.hapticTap(v);
            open = !open;
            animateSection(tipWrap, open);
        }
    });

    TeleportPadView pad = new TeleportPadView(getContext);
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
    lp.setMargins(0, dp(8), 0, 0);
    pad.setLayoutParams(lp);
    mMenuTeleportPad = pad;
    card.addView(pad);
    linLayout.addView(card);
}

private class TeleportPadView extends View {
    private final Paint bgPaint      = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint framePaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint crossPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint whitePaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float markerNX = -1f;
    private float markerNY = -1f;

    TeleportPadView(Context ctx) {
        super(ctx);
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setColor(ModxTheme.SURFACE);

        framePaint.setStyle(Paint.Style.STROKE);
        framePaint.setStrokeWidth(dpf(1.5f));
        framePaint.setColor(ModxTheme.withAlpha(COLOR_ACCENT, 0xCC));

        crossPaint.setStyle(Paint.Style.STROKE);
        crossPaint.setStrokeWidth(dpf(1f));
        crossPaint.setColor(ModxTheme.withAlpha(COLOR_ACCENT, 0x55));

        markerPaint.setStyle(Paint.Style.FILL);
        markerPaint.setColor(COLOR_ACCENT);

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(dp(2));
        glowPaint.setColor(ModxTheme.withAlpha(COLOR_ACCENT, 0x55));

        whitePaint.setStyle(Paint.Style.FILL);
        whitePaint.setColor(ModxTheme.FG);

        labelPaint.setColor(ModxTheme.SUBTLE);
        labelPaint.setTextSize(dp(9));
        labelPaint.setAntiAlias(true);
        labelPaint.setFakeBoldText(true);

        setClickable(true);
    }

    void setAccentColor(int c) {
        markerPaint.setColor(c);
        framePaint.setColor(ModxTheme.withAlpha(c, 0xCC));
        crossPaint.setColor(ModxTheme.withAlpha(c, 0x55));
        glowPaint.setColor(ModxTheme.withAlpha(c, 0x55));
        invalidate();
    }

    void clearMarker() {
        markerNX = -1f;
        markerNY = -1f;
        invalidate();
    }

    void setMarkerNorm(float nx, float ny) {
        markerNX = nx;
        markerNY = ny;
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        if (w <= 0) w = dp(220);
        int h = (int)(w * 0.55f);      // rectangular
        if (h > dp(130)) h = dp(130);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float pad = dp(4);
        RectF rect = new RectF(pad, pad, w - pad, h - pad);

        canvas.drawRoundRect(new RectF(0, 0, w, h), dpf(ModxTheme.RADIUS_DP), dpf(ModxTheme.RADIUS_DP), bgPaint);
        canvas.drawRoundRect(rect, dpf(ModxTheme.RADIUS_DP), dpf(ModxTheme.RADIUS_DP), framePaint);

        float cx = w / 2f;
        float cy = h / 2f;
        canvas.drawLine(rect.left, cy, rect.right, cy, crossPaint);
        canvas.drawLine(cx, rect.top, cx, rect.bottom, crossPaint);

        canvas.drawText("NW", rect.left + dp(4), rect.top + dp(11), labelPaint);
        canvas.drawText("NE", rect.right - dp(4) - labelPaint.measureText("NE"),
                        rect.top + dp(11), labelPaint);
        canvas.drawText("SW", rect.left + dp(4), rect.bottom - dp(3), labelPaint);
        canvas.drawText("SE", rect.right - dp(4) - labelPaint.measureText("SE"),
                        rect.bottom - dp(3), labelPaint);

        if (markerNX >= 0f && markerNY >= 0f) {
            float mx = rect.left + markerNX * rect.width();
            float my = rect.top  + markerNY * rect.height();
            canvas.drawCircle(mx, my, dp(14), glowPaint);
            canvas.drawCircle(mx, my, dp(8), markerPaint);
            canvas.drawCircle(mx, my, dp(3), whitePaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return false;

        boolean enabled = false;
        try { enabled = Menu.GetTeleportEnabled(); }
        catch (Throwable ignored) { }
        if (!enabled) return false;

        float pad = dp(4);
        float innerW = w - 2f * pad;
        float innerH = h - 2f * pad;
        if (innerW <= 0f || innerH <= 0f) return false;

        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null)
                    getParent().requestDisallowInterceptTouchEvent(true);
                handleTouch(e.getX(), e.getY(), pad, innerW, innerH);
                return true;
            case MotionEvent.ACTION_MOVE:
                handleTouch(e.getX(), e.getY(), pad, innerW, innerH);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (getParent() != null)
                    getParent().requestDisallowInterceptTouchEvent(false);
                return true;
        }
        return super.onTouchEvent(e);
    }

    private void handleTouch(float x, float y, float pad,
                         float innerW, float innerH) {
    if (x < pad) x = pad;
    if (x > pad + innerW) x = pad + innerW;
    if (y < pad) y = pad;
    if (y > pad + innerH) y = pad + innerH;

    float nx = (x - pad) / innerW;
    float ny = (y - pad) / innerH;

    // ★ NEW: same safe clamp
    final float MARGIN = 0.18f;
    if (nx < MARGIN)          nx = MARGIN;
    if (nx > 1.0f - MARGIN)   nx = 1.0f - MARGIN;
    if (ny < MARGIN)          ny = MARGIN;
    if (ny > 1.0f - MARGIN)   ny = 1.0f - MARGIN;

    markerNX = nx; markerNY = ny;
    invalidate();

    onUserEditedWhileUndoPending();
    syncTeleportMarkersFromMenu(nx, ny);
    try { Menu.SetTeleportTargetNorm(nx, ny); }
    catch (Throwable ignored) { }
}
}

    // ================================================================
    // SEC_DIAG-only live self-test inspection & control hooks
    // Compiled out cleanly when BuildConfig.SEC_DIAG == false.
    // ================================================================
    boolean diagIsLoggedIn() {
        return BuildConfig.SEC_DIAG && isLoggedIn;
    }

    String diagGetActiveUser() {
        return BuildConfig.SEC_DIAG ? activeSessionUser : "";
    }

    void diagTriggerResetAll() {
        if (!BuildConfig.SEC_DIAG) return;
        resetAllFeaturesActionWithUndo(null, null, null, null, "Reset All Features", null, false);
    }

    void diagClickMode(int modeFeatNum) {
        if (!BuildConfig.SEC_DIAG) return;
        ModeButtonHolder h = mModeButtons.get(modeFeatNum);
        if (h != null) {
            handleModeButtonToggle(h);
        }
    }

    void diagSetToggleUiAndSync(int featNum, boolean val) {
        if (!BuildConfig.SEC_DIAG) return;
        setToggleState(featNum, val, false, true);
    }

    void diagSetSeekBarUiAndSync(int featNum, int val) {
        if (!BuildConfig.SEC_DIAG) return;
        setSeekBarValue(featNum, val, false, true);
    }

    void diagSetSpinnerUiAndSync(int featNum, int idx) {
        if (!BuildConfig.SEC_DIAG) return;
        setSpinnerValue(featNum, idx, false, true);
    }

    boolean diagIsModeUiActive(int modeFeatNum) {
        if (!BuildConfig.SEC_DIAG) return false;
        ModeButtonHolder h = mModeButtons.get(modeFeatNum);
        return h != null && h.state != null && h.state[0];
    }

    boolean diagGetToggleUi(int featNum) {
        if (!BuildConfig.SEC_DIAG) return false;
        ToggleHolder h = mToggles.get(featNum);
        return h != null && h.state != null && h.state[0];
    }

    int diagGetSeekBarUi(int featNum) {
        if (!BuildConfig.SEC_DIAG) return -1;
        SeekBarHolder h = mSeekBars.get(featNum);
        return h != null && h.seekBar != null ? h.seekBar.getProgress() : -1;
    }

    String diagGetSeekBarChipText(int featNum) {
        if (!BuildConfig.SEC_DIAG) return "";
        SeekBarHolder h = mSeekBars.get(featNum);
        return h != null && h.chip != null && h.chip.getText() != null
                ? h.chip.getText().toString() : "";
    }

    int diagGetSpinnerUi(int featNum) {
        if (!BuildConfig.SEC_DIAG) return -1;
        SpinnerHolder h = mSpinners.get(featNum);
        return h != null ? h.currentIdx : -1;
    }

    String diagGetSpinnerText(int featNum) {
        if (!BuildConfig.SEC_DIAG) return "";
        SpinnerHolder h = mSpinners.get(featNum);
        return h != null && h.nameView != null && h.nameView.getText() != null
                ? h.nameView.getText().toString() : "";
    }

    void diagSelectTab(String tabName) {
        if (!BuildConfig.SEC_DIAG) return;
        selectTabByName(tabName);
    }

    String diagGetSelectedTabName() {
        if (!BuildConfig.SEC_DIAG) return "";
        String t = getCurrentSelectedTabName();
        return t != null ? t : "";
    }

    void diagRebuildMenusPreservingTab() {
        if (!BuildConfig.SEC_DIAG) return;
        buildFeaturesAndCategories(GetFeatureList());
    }

    void diagRestorePostTestUiAndNative(int restoredAccent) {
        if (!BuildConfig.SEC_DIAG) return;
        dismissUndoSnackbar(true);
        applyMenuColorLive(restoredAccent);
        FeatureStateStore.onSessionLockedOut();
        buildFeaturesAndCategories(GetFeatureList());
    }
}