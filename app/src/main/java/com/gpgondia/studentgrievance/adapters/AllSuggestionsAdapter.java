package com.gpgondia.studentgrievance.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.gpgondia.studentgrievance.R;
import com.gpgondia.studentgrievance.models.Suggestion;
import com.gpgondia.studentgrievance.utils.DateUtils;

import java.util.List;

public class AllSuggestionsAdapter extends RecyclerView.Adapter<AllSuggestionsAdapter.ViewHolder> {

    private final List<Suggestion> list;

    public AllSuggestionsAdapter(List<Suggestion> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_all_suggestion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Suggestion s   = list.get(position);
        Context    ctx = holder.itemView.getContext();

        holder.tvTitle.setText(s.getTitle());
        holder.tvMessage.setText(s.getMessage());
        holder.tvStudentName.setText(s.getStudentName());
        holder.tvDepartment.setText(s.getDepartment());
        holder.tvDate.setText(DateUtils.format(s.getTimestamp()));
        holder.tvStatus.setText(s.getStatus());

        // Admin reply visibility
        String reply = s.getAdminReply();
        if (reply != null && !reply.isEmpty()) {
            holder.layoutReply.setVisibility(View.VISIBLE);
            holder.tvAdminReplyLabel.setVisibility(View.VISIBLE);
            holder.tvAdminReply.setVisibility(View.VISIBLE);
            holder.tvAdminReply.setText(reply);
        } else {
            holder.layoutReply.setVisibility(View.GONE);
        }

        // Status chip colour
        int color;
        switch (s.getStatus() != null ? s.getStatus() : "") {
            case "ACCEPTED": color = R.color.status_accepted; break;
            case "REVIEWED": color = R.color.status_reviewed; break;
            case "REJECTED": color = R.color.status_rejected; break;
            default:         color = R.color.status_pending;  break;
        }
        holder.tvStatus.setBackgroundTintList(
                ContextCompat.getColorStateList(ctx, color));
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout cardView;
        LinearLayout layoutReply;
        TextView tvTitle, tvMessage, tvStudentName, tvDepartment,
                tvDate, tvStatus, tvAdminReplyLabel, tvAdminReply;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView          = itemView.findViewById(R.id.card_view);
            layoutReply       = itemView.findViewById(R.id.layout_reply);
            tvTitle           = itemView.findViewById(R.id.tv_title);
            tvMessage         = itemView.findViewById(R.id.tv_message);
            tvStudentName     = itemView.findViewById(R.id.tv_student_name);
            tvDepartment      = itemView.findViewById(R.id.tv_department);
            tvDate            = itemView.findViewById(R.id.tv_date);
            tvStatus          = itemView.findViewById(R.id.tv_status);
            tvAdminReplyLabel = itemView.findViewById(R.id.tv_admin_reply_label);
            tvAdminReply      = itemView.findViewById(R.id.tv_admin_reply);
        }
    }
}