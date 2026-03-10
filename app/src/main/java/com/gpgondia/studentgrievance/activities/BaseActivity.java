package com.gpgondia.studentgrievance.activities;

import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

/**
 * Base activity that disables edge-to-edge on Android 15 (API 35).
 * Without this, the app content draws behind system bars and the
 * toolbar / navigation items become unreachable.
 */
public class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Opt out of edge-to-edge — keep content within system bar bounds
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        super.onCreate(savedInstanceState);
    }
}