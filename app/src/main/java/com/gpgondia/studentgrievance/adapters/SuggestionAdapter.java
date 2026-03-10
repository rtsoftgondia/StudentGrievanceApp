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

public class SuggestionAdapter extends RecyclerView.Adapter<SuggestionAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Suggestion suggestion);
    }

    private final List<Suggestion>    list;
    private final OnItemClickListener listener;

    public SuggestionAdapter(List<Suggestion> list, OnItemClickListener listener) {
        this.list     = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_suggestion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Suggestion s  = list.get(position);
        Context    ctx = holder.itemView.getContext();

        holder.tvTitle.setText(s.getTitle());
        holder.tvMessage.setText(s.getMessage());
        holder.tvDate.setText(DateUtils.format(s.getTimestamp()));
        holder.tvStatus.setText(s.getStatus());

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

        holder.root.setOnClickListener(v -> listener.onItemClick(s));
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout root;
        TextView tvTitle, tvMessage, tvDate, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            root      = (LinearLayout) itemView;
            tvTitle   = itemView.findViewById(R.id.tv_title);
            tvMessage = itemView.findViewById(R.id.tv_message);
            tvDate    = itemView.findViewById(R.id.tv_date);
            tvStatus  = itemView.findViewById(R.id.tv_status);
        }
    }
}