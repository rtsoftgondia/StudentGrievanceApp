package com.gpgondia.studentgrievance.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.adapters.AllSuggestionsAdapter;
import com.gpgondia.studentgrievance.databinding.ActivityAllSuggestionsBinding;
import com.gpgondia.studentgrievance.models.Suggestion;

import java.util.ArrayList;
import java.util.List;

public class AllSuggestionsActivity extends BaseActivity {

    private ActivityAllSuggestionsBinding binding;
    private AllSuggestionsAdapter adapter;
    private final List<Suggestion> allList      = new ArrayList<>();
    private final List<Suggestion> filteredList = new ArrayList<>();
    private String currentFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAllSuggestionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Community Board");
        }

        setupRecyclerView();
        setupFilterChips();
        loadAllSuggestions();
    }

    private void setupRecyclerView() {
        adapter = new AllSuggestionsAdapter(filteredList);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupFilterChips() {
        binding.chipAll.setOnClickListener(v      -> applyFilter("ALL"));
        binding.chipPending.setOnClickListener(v  -> applyFilter("PENDING"));
        binding.chipReviewed.setOnClickListener(v -> applyFilter("REVIEWED"));
        binding.chipAccepted.setOnClickListener(v -> applyFilter("ACCEPTED"));
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        filteredList.clear();
        for (Suggestion s : allList) {
            if ("ALL".equals(filter) || filter.equals(s.getStatus())) {
                filteredList.add(s);
            }
        }
        adapter.notifyDataSetChanged();
        binding.tvCount.setText(filteredList.size() + " suggestion(s)");
        binding.tvEmpty.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadAllSuggestions() {
        binding.progressBar.setVisibility(View.VISIBLE);

        FirebaseDatabase.getInstance()
                .getReference("suggestions")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        binding.progressBar.setVisibility(View.GONE);
                        allList.clear();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            Suggestion suggestion = s.getValue(Suggestion.class);
                            if (suggestion != null) allList.add(0, suggestion);
                        }
                        applyFilter(currentFilter);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        binding.progressBar.setVisibility(View.GONE);
                        Toast.makeText(AllSuggestionsActivity.this,
                                "Failed to load: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}