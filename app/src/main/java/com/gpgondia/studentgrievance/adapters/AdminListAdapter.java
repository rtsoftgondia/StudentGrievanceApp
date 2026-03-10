package com.gpgondia.studentgrievance.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.models.User;

import java.util.List;

public class AdminListAdapter extends RecyclerView.Adapter<AdminListAdapter.ViewHolder> {

    public interface OnDeleteListener { void onDelete(User admin); }

    private final List<User>       list;
    private final OnDeleteListener listener;

    public AdminListAdapter(List<User> list, OnDeleteListener listener) {
        this.list     = list;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        User u = list.get(position);
        h.tvName.setText(u.getName());
        h.tvDept.setText(u.getDepartment());
        h.tvEmail.setText(u.getEmail());
        h.btnRemove.setOnClickListener(v -> listener.onDelete(u));
    }

    @Override public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView     tvName, tvDept, tvEmail;
        LinearLayout btnRemove;

        ViewHolder(@NonNull View v) {
            super(v);
            tvName    = v.findViewById(R.id.tv_admin_name);
            tvDept    = v.findViewById(R.id.tv_admin_dept);
            tvEmail   = v.findViewById(R.id.tv_admin_email);
            btnRemove = v.findViewById(R.id.btn_remove_admin);
        }
    }
}