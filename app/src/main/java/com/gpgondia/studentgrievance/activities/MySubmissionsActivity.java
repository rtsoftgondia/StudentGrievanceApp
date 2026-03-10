package com.gpgondia.studentgrievance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.adapters.SuggestionAdapter;
import com.gpgondia.studentgrievance.databinding.ActivityMySubmissionsBinding;
import com.gpgondia.studentgrievance.models.Suggestion;

import java.util.ArrayList;
import java.util.List;

public class MySubmissionsActivity extends BaseActivity {

    private ActivityMySubmissionsBinding binding;
    private SuggestionAdapter adapter;
    private final List<Suggestion> suggestionList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMySubmissionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Submissions");
        }

        setupRecyclerView();
        loadSubmissions();
    }

    private void setupRecyclerView() {
        adapter = new SuggestionAdapter(suggestionList, suggestion -> {
            Intent intent = new Intent(this, SuggestionDetailActivity.class);
            intent.putExtra("suggestion_id", suggestion.getId());
            startActivity(intent);
        });
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void loadSubmissions() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        binding.progressBar.setVisibility(View.VISIBLE);

        FirebaseDatabase.getInstance()
                .getReference("suggestions")
                .orderByChild("studentUid")
                .equalTo(uid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        binding.progressBar.setVisibility(View.GONE);
                        suggestionList.clear();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            Suggestion suggestion = s.getValue(Suggestion.class);
                            if (suggestion != null) suggestionList.add(0, suggestion); // newest first
                        }
                        adapter.notifyDataSetChanged();
                        binding.tvEmpty.setVisibility(suggestionList.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        binding.progressBar.setVisibility(View.GONE);
                    }
                });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}