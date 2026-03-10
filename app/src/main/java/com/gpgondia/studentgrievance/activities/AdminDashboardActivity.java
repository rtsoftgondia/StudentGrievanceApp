package com.gpgondia.studentgrievance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.adapters.SuggestionAdapter;
import com.gpgondia.studentgrievance.databinding.ActivityAdminDashboardBinding;
import com.gpgondia.studentgrievance.models.Suggestion;
import com.gpgondia.studentgrievance.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends BaseActivity {

    private ActivityAdminDashboardBinding binding;
    private SuggestionAdapter adapter;
    private final List<Suggestion> allList      = new ArrayList<>();
    private final List<Suggestion> filteredList = new ArrayList<>();
    private String currentFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        boolean isSuperAdmin = SessionManager.isSuperAdmin();
        String  dept         = SessionManager.getDepartment();
        String  name         = SessionManager.getName() != null ? SessionManager.getName() : "Admin";

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle(isSuperAdmin ? "Principal Dashboard" : "HOD Dashboard");

        // Profile banner
        binding.tvAdminName.setText(name);
        binding.tvAdminRole.setText(isSuperAdmin ? "Principal / Super Admin" : "HOD — " + dept);
        // Avatar initial letter
        String initial = name.length() > 0 ? String.valueOf(name.charAt(0)).toUpperCase() : "A";
        binding.tvAvatarLetter.setText(initial);

        // Quick action cards
        binding.cardDeptComplaints.setOnClickListener(v -> {
            binding.recyclerView.smoothScrollToPosition(0);
            applyFilter("ALL");
        });
        binding.cardAllStudents.setOnClickListener(v ->
                startActivity(new Intent(this, HODStudentsActivity.class)));
        binding.cardCommunityBoard.setOnClickListener(v ->
                startActivity(new Intent(this, AllSuggestionsActivity.class)));
        binding.cardProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        if (isSuperAdmin) {
            binding.cardManageAdmins.setVisibility(View.VISIBLE);
            binding.cardManageAdmins.setOnClickListener(v ->
                    startActivity(new Intent(this, CreateAdminActivity.class)));
        } else {
            binding.cardManageAdmins.setVisibility(View.GONE);
        }

        setupRecyclerView();
        setupFilterChips();
        loadSuggestions();
    }

    private void setupRecyclerView() {
        adapter = new SuggestionAdapter(filteredList, suggestion -> {
            Intent intent = new Intent(this, AdminSuggestionDetailActivity.class);
            intent.putExtra("suggestion_id", suggestion.getId());
            startActivity(intent);
        });
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupFilterChips() {
        binding.chipAll.setOnClickListener(v      -> applyFilter("ALL"));
        binding.chipPending.setOnClickListener(v  -> applyFilter("PENDING"));
        binding.chipReviewed.setOnClickListener(v -> applyFilter("REVIEWED"));
        binding.chipAccepted.setOnClickListener(v -> applyFilter("ACCEPTED"));
        binding.chipRejected.setOnClickListener(v -> applyFilter("REJECTED"));
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        filteredList.clear();
        for (Suggestion s : allList) {
            if ("ALL".equals(filter) || filter.equals(s.getStatus()))
                filteredList.add(s);
        }
        adapter.notifyDataSetChanged();
        binding.tvSectionTitle.setText("ALL".equals(filter) ? "All Submissions" : filter + " Submissions");
        binding.tvEmpty.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadSuggestions() {
        binding.progressBar.setVisibility(View.VISIBLE);
        // SuperAdmin → all; HOD → their dept only
        Query query = SessionManager.isSuperAdmin()
                ? FirebaseDatabase.getInstance().getReference("suggestions")
                : FirebaseDatabase.getInstance().getReference("suggestions")
                .orderByChild("department").equalTo(SessionManager.getDepartment());

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                binding.progressBar.setVisibility(View.GONE);
                allList.clear();
                for (DataSnapshot s : snapshot.getChildren()) {
                    Suggestion sg = s.getValue(Suggestion.class);
                    if (sg != null) allList.add(0, sg);
                }
                updateStats();
                applyFilter(currentFilter);
            }
            @Override
            public void onCancelled(DatabaseError error) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void updateStats() {
        int pending = 0, reviewed = 0, accepted = 0, rejected = 0;
        for (Suggestion s : allList) {
            switch (s.getStatus() != null ? s.getStatus() : "") {
                case "PENDING":  pending++;  break;
                case "REVIEWED": reviewed++; break;
                case "ACCEPTED": accepted++; break;
                case "REJECTED": rejected++; break;
            }
        }
        binding.tvTotalCount.setText(String.valueOf(allList.size()));
        binding.tvPendingCount.setText(String.valueOf(pending));
        binding.tvReviewedCount.setText(String.valueOf(reviewed));
        binding.tvAcceptedCount.setText(String.valueOf(accepted));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        if (id == R.id.action_logout) {
            new AlertDialog.Builder(this)
                    .setTitle("Logout").setMessage("Are you sure?")
                    .setPositiveButton("Yes", (d, w) -> {
                        SessionManager.clear();
                        FirebaseAuth.getInstance().signOut();
                        startActivity(new Intent(this, LoginActivity.class)
                                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    })
                    .setNegativeButton("Cancel", null).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}