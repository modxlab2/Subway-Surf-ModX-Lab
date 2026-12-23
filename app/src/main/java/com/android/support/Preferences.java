package com.android.support;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Preferences {

    // ================================================================
    // Static state
    // ================================================================
    private static SharedPreferences sharedPreferences;
    private static Preferences prefsInstance;
    public  static Context context;

    /** Current SavePref setting — backed by FeatureStateStore. */
    public static boolean loadPref        = false;
    /** Expand toggle state */
    public static boolean isExpanded      = false;
    /** Compatibility flag — true when session was restored from a saved snapshot. */
    public static boolean sessionLoadPref = false;

    /** True only when user session is authenticated & verified for native Changes(). */
    private static volatile boolean nativeSessionReady = false;

    private static final String LENGTH                = "_length";
    private static final String DEFAULT_STRING_VALUE  = "";
    private static final int    DEFAULT_INT_VALUE     = 0;
    private static final double DEFAULT_DOUBLE_VALUE  = 0d;
    private static final float  DEFAULT_FLOAT_VALUE   = 0f;
    private static final long   DEFAULT_LONG_VALUE    = 0L;
    private static final boolean DEFAULT_BOOLEAN_VALUE = false;

    public static native void Changes(Context context, int featNum, String featName,
                                      int value, long Lvalue, boolean isOn, String inputText);

    private static void dispatchNativeChanges(int featNum, String featName,
                                              int value, long Lvalue, boolean isOn, String inputText) {
        if (BuildConfig.SEC_DIAG) {
            DiagSelfTestRunner.recordNativeCall(featNum, value, Lvalue, isOn, inputText);
        }
        Changes(context, featNum, featName, value, Lvalue, isOn, inputText);
    }

    // ================================================================
    // init() — called in Menu constructor BEFORE building any UI
    // ================================================================
    public static void init(Context ctx) {
        if (ctx == null) return;
        context = ctx;
        try {
            sharedPreferences = ctx.getApplicationContext().getSharedPreferences(
                    ctx.getPackageName() + "_preferences",
                    Context.MODE_PRIVATE
            );
            FeatureStateStore.init(ctx);
            loadPref        = FeatureStateStore.isSaveEnabled();
            sessionLoadPref = loadPref;
            isExpanded      = FeatureStateStore.readInitialBool(ctx, "Expand", -3, false);
        } catch (Exception e) {
            loadPref        = false;
            sessionLoadPref = false;
            isExpanded      = false;
        }
    }

    public static boolean onSessionAuthenticated(String user) {
        nativeSessionReady = true;
        boolean accentReset = FeatureStateStore.bindSessionUser(context, user);
        loadPref = FeatureStateStore.isSaveEnabled();
        sessionLoadPref = loadPref;
        return accentReset;
    }

    public static void onSessionCleared() {
        nativeSessionReady = false;
        FeatureStateStore.onSessionLockedOut();
    }

    public static boolean isNativeSessionReady() {
        return nativeSessionReady;
    }

    static void setNativeSessionReadyForDiag(boolean ready) {
        if (BuildConfig.SEC_DIAG) {
            nativeSessionReady = ready;
        }
    }

    public static boolean isSaveEnabled() {
        return FeatureStateStore.isSaveEnabled();
    }

    public static int getMenuAccentColor() {
        return FeatureStateStore.getMenuAccentColor();
    }

    public static void setMenuAccentColor(int color) {
        FeatureStateStore.setMenuAccentColor(context, color);
    }

    public static int[] getRecentMenuColors() {
        return FeatureStateStore.getRecentMenuColors();
    }

    public static void recordMenuColorUsed(int color) {
        FeatureStateStore.recordMenuColorUsed(context, color);
    }

    public static List<String> getTabOrder() {
        return FeatureStateStore.getTabOrder();
    }

    public static void setTabOrder(List<String> order) {
        FeatureStateStore.setTabOrder(context, order);
    }

    public static void resetTabOrder() {
        FeatureStateStore.resetTabOrder(context);
    }

    public static List<Integer> getTabItemOrder(String tabName) {
        return FeatureStateStore.getTabItemOrder(tabName);
    }

    public static void setTabItemOrder(String tabName, List<Integer> order) {
        FeatureStateStore.setTabItemOrder(context, tabName, order);
    }

    public static void resetTabItemOrders() {
        FeatureStateStore.resetTabItemOrders(context);
    }

    public static void resetLayout() {
        FeatureStateStore.resetLayout(context);
    }

    public static boolean isFocusMode() {
        return FeatureStateStore.isFocusMode();
    }

    public static void setFocusMode(boolean enabled) {
        FeatureStateStore.setFocusMode(context, enabled);
    }

    public static void flush(String reason) {
        try {
            FeatureStateStore.flush(context, reason);
        } catch (Throwable ignored) { }
    }

    public static void resetAllFeaturesInStore() {
        FeatureStateStore.resetAllFeaturesInStore(context);
    }

    // ================================================================
    // Dedicated Menu UI State Persistence (position, size, collapsed/expanded, tab)
    // Stored separately from FeatureStateStore so feature save toggle & self-tests stay untouched.
    // ================================================================
    private static final String UI_STATE_PREFS = "modx_menu_ui_state";
    private static final String KEY_UI_WIN_X = "win_x";
    private static final String KEY_UI_WIN_Y = "win_y";
    private static final String KEY_UI_HAS_POS = "has_win_pos";
    private static final String KEY_UI_WIN_W = "win_w";
    private static final String KEY_UI_WIN_H = "win_h";
    private static final String KEY_UI_USER_RESIZED = "user_resized";
    private static final String KEY_UI_HAS_EXPANDED = "has_menu_expanded";
    private static final String KEY_UI_EXPANDED = "menu_expanded";
    private static final String KEY_UI_ICON_HIDDEN = "icon_hidden";
    private static final String KEY_UI_SELECTED_TAB = "selected_tab";
    private static final String KEY_UI_ONBOARDING_TOOLBAR_DONE = "onboarding_toolbar_done";

    private static SharedPreferences getUiStatePrefs(Context ctx) {
        Context target = (ctx != null) ? ctx.getApplicationContext() : (context != null ? context.getApplicationContext() : null);
        if (target == null) target = ctx != null ? ctx : context;
        if (target == null) return null;
        return target.getSharedPreferences(UI_STATE_PREFS, Context.MODE_PRIVATE);
    }

    public static boolean hasSavedMenuPosition(Context ctx) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return sp != null && sp.getBoolean(KEY_UI_HAS_POS, false);
    }

    public static int getSavedMenuX(Context ctx, int defX) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return (sp != null) ? sp.getInt(KEY_UI_WIN_X, defX) : defX;
    }

    public static int getSavedMenuY(Context ctx, int defY) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return (sp != null) ? sp.getInt(KEY_UI_WIN_Y, defY) : defY;
    }

    public static void setSavedMenuPosition(Context ctx, int x, int y) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        if (sp == null) return;
        sp.edit()
                .putInt(KEY_UI_WIN_X, x)
                .putInt(KEY_UI_WIN_Y, y)
                .putBoolean(KEY_UI_HAS_POS, true)
                .apply();
    }

    public static int getSavedMenuWidth(Context ctx, int defW) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return (sp != null) ? sp.getInt(KEY_UI_WIN_W, defW) : defW;
    }

    public static int getSavedMenuHeight(Context ctx, int defH) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return (sp != null) ? sp.getInt(KEY_UI_WIN_H, defH) : defH;
    }

    public static boolean isSavedMenuUserResized(Context ctx) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return sp != null && sp.getBoolean(KEY_UI_USER_RESIZED, false);
    }

    public static void setSavedMenuSize(Context ctx, int w, int h, boolean userResized) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        if (sp == null) return;
        sp.edit()
                .putInt(KEY_UI_WIN_W, w)
                .putInt(KEY_UI_WIN_H, h)
                .putBoolean(KEY_UI_USER_RESIZED, userResized)
                .apply();
    }

    public static void clearSavedMenuSize(Context ctx) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        if (sp == null) return;
        sp.edit()
                .remove(KEY_UI_WIN_W)
                .remove(KEY_UI_WIN_H)
                .putBoolean(KEY_UI_USER_RESIZED, false)
                .apply();
    }

    public static boolean hasSavedMenuExpanded(Context ctx) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return sp != null && sp.getBoolean(KEY_UI_HAS_EXPANDED, false);
    }

    public static boolean isSavedMenuExpanded(Context ctx) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return sp != null && sp.getBoolean(KEY_UI_EXPANDED, false);
    }

    public static boolean isSavedIconHidden(Context ctx) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return sp != null && sp.getBoolean(KEY_UI_ICON_HIDDEN, false);
    }

    public static void setSavedMenuExpanded(Context ctx, boolean expanded, boolean iconHidden) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        if (sp == null) return;
        sp.edit()
                .putBoolean(KEY_UI_HAS_EXPANDED, true)
                .putBoolean(KEY_UI_EXPANDED, expanded)
                .putBoolean(KEY_UI_ICON_HIDDEN, !expanded && iconHidden)
                .apply();
    }

    public static String getSavedSelectedTab(Context ctx) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return (sp != null) ? sp.getString(KEY_UI_SELECTED_TAB, "") : "";
    }

    public static void setSavedSelectedTab(Context ctx, String tabName) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        if (sp == null || tabName == null) return;
        sp.edit().putString(KEY_UI_SELECTED_TAB, tabName).apply();
    }

    public static boolean isOnboardingToolbarDone(Context ctx) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        return sp != null && sp.getBoolean(KEY_UI_ONBOARDING_TOOLBAR_DONE, false);
    }

    public static void setOnboardingToolbarDone(Context ctx, boolean done) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        if (sp == null) return;
        sp.edit().putBoolean(KEY_UI_ONBOARDING_TOOLBAR_DONE, done).apply();
    }

    public static void saveMenuUiState(Context ctx,
                                       int x, int y, boolean hasPos,
                                       int w, int h, boolean userResized,
                                       boolean expanded, boolean iconHidden,
                                       String selectedTab, boolean syncCommit) {
        SharedPreferences sp = getUiStatePrefs(ctx);
        if (sp == null) return;
        SharedPreferences.Editor ed = sp.edit();
        if (hasPos) {
            ed.putInt(KEY_UI_WIN_X, x);
            ed.putInt(KEY_UI_WIN_Y, y);
            ed.putBoolean(KEY_UI_HAS_POS, true);
        }
        if (userResized && w > 0 && h > 0) {
            ed.putInt(KEY_UI_WIN_W, w);
            ed.putInt(KEY_UI_WIN_H, h);
            ed.putBoolean(KEY_UI_USER_RESIZED, true);
        }
        ed.putBoolean(KEY_UI_HAS_EXPANDED, true);
        ed.putBoolean(KEY_UI_EXPANDED, expanded);
        ed.putBoolean(KEY_UI_ICON_HIDDEN, !expanded && iconHidden);
        if (selectedTab != null && !selectedTab.isEmpty()) {
            ed.putString(KEY_UI_SELECTED_TAB, selectedTab);
        }
        if (syncCommit) {
            ed.commit();
        } else {
            ed.apply();
        }
    }

    // ================================================================
    // Side-effect-free UI initial reads (NEVER invoke native Changes)
    // ================================================================
    public static boolean readInitialBool(String featureName, int featureNum, boolean defaultVal) {
        boolean val = FeatureStateStore.readInitialBool(context, featureName, featureNum, defaultVal);
        if (featureNum == -1) {
            loadPref = val;
        } else if (featureNum == -3) {
            isExpanded = val;
        }
        return val;
    }

    public static int readInitialInt(String featureName, int featureNum, int defaultVal) {
        return FeatureStateStore.readInitialInt(context, featureName, featureNum, defaultVal);
    }

    public static long readInitialLong(String featureName, int featureNum, long defaultVal) {
        return FeatureStateStore.readInitialLong(context, featureName, featureNum, defaultVal);
    }

    public static String readInitialString(String featureName, int featureNum, String defaultVal) {
        return FeatureStateStore.readInitialString(context, featureName, featureNum, defaultVal);
    }

    public static int readInitialColor(String featureName, int featureNum, int defaultColor) {
        return FeatureStateStore.readInitialColor(context, featureName, featureNum, defaultColor);
    }

    // ================================================================
    // Deterministic post-login / relogin native restore
    // ================================================================
    public static void pushRestoredSnapshotToNativeOnce() {
        if (!nativeSessionReady) return;
        List<FeatureStateStore.NativeEntry> entries = FeatureStateStore.consumePendingNativeRestore();
        if (entries == null || entries.isEmpty()) return;

        for (int i = 0; i < entries.size(); i++) {
            FeatureStateStore.NativeEntry e = entries.get(i);
            switch (e.type) {
                case FeatureStateStore.NativeEntry.TYPE_BOOL:
                    dispatchNativeChanges(e.featNum, e.featName, 0, 0L, e.boolVal, null);
                    break;
                case FeatureStateStore.NativeEntry.TYPE_INT:
                case FeatureStateStore.NativeEntry.TYPE_COLOR:
                    dispatchNativeChanges(e.featNum, e.featName, e.intVal, 0L, false, null);
                    break;
                case FeatureStateStore.NativeEntry.TYPE_LONG:
                    dispatchNativeChanges(e.featNum, e.featName, 0, e.longVal, false, null);
                    break;
                case FeatureStateStore.NativeEntry.TYPE_STRING:
                    dispatchNativeChanges(e.featNum, e.featName, 0, 0L, false, e.stringVal);
                    break;
            }
        }
    }

    public static void beginBatch() {
        FeatureStateStore.beginBatch(context);
    }

    public static void endBatch(boolean syncCommit) {
        FeatureStateStore.endBatch(context, syncCommit);
    }

    // ================================================================
    // Unified state changes (Memory -> Native Changes -> Disk if Save ON)
    // ================================================================
    private static boolean canDispatchFeature(int featNum) {
        return featNum < 0 || nativeSessionReady;
    }

    public static void triggerActionButton(String featureName, int featureNum) {
        if (!canDispatchFeature(featureNum)) return;
        dispatchNativeChanges(featureNum, featureName, 0, 0L, false, null);
    }

    public static void triggerResetAllButton(String featureName, int featureNum) {
        if (!canDispatchFeature(featureNum)) return;
        FeatureStateStore.updateBool(context, featureName, featureNum, false, true);
        dispatchNativeChanges(featureNum, featureName, 0, 0L, true, null);
    }

    public static void changeFeatureInt(String featureName, int featureNum, int value) {
        if (!canDispatchFeature(featureNum)) return;
        boolean changed = FeatureStateStore.updateInt(context, featureName, featureNum, value);
        if (changed) {
            dispatchNativeChanges(featureNum, featureName, value, 0L, false, null);
        }
    }

    public static void changeFeatureIntDeferred(String featureName, int featureNum, int value) {
        if (!canDispatchFeature(featureNum)) return;
        boolean changed = FeatureStateStore.updateIntDeferred(context, featureName, featureNum, value);
        if (changed) {
            dispatchNativeChanges(featureNum, featureName, value, 0L, false, null);
        }
    }

    public static void forceSyncInt(String featureName, int featureNum, int value, boolean callNative) {
        if (!canDispatchFeature(featureNum)) return;
        FeatureStateStore.updateInt(context, featureName, featureNum, value, true);
        if (callNative) {
            dispatchNativeChanges(featureNum, featureName, value, 0L, false, null);
        }
    }

    public static void changeFeatureColor(String featureName, int featureNum, int color) {
        if (!canDispatchFeature(featureNum)) return;
        boolean changed = FeatureStateStore.updateColor(context, featureName, featureNum, color);
        if (changed) {
            dispatchNativeChanges(featureNum, featureName, color, 0L, false, null);
        }
    }

    public static void forceSyncColor(String featureName, int featureNum, int color, boolean callNative) {
        if (!canDispatchFeature(featureNum)) return;
        FeatureStateStore.updateColor(context, featureName, featureNum, color, true);
        if (callNative) {
            dispatchNativeChanges(featureNum, featureName, color, 0L, false, null);
        }
    }

    public static void changeFeatureLong(String featureName, int featureNum, long Lvalue) {
        if (!canDispatchFeature(featureNum)) return;
        boolean changed = FeatureStateStore.updateLong(context, featureName, featureNum, Lvalue);
        if (changed) {
            dispatchNativeChanges(featureNum, featureName, 0, Lvalue, false, null);
        }
    }

    public static void forceSyncLong(String featureName, int featureNum, long Lvalue, boolean callNative) {
        if (!canDispatchFeature(featureNum)) return;
        FeatureStateStore.updateLong(context, featureName, featureNum, Lvalue, true);
        if (callNative) {
            dispatchNativeChanges(featureNum, featureName, 0, Lvalue, false, null);
        }
    }

    public static void changeFeatureString(String featureName, int featureNum, String inputString) {
        if (!canDispatchFeature(featureNum)) return;
        boolean changed = FeatureStateStore.updateString(context, featureName, featureNum, inputString);
        if (changed) {
            dispatchNativeChanges(featureNum, featureName, 0, 0L, false, inputString);
        }
    }

    public static void forceSyncString(String featureName, int featureNum, String inputString, boolean callNative) {
        if (!canDispatchFeature(featureNum)) return;
        FeatureStateStore.updateString(context, featureName, featureNum, inputString, true);
        if (callNative) {
            dispatchNativeChanges(featureNum, featureName, 0, 0L, false, inputString);
        }
    }

    public static void changeFeatureBool(String featureName, int featureNum, boolean bool) {
        if (featureNum == -1) {
            FeatureStateStore.setSaveEnabled(context, bool);
            loadPref = bool;
            if (bool) {
                sessionLoadPref = true;
            }
            dispatchNativeChanges(featureNum, featureName, 0, 0L, bool, null);
            return;
        }
        if (featureNum == -3) {
            boolean changed = FeatureStateStore.updateBool(context, featureName, featureNum, bool);
            isExpanded = bool;
            if (changed) {
                dispatchNativeChanges(featureNum, featureName, 0, 0L, bool, null);
            }
            return;
        }
        if (!nativeSessionReady) return;
        boolean changed = FeatureStateStore.updateBool(context, featureName, featureNum, bool);
        if (changed) {
            dispatchNativeChanges(featureNum, featureName, 0, 0L, bool, null);
        }
    }

    public static void forceSyncBool(String featureName, int featureNum, boolean bool, boolean callNative) {
        if (featureNum == -1) {
            return;
        }
        if (!canDispatchFeature(featureNum)) return;
        FeatureStateStore.updateBool(context, featureName, featureNum, bool, true);
        if (featureNum == -3) {
            isExpanded = bool;
        }
        if (callNative) {
            dispatchNativeChanges(featureNum, featureName, 0, 0L, bool, null);
        }
    }

    // Legacy read aliases — kept side-effect-free (no native Changes() call)
    public static int loadPrefInt(String featureName, int featureNum) {
        return readInitialInt(featureName, featureNum, 0);
    }

    public static long loadPrefLong(String featureName, int featureNum) {
        return readInitialLong(featureName, featureNum, 0L);
    }

    public static boolean loadPrefBool(String featureName, int featureNum, boolean bDef) {
        return readInitialBool(featureName, featureNum, bDef);
    }

    public static String loadPrefString(String featureName, int featureNum) {
        return readInitialString(featureName, featureNum, "");
    }

    // ================================================================
    // Constructors & Legacy SharedPreferences helpers
    // ================================================================
    private Preferences(Context context) {
        sharedPreferences = context.getApplicationContext().getSharedPreferences(
                context.getPackageName() + "_preferences",
                Context.MODE_PRIVATE
        );
    }

    private Preferences(Context context, String preferencesName) {
        sharedPreferences = context.getApplicationContext().getSharedPreferences(
                preferencesName,
                Context.MODE_PRIVATE
        );
    }

    public static Preferences with(Context context) {
        if (prefsInstance == null) {
            prefsInstance = new Preferences(context);
        }
        return prefsInstance;
    }

    public static Preferences with(Context context, boolean forceInstantiation) {
        if (forceInstantiation) {
            prefsInstance = new Preferences(context);
        }
        return prefsInstance;
    }

    public static Preferences with(Context context, String preferencesName) {
        if (prefsInstance == null) {
            prefsInstance = new Preferences(context, preferencesName);
        }
        return prefsInstance;
    }

    public static Preferences with(Context context, String preferencesName,
                                   boolean forceInstantiation) {
        if (forceInstantiation) {
            prefsInstance = new Preferences(context, preferencesName);
        }
        return prefsInstance;
    }

    public String readString(String what) {
        return sharedPreferences.getString(what, DEFAULT_STRING_VALUE);
    }

    public String readString(int what) {
        try {
            return sharedPreferences.getString(String.valueOf(what), DEFAULT_STRING_VALUE);
        } catch (java.lang.ClassCastException ex) {
            return "";
        }
    }

    public String readString(String what, String defaultString) {
        return sharedPreferences.getString(what, defaultString);
    }

    public void writeString(String where, String what) {
        sharedPreferences.edit().putString(where, what).apply();
    }

    public void writeString(int where, String what) {
        sharedPreferences.edit().putString(String.valueOf(where), what).apply();
    }

    public int readInt(String what) {
        return sharedPreferences.getInt(what, DEFAULT_INT_VALUE);
    }

    public int readInt(int what) {
        try {
            return sharedPreferences.getInt(String.valueOf(what), DEFAULT_INT_VALUE);
        } catch (java.lang.ClassCastException ex) {
            return 0;
        }
    }

    public int readInt(String what, int defaultInt) {
        return sharedPreferences.getInt(what, defaultInt);
    }

    public void writeInt(String where, int what) {
        sharedPreferences.edit().putInt(where, what).apply();
    }

    public void writeInt(int where, int what) {
        sharedPreferences.edit().putInt(String.valueOf(where), what).apply();
    }

    public double readDouble(String what) {
        if (!contains(what))
            return DEFAULT_DOUBLE_VALUE;
        return Double.longBitsToDouble(readLong(what));
    }

    public double readDouble(String what, double defaultDouble) {
        if (!contains(what))
            return defaultDouble;
        return Double.longBitsToDouble(readLong(what));
    }

    public void writeDouble(String where, double what) {
        writeLong(where, Double.doubleToRawLongBits(what));
    }

    public float readFloat(String what) {
        return sharedPreferences.getFloat(what, DEFAULT_FLOAT_VALUE);
    }

    public float readFloat(String what, float defaultFloat) {
        return sharedPreferences.getFloat(what, defaultFloat);
    }

    public void writeFloat(String where, float what) {
        sharedPreferences.edit().putFloat(where, what).apply();
    }

    public long readLong(String what) {
        return sharedPreferences.getLong(what, DEFAULT_LONG_VALUE);
    }

    public long readLong(String what, long defaultLong) {
        return sharedPreferences.getLong(what, defaultLong);
    }

    public void writeLong(String where, long what) {
        sharedPreferences.edit().putLong(where, what).apply();
    }

    public boolean readBoolean(String what) {
        return sharedPreferences.getBoolean(what, DEFAULT_BOOLEAN_VALUE);
    }

    public boolean readBoolean(int what) {
        return sharedPreferences.getBoolean(String.valueOf(what), DEFAULT_BOOLEAN_VALUE);
    }

    public boolean readBoolean(String what, boolean defaultBoolean) {
        return sharedPreferences.getBoolean(what, defaultBoolean);
    }

    public boolean readBoolean(int what, boolean defaultBoolean) {
        try {
            return sharedPreferences.getBoolean(String.valueOf(what), defaultBoolean);
        } catch (java.lang.ClassCastException ex) {
            return defaultBoolean;
        }
    }

    public void writeBoolean(String where, boolean what) {
        sharedPreferences.edit().putBoolean(where, what).apply();
    }

    public void writeBoolean(int where, boolean what) {
        sharedPreferences.edit().putBoolean(String.valueOf(where), what).apply();
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    public void putStringSet(final String key, final Set<String> value) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            sharedPreferences.edit().putStringSet(key, value).apply();
        } else {
            putOrderedStringSet(key, value);
        }
    }

    public void putOrderedStringSet(String key, Set<String> value) {
        int stringSetLength = 0;
        if (sharedPreferences.contains(key + LENGTH)) {
            stringSetLength = readInt(key + LENGTH);
        }
        writeInt(key + LENGTH, value.size());
        int i = 0;
        for (String aValue : value) {
            writeString(key + "[" + i + "]", aValue);
            i++;
        }
        for (; i < stringSetLength; i++) {
            remove(key + "[" + i + "]");
        }
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    public Set<String> getStringSet(final String key, final Set<String> defValue) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            return sharedPreferences.getStringSet(key, defValue);
        } else {
            return getOrderedStringSet(key, defValue);
        }
    }

    public Set<String> getOrderedStringSet(String key, final Set<String> defValue) {
        if (contains(key + LENGTH)) {
            LinkedHashSet<String> set = new LinkedHashSet<>();
            int stringSetLength = readInt(key + LENGTH);
            if (stringSetLength >= 0) {
                for (int i = 0; i < stringSetLength; i++) {
                    set.add(readString(key + "[" + i + "]"));
                }
            }
            return set;
        }
        return defValue;
    }

    public void remove(final String key) {
        if (contains(key + LENGTH)) {
            int stringSetLength = readInt(key + LENGTH);
            if (stringSetLength >= 0) {
                sharedPreferences.edit().remove(key + LENGTH).apply();
                for (int i = 0; i < stringSetLength; i++) {
                    sharedPreferences.edit().remove(key + "[" + i + "]").apply();
                }
            }
        }
        sharedPreferences.edit().remove(key).apply();
    }

    public boolean contains(final String key) {
        return sharedPreferences.contains(key);
    }

    public void clear() {
        sharedPreferences.edit().clear().apply();
    }
}