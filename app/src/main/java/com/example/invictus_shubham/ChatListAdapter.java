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

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ChatViewHolder> {

    private Context context;
    private List<com.example.invictus_shubham.domain.model.ChatSession> chatSessions;
    private OnItemClickListener listener;
    private SimpleDateFormat dateFormat;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public ChatListAdapter(Context context, List<com.example.invictus_shubham.domain.model.ChatSession> chatSessions) {
        this.context = context;
        this.chatSessions = chatSessions;
        this.dateFormat = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat_list, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        com.example.invictus_shubham.domain.model.ChatSession session = chatSessions.get(position);
        if (session == null) return;

        // 设置用户名
        holder.tvUserName.setText(session.getOtherUserName());

        // 设置最后一条消息
        String lastMessage = session.getLastMessage();
        if (lastMessage != null && !lastMessage.isEmpty()) {
            holder.tvLastMessage.setText(lastMessage);
        } else {
            holder.tvLastMessage.setText("暂无消息");
        }

        // 设置最后一条消息时间
        long lastMessageTime = session.getLastMessageTime();
        if (lastMessageTime > 0) {
            holder.tvTime.setText(dateFormat.format(new Date(lastMessageTime)));
        } else {
            holder.tvTime.setText("");
        }

        // 设置未读消息数
        int unreadCount = session.getUnreadCount();
        if (unreadCount > 0) {
            holder.tvUnreadCount.setVisibility(View.VISIBLE);
            holder.tvUnreadCount.setText(String.valueOf(unreadCount));
        } else {
            holder.tvUnreadCount.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return chatSessions != null ? chatSessions.size() : 0;
    }

    public void updateData(List<com.example.invictus_shubham.domain.model.ChatSession> newSessions) {
        this.chatSessions = newSessions;
        notifyDataSetChanged();
    }

    class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName;
        TextView tvLastMessage;
        TextView tvTime;
        TextView tvUnreadCount;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvUnreadCount = itemView.findViewById(R.id.tvUnreadCount);

            // 设置点击事件
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onItemClick(getAdapterPosition());
                    }
                }
            });
        }
    }
}
