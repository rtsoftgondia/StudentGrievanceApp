package com.gpgondia.studentgrievance.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.utils.SessionManager;

public class ProfileActivity extends BaseActivity {

    private TextView         tvName, tvEmail, tvDepartment, tvRole, tvMobile;
    private TextInputEditText etCurrentPw, etNewPw, etConfirmPw;
    private LinearLayout     btnChangePw;
    private ProgressBar      progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Profile");
        }

        // Bind views
        tvName       = findViewById(R.id.tv_name);
        tvEmail      = findViewById(R.id.tv_email);
        tvDepartment = findViewById(R.id.tv_department);
        tvRole       = findViewById(R.id.tv_role);
        tvMobile     = findViewById(R.id.tv_mobile);
        etCurrentPw  = findViewById(R.id.et_current_password);
        etNewPw      = findViewById(R.id.et_new_password);
        etConfirmPw  = findViewById(R.id.et_confirm_password);
        btnChangePw  = findViewById(R.id.btn_change_password);
        progressBar  = findViewById(R.id.progress_bar);

        btnChangePw.setOnClickListener(v -> changePassword());
        loadProfile();
    }

    private void loadProfile() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;
        FirebaseDatabase.getInstance().getReference("users").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot s) {
                        tvName.setText(s.child("name").getValue(String.class));
                        tvEmail.setText(s.child("email").getValue(String.class));
                        tvDepartment.setText(s.child("department").getValue(String.class));
                        tvRole.setText(formatRole(s.child("role").getValue(String.class)));
                        String mob = s.child("mobile").getValue(String.class);
                        tvMobile.setText(mob != null && !mob.isEmpty() ? mob : "Not set");
                    }
                    @Override public void onCancelled(DatabaseError e) { }
                });
    }

    private String formatRole(String role) {
        if ("superadmin".equals(role)) return "Principal / Super Admin";
        if ("admin".equals(role))      return "HOD — " + SessionManager.getDepartment();
        return "Student";
    }

    private void changePassword() {
        String current = etCurrentPw.getText() != null
                ? etCurrentPw.getText().toString().trim() : "";
        String newPass  = etNewPw.getText() != null
                ? etNewPw.getText().toString().trim() : "";
        String confirm  = etConfirmPw.getText() != null
                ? etConfirmPw.getText().toString().trim() : "";

        if (TextUtils.isEmpty(current)) { etCurrentPw.setError("Required");             return; }
        if (newPass.length() < 6)       { etNewPw.setError("Min 6 characters");         return; }
        if (!newPass.equals(confirm))   { etConfirmPw.setError("Passwords do not match"); return; }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) return;

        setLoading(true);
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), current);
        user.reauthenticate(credential)
                .addOnSuccessListener(unused -> user.updatePassword(newPass)
                        .addOnSuccessListener(v -> {
                            setLoading(false);
                            Toast.makeText(this,
                                    "Password updated successfully!", Toast.LENGTH_SHORT).show();
                            etCurrentPw.setText("");
                            etNewPw.setText("");
                            etConfirmPw.setText("");
                        })
                        .addOnFailureListener(e -> {
                            setLoading(false);
                            Toast.makeText(this,
                                    "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }))
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this,
                            "Current password incorrect.", Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean loading) {
        btnChangePw.setAlpha(loading ? 0.5f : 1.0f);
        btnChangePw.setClickable(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}