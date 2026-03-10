package com.gpgondia.studentgrievance.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.utils.SessionManager;

public class SplashActivity extends BaseActivity {

    // Runtime permission launcher for POST_NOTIFICATIONS (Android 13+)
    private final ActivityResultLauncher<String> notifPermLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> { /* proceed regardless — permission just asked once */ });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // ── Request POST_NOTIFICATIONS on Android 13+ ──────────────────────
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
        // ───────────────────────────────────────────────────────────────────

        LinearLayout btnLogin    = findViewById(R.id.btn_login);
        LinearLayout btnRegister = findViewById(R.id.btn_register);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            btnLogin.setVisibility(View.GONE);
            btnRegister.setVisibility(View.GONE);
            new Handler(Looper.getMainLooper()).postDelayed(
                    () -> fetchRoleAndNavigate(currentUser.getUid()), 1200);
        } else {
            btnLogin.setVisibility(View.VISIBLE);
            btnRegister.setVisibility(View.VISIBLE);
            btnLogin.setOnClickListener(v ->
                    startActivity(new Intent(this, LoginActivity.class)));
            btnRegister.setOnClickListener(v ->
                    startActivity(new Intent(this, RegisterActivity.class)));
        }
    }

    private void fetchRoleAndNavigate(String uid) {
        FirebaseDatabase.getInstance()
                .getReference("users").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        String role = snapshot.child("role").getValue(String.class);
                        String name = snapshot.child("name").getValue(String.class);
                        String dept = snapshot.child("department").getValue(String.class);
                        SessionManager.set(uid, name, role, dept);

                        Intent intent;
                        if ("superadmin".equals(role) || "admin".equals(role)) {
                            intent = new Intent(SplashActivity.this, AdminDashboardActivity.class);
                        } else {
                            intent = new Intent(SplashActivity.this, StudentDashboardActivity.class);
                        }
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                        finish();
                    }
                });
    }
}