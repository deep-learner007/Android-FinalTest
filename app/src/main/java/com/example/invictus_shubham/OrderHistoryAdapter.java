package com.example.invictus_shubham;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.HistoryViewHolder> {
    private final Context context;
    private List<com.example.invictus_shubham.domain.model.OrderHistory> historyList;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    public OrderHistoryAdapter(Context context, List<com.example.invictus_shubham.domain.model.OrderHistory> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        com.example.invictus_shubham.domain.model.OrderHistory history = historyList.get(position);
        holder.status.setText(com.example.invictus_shubham.util.OrderStatusTextUtils.text(history.getFromStatus()) + " → " + com.example.invictus_shubham.util.OrderStatusTextUtils.text(history.getToStatus()));
        holder.time.setText(dateFormat.format(new Date(history.getChangedAt())));
        holder.note.setText(history.getNote() != null ? history.getNote() : "");
    }

    @Override
    public int getItemCount() {
        return historyList != null ? historyList.size() : 0;
    }

    public void updateData(List<com.example.invictus_shubham.domain.model.OrderHistory> newList) {
        historyList = newList;
        notifyDataSetChanged();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView status;
        TextView time;
        TextView note;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            status = itemView.findViewById(R.id.historyStatus);
            time = itemView.findViewById(R.id.historyTime);
            note = itemView.findViewById(R.id.historyNote);
        }
    }
}
