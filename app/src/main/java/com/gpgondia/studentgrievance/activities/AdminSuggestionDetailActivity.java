package com.gpgondia.studentgrievance.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.databinding.ActivityAdminSuggestionDetailBinding;
import com.gpgondia.studentgrievance.models.Suggestion;
import com.gpgondia.studentgrievance.utils.DateUtils;
import com.gpgondia.studentgrievance.utils.NotificationHelper;
import com.gpgondia.studentgrievance.utils.NotificationUtils;
import com.gpgondia.studentgrievance.utils.SessionManager;

import java.util.HashMap;
import java.util.Map;

public class AdminSuggestionDetailActivity extends AppCompatActivity {

    private ActivityAdminSuggestionDetailBinding binding;
    private DatabaseReference suggestionRef;
    private Suggestion currentSuggestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminSuggestionDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Suggestion Detail");
        }
        String id = getIntent().getStringExtra("suggestion_id");
        if (id != null) {
            suggestionRef = FirebaseDatabase.getInstance().getReference("suggestions").child(id);
            loadDetail();
        }
        binding.btnMarkReviewed.setOnClickListener(v -> updateStatus("REVIEWED"));
        binding.btnMarkAccepted.setOnClickListener(v -> updateStatus("ACCEPTED"));
        binding.btnMarkRejected.setOnClickListener(v -> updateStatus("REJECTED"));
        binding.btnSendReply.setOnClickListener(v -> sendReply());
    }

    private void loadDetail() {
        suggestionRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                currentSuggestion = snapshot.getValue(Suggestion.class);
                if (currentSuggestion == null) return;
                populateUI(currentSuggestion);
                applyPermissions(currentSuggestion);
            }
            @Override public void onCancelled(DatabaseError e) { }
        });
    }

    private void populateUI(Suggestion s) {
        binding.tvStudentName.setText(s.getStudentName());
        binding.tvEnrollmentNo.setText(s.getEnrollmentNo());
        binding.tvDepartment.setText(s.getDepartment());
        binding.tvDate.setText(DateUtils.format(s.getTimestamp()));
        binding.tvTitle.setText(s.getTitle());
        binding.tvMessage.setText(s.getMessage());
        binding.tvStatus.setText(s.getStatus());
        applyStatusColor(s.getStatus());
        if (s.getAdminReply() != null && !s.getAdminReply().isEmpty())
            binding.etReply.setText(s.getAdminReply());
    }

    private void applyPermissions(Suggestion s) {
        boolean canManage = SessionManager.canManage(s.getDepartment());
        binding.cardStatusActions.setVisibility(canManage ? View.VISIBLE : View.GONE);
        binding.cardReply.setVisibility(canManage ? View.VISIBLE : View.GONE);
        if (!canManage) binding.tvReadOnlyNotice.setVisibility(View.VISIBLE);
    }

    private void updateStatus(String newStatus) {
        if (currentSuggestion == null) return;
        Map<String, Object> updates = new HashMap<>();
        updates.put("status",    newStatus);
        updates.put("updatedAt", System.currentTimeMillis());
        suggestionRef.updateChildren(updates)
                .addOnSuccessListener(unused -> {
                    currentSuggestion.setStatus(newStatus);
                    binding.tvStatus.setText(newStatus);
                    applyStatusColor(newStatus);
                    Toast.makeText(this, "Status updated: " + newStatus, Toast.LENGTH_SHORT).show();

                    String adminName = SessionManager.getName() != null
                            ? SessionManager.getName() : "Admin";
                    String sTitle    = currentSuggestion.getTitle();

                    // 1. Notify the student
                    NotificationHelper.sendToStudent(
                            currentSuggestion.getStudentUid(),
                            "Suggestion " + newStatus,
                            "Your suggestion \"" + sTitle + "\" is now " + newStatus
                                    + " by " + adminName);

                    // 2. In-app confirmation for the admin acting
                    NotificationUtils.sendNotification(this,
                            "Status Updated",
                            sTitle + " → " + newStatus);

                    // 3. Notify all other admins about the update
                    NotificationHelper.sendToAllAdmins(
                            "Status Updated by " + adminName,
                            "\"" + sTitle + "\" marked " + newStatus
                                    + " (" + currentSuggestion.getDepartment() + ")");
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void sendReply() {
        String reply = binding.etReply.getText().toString().trim();
        if (TextUtils.isEmpty(reply)) { binding.etReply.setError("Reply cannot be empty"); return; }
        Map<String, Object> updates = new HashMap<>();
        updates.put("adminReply", reply);
        updates.put("updatedAt",  System.currentTimeMillis());
        suggestionRef.updateChildren(updates)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Reply sent!", Toast.LENGTH_SHORT).show();
                    String adminName = SessionManager.getName() != null ? SessionManager.getName() : "Admin";
                    // Notify student of reply
                    NotificationHelper.sendToStudent(
                            currentSuggestion.getStudentUid(),
                            "Reply from " + adminName,
                            "Your suggestion \"" + currentSuggestion.getTitle()
                                    + "\" received a reply.");
                    NotificationUtils.sendNotification(this, "Reply Sent",
                            "Reply sent for: " + currentSuggestion.getTitle());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void applyStatusColor(String status) {
        int color;
        switch (status != null ? status : "") {
            case "ACCEPTED": color = R.color.status_accepted; break;
            case "REVIEWED": color = R.color.status_reviewed; break;
            case "REJECTED": color = R.color.status_rejected; break;
            default:         color = R.color.status_pending;  break;
        }
        binding.tvStatus.setBackgroundTintList(
                ContextCompat.getColorStateList(this, color));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}