package com.android.support;

import android.app.Activity;
import android.app.Application;
import android.app.Service;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.IBinder;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public class Launcher extends Service {

    Menu menu;
    private Application.ActivityLifecycleCallbacks lifecycleCallbacks;
    private boolean hostBackgrounded = false;
    private final Set<Activity> startedActivities =
            Collections.newSetFromMap(new WeakHashMap<Activity, Boolean>());

    private void ensureMenuInitialized() {
        if (menu != null && !menu.isDestroyed()) {
            menu.ensureAttachedAndVisible();
            return;
        }
        menu = new Menu(this);
        menu.SetWindowManagerWindowService();
        menu.ShowMenu();
    }

    private void dispatchForegroundResumed(boolean wasEmpty) {
        if (!wasEmpty && !hostBackgrounded) {
            return;
        }
        hostBackgrounded = false;
        if (menu != null && !menu.isDestroyed()) {
            menu.onHostForegroundResumed();
        }
    }

    private void dispatchBackgrounded() {
        if (hostBackgrounded) return;
        hostBackgrounded = true;
        if (menu != null && !menu.isDestroyed()) {
            menu.onHostBackgrounded();
        }
    }

    private void registerActivityLifecycleHooks() {
        if (lifecycleCallbacks != null) return;
        Application app = getApplication();
        if (app == null) return;
        lifecycleCallbacks = new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) { }

            @Override
            public void onActivityStarted(Activity activity) {
                boolean wasEmpty = startedActivities.isEmpty();
                if (activity != null) {
                    startedActivities.add(activity);
                }
                dispatchForegroundResumed(wasEmpty);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                boolean wasEmpty = startedActivities.isEmpty();
                if (activity != null) {
                    startedActivities.add(activity);
                }
                dispatchForegroundResumed(wasEmpty);
            }

            @Override
            public void onActivityPaused(Activity activity) { }

            @Override
            public void onActivityStopped(Activity activity) {
                if (activity != null) {
                    startedActivities.remove(activity);
                }
                if (startedActivities.isEmpty()) {
                    dispatchBackgrounded();
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (activity != null) {
                    startedActivities.remove(activity);
                }
            }
        };
        app.registerActivityLifecycleCallbacks(lifecycleCallbacks);
    }

    private void unregisterActivityLifecycleHooks() {
        if (lifecycleCallbacks == null) return;
        Application app = getApplication();
        if (app != null) {
            try {
                app.unregisterActivityLifecycleCallbacks(lifecycleCallbacks);
            } catch (Exception ignored) { }
        }
        lifecycleCallbacks = null;
        startedActivities.clear();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ensureMenuInitialized();
        registerActivityLifecycleHooks();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ensureMenuInitialized();
        return Service.START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_UI_HIDDEN) {
            dispatchBackgrounded();
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (menu != null && !menu.isDestroyed()) {
            menu.onHostConfigurationChanged();
        }
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        if (menu != null) {
            menu.saveMenuUiState(true);
        }
        Preferences.flush("launcher_onTaskRemoved");
    }

    @Override
    public void onDestroy() {
        unregisterActivityLifecycleHooks();
        if (menu != null) {
            menu.saveMenuUiState(true);
        }
        Preferences.flush("launcher_onDestroy");
        if (menu != null) {
            menu.onDestroy();
            menu = null;
        }
        super.onDestroy();
    }
}
