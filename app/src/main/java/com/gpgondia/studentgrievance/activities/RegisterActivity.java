package com.gpgondia.studentgrievance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.models.User;

public class RegisterActivity extends BaseActivity {

    private TextInputEditText etName, etEnrollmentNo, etMobile, etEmail, etPassword, etConfirmPassword;
    private MaterialAutoCompleteTextView actvDepartment;
    private LinearLayout btnRegister;
    private ProgressBar progressBar;
    private FirebaseAuth auth;

    private final String[] DEPARTMENTS = {
            "Information Technology", "Computer Engineering", "Civil Engineering",
            "Mechanical Engineering", "Electrical Engineering", "Electronics & Telecommunication"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth              = FirebaseAuth.getInstance();
        etName            = findViewById(R.id.et_name);
        etEnrollmentNo    = findViewById(R.id.et_enrollment_no);
        etMobile          = findViewById(R.id.et_mobile);
        actvDepartment    = findViewById(R.id.actv_department);
        etEmail           = findViewById(R.id.et_email);
        etPassword        = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister       = findViewById(R.id.btn_register);
        progressBar       = findViewById(R.id.progress_bar);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_dropdown, DEPARTMENTS);
        actvDepartment.setAdapter(adapter);
        actvDepartment.setOnClickListener(v -> actvDepartment.showDropDown());

        btnRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tv_login).setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String name      = etName.getText() != null ? etName.getText().toString().trim() : "";
        String enrollNo  = etEnrollmentNo.getText() != null ? etEnrollmentNo.getText().toString().trim() : "";
        String mobile    = etMobile.getText() != null ? etMobile.getText().toString().trim() : "";
        String dept      = actvDepartment.getText().toString().trim();
        String email     = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password  = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String confirmPw = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name))     { etName.setError("Name required");            return; }
        if (TextUtils.isEmpty(enrollNo)) { etEnrollmentNo.setError("Enrollment no. required"); return; }
        if (TextUtils.isEmpty(mobile))   { etMobile.setError("Mobile required");        return; }
        if (mobile.length() != 10)       { etMobile.setError("Enter valid 10-digit mobile"); return; }
        if (TextUtils.isEmpty(dept))     { actvDepartment.setError("Department required"); return; }
        if (TextUtils.isEmpty(email))    { etEmail.setError("Email required");           return; }
        if (password.length() < 6)       { etPassword.setError("Min 6 characters");     return; }
        if (!password.equals(confirmPw)) { etConfirmPassword.setError("Passwords do not match"); return; }

        setLoading(true);
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token -> {
                        User user = new User(uid, name, email, enrollNo, dept, "student", mobile, token);
                        FirebaseDatabase.getInstance().getReference("users").child(uid).setValue(user)
                                .addOnSuccessListener(unused -> {
                                    setLoading(false);
                                    Toast.makeText(this, "✅ Registration successful!", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(this, StudentDashboardActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                })
                                .addOnFailureListener(e -> {
                                    setLoading(false);
                                    Toast.makeText(this, "DB error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                    });
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean loading) {
        btnRegister.setAlpha(loading ? 0.5f : 1.0f);
        btnRegister.setClickable(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}