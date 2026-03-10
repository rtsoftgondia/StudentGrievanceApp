package com.gpgondia.studentgrievance.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.models.User;
import java.util.List;

public class StudentListAdapter extends RecyclerView.Adapter<StudentListAdapter.ViewHolder> {

    private final List<User> list;

    public StudentListAdapter(List<User> list) { this.list = list; }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        User u = list.get(position);
        h.tvName.setText(u.getName());
        h.tvEnroll.setText("Enr: " + u.getEnrollmentNo());
        h.tvDept.setText(u.getDepartment());
        h.tvMobile.setText(u.getMobile() != null && !u.getMobile().isEmpty()
                ? "📞 " + u.getMobile() : "No mobile");
    }

    @Override public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEnroll, tvDept, tvMobile;
        ViewHolder(@NonNull View v) {
            super(v);
            tvName   = v.findViewById(R.id.tv_student_name);
            tvEnroll = v.findViewById(R.id.tv_enrollment);
            tvDept   = v.findViewById(R.id.tv_dept);
            tvMobile = v.findViewById(R.id.tv_mobile);
        }
    }
}