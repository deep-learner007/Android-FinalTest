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

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private final Context context;
    private List<com.example.invictus_shubham.domain.model.Order> orders;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(com.example.invictus_shubham.domain.model.Order order);
    }

    public OrderAdapter(Context context, List<com.example.invictus_shubham.domain.model.Order> orders) {
        this.context = context;
        this.orders = orders;
    }

    public void setOnOrderClickListener(OnOrderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        com.example.invictus_shubham.domain.model.Order order = orders.get(position);
        holder.orderId.setText("订单号: " + order.getId());
        holder.orderStatus.setText("状态: " + com.example.invictus_shubham.util.OrderStatusTextUtils.text(order.getStatus()));
        holder.orderTime.setText("更新时间: " + dateFormat.format(new Date(order.getUpdatedAt())));
        holder.orderAmount.setText("金额: " + com.example.invictus_shubham.util.PriceUtils.formatAmount(order.getTotalPriceCents()));
        holder.orderTitle.setText(order.getBookTitle() != null ? order.getBookTitle() : "未知商品");
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }

    public void updateData(List<com.example.invictus_shubham.domain.model.Order> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView orderId;
        TextView orderStatus;
        TextView orderTime;
        TextView orderAmount;
        TextView orderTitle;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            orderId = itemView.findViewById(R.id.orderId);
            orderStatus = itemView.findViewById(R.id.orderStatus);
            orderTime = itemView.findViewById(R.id.orderTime);
            orderAmount = itemView.findViewById(R.id.orderAmount);
            orderTitle = itemView.findViewById(R.id.orderTitle);
        }
    }
}
