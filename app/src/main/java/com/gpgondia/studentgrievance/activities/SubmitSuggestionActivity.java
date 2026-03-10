package com.gpgondia.studentgrievance.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.models.Suggestion;
import com.gpgondia.studentgrievance.utils.NotificationHelper;
import com.gpgondia.studentgrievance.utils.NotificationUtils;

public class SubmitSuggestionActivity extends BaseActivity {

    private TextInputEditText etTitle, etMessage;
    private LinearLayout btnSubmit;
    private ProgressBar progressBar;
    private DatabaseReference suggestionsRef;
    private String studentName, enrollmentNo, department, studentUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_suggestion);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Submit Suggestion");
        }

        etTitle     = findViewById(R.id.et_title);
        etMessage   = findViewById(R.id.et_message);
        btnSubmit   = findViewById(R.id.btn_submit);
        progressBar = findViewById(R.id.progress_bar);

        suggestionsRef = FirebaseDatabase.getInstance().getReference("suggestions");
        loadStudentInfo();
        btnSubmit.setOnClickListener(v -> submitSuggestion());
    }

    private void loadStudentInfo() {
        studentUid = FirebaseAuth.getInstance().getUid();
        if (studentUid == null) return;
        FirebaseDatabase.getInstance().getReference("users").child(studentUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        studentName  = snapshot.child("name").getValue(String.class);
                        Object rawEn = snapshot.child("enrollmentNo").getValue();
                        enrollmentNo = rawEn != null ? String.valueOf(rawEn) : "";
                        department   = snapshot.child("department").getValue(String.class);
                    }
                    @Override public void onCancelled(DatabaseError e) { }
                });
    }

    private void submitSuggestion() {
        String title   = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String message = etMessage.getText() != null ? etMessage.getText().toString().trim() : "";
        if (TextUtils.isEmpty(title))   { etTitle.setError("Title required");       return; }
        if (TextUtils.isEmpty(message)) { etMessage.setError("Message required");    return; }
        if (message.length() < 10)     { etMessage.setError("Min 10 characters");   return; }

        setLoading(true);
        String uid = FirebaseAuth.getInstance().getUid();
        String key = suggestionsRef.push().getKey();
        if (key == null || uid == null) { setLoading(false); return; }

        Suggestion sg = new Suggestion(key, uid,
                studentName  != null ? studentName  : "Unknown",
                enrollmentNo != null ? enrollmentNo : "N/A",
                department   != null ? department   : "N/A",
                title, message);

        suggestionsRef.child(key).setValue(sg)
                .addOnSuccessListener(unused -> {
                    setLoading(false);
                    Toast.makeText(this, "✅ Submitted successfully!", Toast.LENGTH_SHORT).show();
                    NotificationUtils.sendNotification(this, "Submission Confirmed",
                            "Your suggestion \"" + title + "\" has been received.");
                    String dept = department != null ? department : "N/A";
                    NotificationHelper.sendToDeptHOD(dept, "New Suggestion — " + dept,
                            (studentName != null ? studentName : "A student") + ": " + title);
                    NotificationHelper.sendToAllAdmins("New Submission",
                            (studentName != null ? studentName : "A student") + " (" + dept + "): " + title);
                    etTitle.setText("");
                    etMessage.setText("");
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean loading) {
        btnSubmit.setAlpha(loading ? 0.5f : 1.0f);
        btnSubmit.setClickable(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}