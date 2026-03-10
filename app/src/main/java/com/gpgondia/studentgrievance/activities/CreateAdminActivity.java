package com.gpgondia.studentgrievance.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.adapters.AdminListAdapter;
import com.gpgondia.studentgrievance.databinding.ActivityCreateAdminBinding;
import com.gpgondia.studentgrievance.models.User;

import java.util.ArrayList;
import java.util.List;

public class CreateAdminActivity extends BaseActivity {

    private ActivityCreateAdminBinding binding;
    private AdminListAdapter adminListAdapter;
    private final List<User> adminList = new ArrayList<>();

    private static final String[] DEPARTMENTS = {
            "Information Technology",
            "Computer Engineering",
            "Civil Engineering",
            "Mechanical Engineering",
            "Electrical Engineering",
            "Electronics & Telecommunication"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateAdminBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Manage HOD Admins");
        }

        // Department dropdown
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(
                this, R.layout.item_dropdown, DEPARTMENTS);
        binding.actvDepartment.setAdapter(deptAdapter);
        binding.actvDepartment.setOnClickListener(v -> binding.actvDepartment.showDropDown());

        setupRecyclerView();
        loadAdmins();

        binding.btnCreateAdmin.setOnClickListener(v -> createAdmin());
    }

    private void setupRecyclerView() {
        adminListAdapter = new AdminListAdapter(adminList, this::deleteAdmin);
        binding.recyclerViewAdmins.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewAdmins.setAdapter(adminListAdapter);
    }

    private void loadAdmins() {
        FirebaseDatabase.getInstance()
                .getReference("users")
                .orderByChild("role")
                .equalTo("admin")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        adminList.clear();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            try {
                                String uid   = s.child("uid").getValue(String.class);
                                String name  = s.child("name").getValue(String.class);
                                String email = s.child("email").getValue(String.class);
                                String dept  = s.child("department").getValue(String.class);
                                String role  = s.child("role").getValue(String.class);
                                String mobile = s.child("mobile").getValue(String.class);
                                String token = s.child("fcmToken").getValue(String.class);

                                // enrollmentNo may be stored as Long or String — handle both
                                Object rawEnroll = s.child("enrollmentNo").getValue();
                                String enrollNo  = rawEnroll != null ? String.valueOf(rawEnroll) : "";

                                User u = new User(
                                        uid   != null ? uid   : s.getKey(),
                                        name  != null ? name  : "",
                                        email != null ? email : "",
                                        enrollNo,
                                        dept  != null ? dept  : "",
                                        role  != null ? role  : "admin",
                                        mobile  != null ? mobile  : "",
                                        token != null ? token : ""
                                );
                                adminList.add(u);
                            } catch (Exception e) {
                                android.util.Log.e("CreateAdminActivity",
                                        "Error parsing user: " + e.getMessage());
                            }
                        }
                        adminListAdapter.notifyDataSetChanged();
                        binding.tvNoAdmins.setVisibility(
                                adminList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                    @Override
                    public void onCancelled(DatabaseError e) {
                        android.util.Log.e("CreateAdminActivity", "DB error: " + e.getMessage());
                    }
                });
    }

    private void createAdmin() {
        String name   = binding.etAdminName.getText().toString().trim();
        String dept   = binding.actvDepartment.getText().toString().trim();
        String email  = binding.etAdminEmail.getText().toString().trim();
        String mobile = binding.etAdminMobile.getText().toString().trim();
        String pass   = binding.etAdminPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name))   { binding.etAdminName.setError("Name required");       return; }
        if (TextUtils.isEmpty(dept))   { binding.actvDepartment.setError("Department required"); return; }
        if (TextUtils.isEmpty(email))  { binding.etAdminEmail.setError("Email required");      return; }
        if (TextUtils.isEmpty(mobile)) { binding.etAdminMobile.setError("Mobile required");    return; }
        if (mobile.length() != 10)     { binding.etAdminMobile.setError("Enter 10-digit mobile"); return; }
        if (pass.length() < 6)         { binding.etAdminPassword.setError("Min 6 characters"); return; }

        setLoading(true);

        // Create auth account for the new HOD admin
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(result -> {
                    String uid  = result.getUser().getUid();
                    User newAdmin = new User(uid, name, email, "HOD", dept, "admin", mobile, "");
                    FirebaseDatabase.getInstance()
                            .getReference("users").child(uid)
                            .setValue(newAdmin)
                            .addOnSuccessListener(unused -> {
                                setLoading(false);
                                Toast.makeText(this,
                                        "HOD Admin created for " + dept, Toast.LENGTH_SHORT).show();
                                clearForm();
                                // Sign back in as superadmin — creating a new user signs you out
                                // We avoid this by using Admin SDK in production; here we just inform.
                                Toast.makeText(this,
                                        "⚠️ Please log in again as Super Admin.",
                                        Toast.LENGTH_LONG).show();
                            })
                            .addOnFailureListener(e -> {
                                setLoading(false);
                                Toast.makeText(this, "DB error: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    String msg = e.getMessage();
                    if (e instanceof FirebaseAuthException) {
                        String code = ((FirebaseAuthException) e).getErrorCode();
                        if ("ERROR_EMAIL_ALREADY_IN_USE".equals(code))
                            msg = "Email already in use.";
                    }
                    Toast.makeText(this, "Failed: " + msg, Toast.LENGTH_LONG).show();
                });
    }

    private void deleteAdmin(User admin) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Remove Admin")
                .setMessage("Remove HOD access for " + admin.getName()
                        + " (" + admin.getDepartment() + ")?")
                .setPositiveButton("Remove", (d, w) -> {
                    // Downgrade role to student instead of deleting auth account
                    FirebaseDatabase.getInstance()
                            .getReference("users").child(admin.getUid())
                            .child("role").setValue("student")
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this,
                                            admin.getName() + " downgraded to student.",
                                            Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Failed: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearForm() {
        binding.etAdminName.setText("");
        binding.actvDepartment.setText("");
        binding.etAdminEmail.setText("");
        binding.etAdminMobile.setText("");
        binding.etAdminPassword.setText("");
    }

    private void setLoading(boolean loading) {
        binding.btnCreateAdmin.setAlpha(loading ? 0.5f : 1.0f);
        binding.btnCreateAdmin.setClickable(!loading);
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}