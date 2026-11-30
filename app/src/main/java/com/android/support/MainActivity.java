package com.android.support;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

public class MainActivity extends Activity {

    private static final String KEY_HAS_LAUNCHED = "mxl_has_launched";
    public String GameActivity = "com.sybogames.chili.multidex.ChiliMultidexSupportActivity";
    public boolean hasLaunched = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            hasLaunched = savedInstanceState.getBoolean(KEY_HAS_LAUNCHED, false);
        }

        // ============================================================
        // ★ STEP 1: Install crash handler BEFORE anything else
        // ============================================================
        try {
            CrashHandler.init(getApplicationContext(), false);
        } catch (Throwable ignored) { }

        // Silent runtime gate
        if (!SecurityNative.preload(this)) {
            android.os.Process.killProcess(android.os.Process.myPid());
            return;
        }

        // ============================================================
        // ★ STEP 2: Launch game activity
        // ============================================================
        if (!hasLaunched) {
            hasLaunched = true;
            try {
                startActivity(new Intent(MainActivity.this,
                        Class.forName(GameActivity)));
            } catch (ClassNotFoundException e) {
                // Game not found — silently continue
            }
        }

        // ============================================================
        // ★ STEP 3: Start the mod menu
        // ============================================================
        Main.Start(this);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (outState != null) {
            outState.putBoolean(KEY_HAS_LAUNCHED, hasLaunched);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            Main.onDestroy();
        } catch (Throwable ignored) {
        }
    }
}