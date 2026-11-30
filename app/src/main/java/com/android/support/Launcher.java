package com.android.support;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.View;

public class Launcher extends Service {

    private static final int FOREGROUND_NOTIF_ID = 0x4D584C01;
    private static final String CHANNEL_ID = "modx_overlay_service";
    private static final long TICK_INTERVAL_MS = 1000L;

    private Menu menu;
    private Handler tickHandler;
    private Runnable tickRunnable;
    private boolean foregroundStarted = false;
    private int lastProcessImportance = -1;

    @Override
    public void onCreate() {
        super.onCreate();
        ensureForegroundService();
        ensureMenuInitialized();
        startTicker();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ensureForegroundService();
        ensureMenuInitialized();
        if (menu != null && !menu.isMenuStopped()) {
            menu.ensureOverlayAttached();
            menu.setVisibility(View.VISIBLE);
        }
        startTicker();
        return Service.START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void ensureMenuInitialized() {
        if (menu != null && !menu.isMenuStopped()) {
            menu.ensureOverlayAttached();
            return;
        }
        if (Menu.instance != null) {
            try {
                Menu.instance.onDestroy();
            } catch (Throwable ignored) { }
        }
        menu = new Menu(this);
        menu.SetWindowManagerWindowService();
        menu.ShowMenu();
    }

    private void ensureForegroundService() {
        if (foregroundStarted) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
                    NotificationChannel channel = new NotificationChannel(
                            CHANNEL_ID,
                            "ModX Overlay",
                            NotificationManager.IMPORTANCE_LOW
                    );
                    channel.setDescription("Keeps the ModX floating overlay active");
                    channel.setShowBadge(false);
                    channel.enableLights(false);
                    channel.enableVibration(false);
                    channel.setSound(null, null);
                    nm.createNotificationChannel(channel);
                }
            }

            Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    ? new Notification.Builder(this, CHANNEL_ID)
                    : new Notification.Builder(this);

            int iconRes = 0;
            try {
                iconRes = getApplicationInfo().icon;
            } catch (Throwable ignored) { }
            if (iconRes == 0) {
                iconRes = android.R.drawable.ic_menu_manage;
            }

            builder.setSmallIcon(iconRes)
                    .setContentTitle("ModX Lab")
                    .setContentText("Overlay running")
                    .setOngoing(true);

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                builder.setPriority(Notification.PRIORITY_MIN);
            }

            Notification notification = builder.build();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(FOREGROUND_NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(FOREGROUND_NOTIF_ID, notification);
            }
            foregroundStarted = true;
        } catch (Throwable ignored) {
            // Do not crash if FGS promotion is restricted on an OS restart or notification denial
        }
    }

    private void startTicker() {
        if (tickHandler == null) {
            tickHandler = new Handler(Looper.getMainLooper());
        }
        if (tickRunnable == null) {
            tickRunnable = new Runnable() {
                @Override
                public void run() {
                    tick();
                    if (tickHandler != null && tickRunnable != null) {
                        tickHandler.postDelayed(tickRunnable, TICK_INTERVAL_MS);
                    }
                }
            };
        }
        tickHandler.removeCallbacks(tickRunnable);
        tickHandler.post(tickRunnable);
    }

    private void stopTicker() {
        if (tickHandler != null && tickRunnable != null) {
            tickHandler.removeCallbacks(tickRunnable);
        }
    }

    private void tick() {
        if (menu == null) return;
        if (menu.isMenuStopped()) {
            // User explicitly killed the menu via Hold-to-Kill
            menu = null;
            stopTicker();
            if (foregroundStarted) {
                try { stopForeground(true); } catch (Throwable ignored) { }
                foregroundStarted = false;
            }
            stopSelf();
            return;
        }

        menu.ensureOverlayAttached();
        menu.setVisibility(View.VISIBLE);

        int importance = ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
        try {
            ActivityManager.RunningAppProcessInfo info = new ActivityManager.RunningAppProcessInfo();
            ActivityManager.getMyMemoryState(info);
            importance = info.importance;
        } catch (Throwable ignored) { }

        boolean inForeground = (importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE);
        boolean resumedFromBackground = inForeground
                && lastProcessImportance > ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE;
        lastProcessImportance = importance;

        menu.onForegroundTick(resumedFromBackground);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (menu != null && !menu.isMenuStopped()) {
            menu.reapplyWindowLayoutParams();
        }
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (menu != null && !menu.isMenuStopped()) {
            menu.reapplyWindowLayoutParams();
        }
    }

    @Override
    public void onTaskRemoved(Intent intent) {
        super.onTaskRemoved(intent);
        Preferences.flush("launcher_onTaskRemoved");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopTicker();
        tickRunnable = null;
        tickHandler = null;
        Preferences.flush("launcher_onDestroy");
        if (menu != null) {
            Menu m = menu;
            menu = null;
            if (!m.isMenuStopped()) {
                m.onDestroy();
            }
        }
        if (foregroundStarted) {
            try {
                stopForeground(true);
            } catch (Throwable ignored) { }
            foregroundStarted = false;
        }
    }
}
