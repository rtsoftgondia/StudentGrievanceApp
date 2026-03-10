package com.gpgondia.studentgrievance.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.databinding.ActivitySuggestionDetailBinding;
import com.gpgondia.studentgrievance.utils.DateUtils;

public class SuggestionDetailActivity extends BaseActivity {

    private ActivitySuggestionDetailBinding binding;
    private DatabaseReference suggestionRef;
    private ValueEventListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySuggestionDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Suggestion Details");
        }

        String id = getIntent().getStringExtra("suggestion_id");
        if (id != null) {
            suggestionRef = FirebaseDatabase.getInstance()
                    .getReference("suggestions").child(id);
            startListening();
        }
    }

    /**
     * Use a persistent real-time listener so the reply updates
     * instantly if the admin sends it while the student has this
     * screen open — and also ensures the latest data on open.
     */
    private void startListening() {
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                // Read each field directly — avoids issues with
                // getValue(Suggestion.class) missing partial nodes
                String title      = val(snapshot, "title");
                String message    = val(snapshot, "message");
                String department = val(snapshot, "department");
                String status     = val(snapshot, "status");
                String adminReply = val(snapshot, "adminReply");
                Long   timestamp  = snapshot.child("timestamp").getValue(Long.class);

                binding.tvTitle.setText(title);
                binding.tvMessage.setText(message);
                binding.tvDepartment.setText(department);
                binding.tvDate.setText(DateUtils.format(timestamp != null ? timestamp : 0L));
                binding.tvStatus.setText(status);
                applyStatusColor(status);

                // Show reply card only when reply is non-empty
                if (adminReply != null && !adminReply.trim().isEmpty()) {
                    binding.cardAdminReply.setVisibility(View.VISIBLE);
                    binding.tvAdminReply.setText(adminReply);
                } else {
                    binding.cardAdminReply.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(DatabaseError e) { }
        };

        suggestionRef.addValueEventListener(listener);
    }

    private String val(DataSnapshot snapshot, String key) {
        String v = snapshot.child(key).getValue(String.class);
        return v != null ? v : "";
    }

    private void applyStatusColor(String status) {
        int color;
        if (status == null) status = "";
        switch (status) {
            case "ACCEPTED": color = R.color.status_accepted; break;
            case "REVIEWED": color = R.color.status_reviewed; break;
            case "REJECTED": color = R.color.status_rejected; break;
            default:         color = R.color.status_pending;  break;
        }
        binding.tvStatus.setBackgroundTintList(
                ContextCompat.getColorStateList(this, color));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove listener to avoid memory leaks
        if (suggestionRef != null && listener != null) {
            suggestionRef.removeEventListener(listener);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}