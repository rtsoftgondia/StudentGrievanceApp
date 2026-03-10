package com.gpgondia.studentgrievance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.databinding.ActivityStudentDashboardBinding;

public class StudentDashboardActivity extends BaseActivity {

    private ActivityStudentDashboardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        loadUserInfo();
        setupClickListeners();
        loadStats();
    }

    private void loadUserInfo() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        FirebaseDatabase.getInstance()
                .getReference("users").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        String name = snapshot.child("name").getValue(String.class);
                        String dept = snapshot.child("department").getValue(String.class);
                        binding.tvWelcome.setText("Welcome, " + (name != null ? name : "Student") + "!");
                        binding.tvDepartment.setText(dept != null ? dept : "");
                    }
                    @Override public void onCancelled(DatabaseError e) { }
                });
    }

    private void setupClickListeners() {
        binding.cardSubmitSuggestion.setOnClickListener(v ->
                startActivity(new Intent(this, SubmitSuggestionActivity.class)));

        binding.cardMySubmissions.setOnClickListener(v ->
                startActivity(new Intent(this, MySubmissionsActivity.class)));

        binding.cardCommunityBoard.setOnClickListener(v ->
                startActivity(new Intent(this, AllSuggestionsActivity.class)));
    }

    private void loadStats() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        FirebaseDatabase.getInstance()
                .getReference("suggestions")
                .orderByChild("studentUid")
                .equalTo(uid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        int total = 0, pending = 0, accepted = 0;
                        for (DataSnapshot s : snapshot.getChildren()) {
                            total++;
                            String status = s.child("status").getValue(String.class);
                            if ("PENDING".equals(status) || "REVIEWED".equals(status)) pending++;
                            if ("ACCEPTED".equals(status)) accepted++;
                        }
                        binding.tvTotalCount.setText(String.valueOf(total));
                        binding.tvPendingCount.setText(String.valueOf(pending));
                        binding.tvAcceptedCount.setText(String.valueOf(accepted));
                    }
                    @Override public void onCancelled(DatabaseError e) { }
                });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Yes", (d, w) -> {
                        FirebaseAuth.getInstance().signOut();
                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}