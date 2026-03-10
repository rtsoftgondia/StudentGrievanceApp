package com.gpgondia.studentgrievance.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.adapters.StudentListAdapter;
import com.gpgondia.studentgrievance.models.User;
import com.gpgondia.studentgrievance.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class HODStudentsActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvCount;
    private View tvEmpty;

    private StudentListAdapter adapter;
    private final List<User> studentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hodstudents);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Students — " + SessionManager.getDepartment());
        }

        recyclerView = findViewById(R.id.recycler_view);
        progressBar  = findViewById(R.id.progress_bar);
        tvCount      = findViewById(R.id.tv_count);
        tvEmpty      = findViewById(R.id.tv_empty);

        adapter = new StudentListAdapter(studentList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadStudents();
    }

    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);

        Query query;
        if (SessionManager.isSuperAdmin()) {
            query = FirebaseDatabase.getInstance().getReference("users");
        } else {
            query = FirebaseDatabase.getInstance().getReference("users")
                    .orderByChild("department")
                    .equalTo(SessionManager.getDepartment());
        }

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                studentList.clear();
                int count = 0;
                for (DataSnapshot s : snapshot.getChildren()) {
                    String role = s.child("role").getValue(String.class);
                    if ("student".equals(role)) {
                        try {
                            String uid   = s.child("uid").getValue(String.class);
                            String name  = s.child("name").getValue(String.class);
                            String email = s.child("email").getValue(String.class);
                            String dept  = s.child("department").getValue(String.class);
                            String mob   = s.child("mobile").getValue(String.class);
                            Object rawEn = s.child("enrollmentNo").getValue();
                            String enr   = rawEn != null ? String.valueOf(rawEn) : "";
                            User u = new User(uid, name, email, enr, dept,
                                    "student", mob != null ? mob : "", "");
                            studentList.add(u);
                            count++;
                        } catch (Exception ignored) { }
                    }
                }
                adapter.notifyDataSetChanged();
                tvCount.setText(count + " student(s) found");
                tvEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}