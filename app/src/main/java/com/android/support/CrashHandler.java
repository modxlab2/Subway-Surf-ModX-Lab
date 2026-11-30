package com.android.support;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.Thread.UncaughtExceptionHandler;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class CrashHandler {

    private static final String TAG = "AppCrash";
    public static final UncaughtExceptionHandler DEFAULT_UNCAUGHT_EXCEPTION_HANDLER =
            Thread.getDefaultUncaughtExceptionHandler();
    private static final AtomicBoolean HANDLING_CRASH = new AtomicBoolean(false);

    private CrashHandler() { }

    public static void init(final Context app, final boolean overlayRequired) {
        final Context safeApp = (app != null && app.getApplicationContext() != null)
                ? app.getApplicationContext()
                : app;
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {

            @Override
            public void uncaughtException(Thread thread, Throwable throwable) {
                if (!HANDLING_CRASH.compareAndSet(false, true)) {
                    delegateOrExit(thread, throwable);
                    return;
                }
                try {
                    handleUncaughtException(safeApp, thread, throwable);
                } catch (Throwable ignored) {
                } finally {
                    delegateOrExit(thread, throwable);
                }
            }
        });
    }

    private static void handleUncaughtException(final Context app, Thread thread, Throwable throwable) {
        try {
            Preferences.flush("crash");
        } catch (Throwable ignored) { }

        if (app == null || throwable == null) return;

        final String time = new SimpleDateFormat("yyyy_MM_dd-HH_mm_ss", Locale.US).format(new Date());
        final String fileName = "mod_menu_crash_" + time + ".txt";

        File baseDir = app.getExternalFilesDir("crash_logs");
        if (baseDir == null) {
            baseDir = new File(app.getFilesDir(), "crash_logs");
        }
        File crashFile = new File(baseDir, fileName);

        String versionName = "unknown";
        long versionCode = 0;
        try {
            PackageInfo packageInfo = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
            if (packageInfo != null) {
                if (packageInfo.versionName != null) versionName = packageInfo.versionName;
                versionCode = Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode()
                        : packageInfo.versionCode;
            }
        } catch (PackageManager.NameNotFoundException ignored) {
        } catch (Throwable ignored) { }

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        pw.flush();
        String fullStackTrace = sw.toString();
        pw.close();

        StringBuilder devInfo = new StringBuilder();
        devInfo.append("************* Crash Head ****************\n");
        devInfo.append("Time Of Crash      : ").append(time).append('\n');
        devInfo.append("Thread             : ").append(thread != null ? thread.getName() : "unknown").append('\n');
        devInfo.append("Device Manufacturer: ").append(Build.MANUFACTURER).append('\n');
        devInfo.append("Device Model       : ").append(Build.MODEL).append('\n');
        devInfo.append("Android Version    : ").append(Build.VERSION.RELEASE).append('\n');
        devInfo.append("Android SDK        : ").append(Build.VERSION.SDK_INT).append('\n');
        devInfo.append("App VersionName    : ").append(versionName).append('\n');
        devInfo.append("App VersionCode    : ").append(versionCode).append('\n');
        devInfo.append("************* Crash Head ****************\n\n");
        devInfo.append(fullStackTrace);

        boolean written = false;
        try {
            writeFile(crashFile, devInfo.toString());
            written = true;
        } catch (IOException ignored) { }

        Log.e(TAG, "Crash saved=" + written + " file=" + crashFile.getAbsolutePath(), throwable);

        if (Looper.myLooper() != Looper.getMainLooper()) {
            try {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Toast.makeText(app, "App encountered an unexpected error", Toast.LENGTH_SHORT).show();
                        } catch (Throwable ignored) { }
                    }
                });
            } catch (Throwable ignored) { }
        }
    }

    private static void writeFile(File file, String content) throws IOException {
        File parentFile = file.getParentFile();
        if (parentFile != null && !parentFile.exists() && !parentFile.mkdirs() && !parentFile.exists()) {
            throw new IOException("Unable to create crash_logs dir");
        }
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(file);
            fos.write(content.getBytes("UTF-8"));
            fos.flush();
        } finally {
            if (fos != null) {
                try { fos.close(); } catch (IOException ignored) { }
            }
        }
    }

    private static void delegateOrExit(Thread thread, Throwable throwable) {
        if (DEFAULT_UNCAUGHT_EXCEPTION_HANDLER != null) {
            DEFAULT_UNCAUGHT_EXCEPTION_HANDLER.uncaughtException(thread, throwable);
        } else {
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(2);
        }
    }
}
