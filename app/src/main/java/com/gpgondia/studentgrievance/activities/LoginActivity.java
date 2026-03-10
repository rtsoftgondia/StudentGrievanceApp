package com.gpgondia.studentgrievance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.android.material.textfield.TextInputEditText;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.utils.MyFirebaseMessagingService;
import com.gpgondia.studentgrievance.utils.SessionManager;

public class LoginActivity extends BaseActivity {

    private TextInputEditText etEmail, etPassword;
    private LinearLayout btnLogin;
    private ProgressBar progressBar;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth        = FirebaseAuth.getInstance();
        etEmail     = findViewById(R.id.et_email);
        etPassword  = findViewById(R.id.et_password);
        btnLogin    = findViewById(R.id.btn_login);
        progressBar = findViewById(R.id.progress_bar);

        btnLogin.setOnClickListener(v -> attemptLogin());

        TextView tvRegister = findViewById(R.id.tv_register);
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String pass  = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        if (TextUtils.isEmpty(email)) { etEmail.setError("Email required"); return; }
        if (pass.length() < 6)        { etPassword.setError("Min 6 characters"); return; }

        setLoading(true);
        auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    // Save fresh FCM token (also uploads any token stashed while logged out)
                    FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token -> {
                        MyFirebaseMessagingService.saveTokenToFirebase(uid, token);
                        // Clear any stashed pending token
                        getSharedPreferences("fcm_prefs", MODE_PRIVATE)
                                .edit().remove("pending_token").apply();
                    });
                    fetchRoleAndNavigate(uid);
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void fetchRoleAndNavigate(String uid) {
        FirebaseDatabase.getInstance().getReference("users").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        setLoading(false);
                        String role = snapshot.child("role").getValue(String.class);
                        String name = snapshot.child("name").getValue(String.class);
                        String dept = snapshot.child("department").getValue(String.class);
                        if (role == null) role = "student";
                        SessionManager.set(uid, name, role, dept);
                        Intent intent = ("superadmin".equals(role) || "admin".equals(role))
                                ? new Intent(LoginActivity.this, AdminDashboardActivity.class)
                                : new Intent(LoginActivity.this, StudentDashboardActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    }
                    @Override public void onCancelled(DatabaseError e) { setLoading(false); }
                });
    }

    private void setLoading(boolean loading) {
        btnLogin.setAlpha(loading ? 0.5f : 1.0f);
        btnLogin.setClickable(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}