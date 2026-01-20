package com.example.invictus_shubham;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import androidx.lifecycle.ViewModelProvider;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MessageCenterActivity extends BaseActivity {

    private static final String TAG = "MessageCenterActivity";

    private RecyclerView rvChatList;
    private ChatListAdapter chatAdapter;
    private List<com.example.invictus_shubham.domain.model.ChatSession> chatSessions;
    private LinearLayout emptyContainer;
    private TextView tvEmpty;
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private com.example.invictus_shubham.ui.viewmodel.ChatViewModel chatViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message_center);

        currentNavItem = 3; // 消息中心

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        chatViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.ChatViewModel.class);

        initViews();
        loadChatSessions();
        setupChatAdapter();
    }

    private void initViews() {
        rvChatList = findViewById(R.id.rvChatList);
        emptyContainer = findViewById(R.id.emptyContainer);
        tvEmpty = findViewById(R.id.tvEmpty);

        // 设置RecyclerView
        rvChatList.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadChatSessions() {
        // 获取当前用户的聊天会话
        String currentUserId = authViewModel.currentUserEmail();
        if (currentUserId == null || currentUserId.isEmpty()) {
            chatSessions = new ArrayList<>();
            showEmptyState();
            return;
        }

        chatViewModel.sessions(currentUserId).observe(this, sessions -> {
            chatSessions = sessions != null ? sessions : new ArrayList<>();
            if (chatSessions.isEmpty()) {
                showEmptyState();
            } else {
                hideEmptyState();
            }
            if (chatAdapter != null) {
                chatAdapter.updateData(chatSessions);
            }
            Log.d(TAG, "加载到的聊天会话数量: " + chatSessions.size());
        });
    }

    private void setupChatAdapter() {
        chatAdapter = new ChatListAdapter(this, chatSessions);
        rvChatList.setAdapter(chatAdapter);

        // 设置聊天会话点击事件
        chatAdapter.setOnItemClickListener(new ChatListAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                if (position >= 0 && position < chatSessions.size()) {
                    com.example.invictus_shubham.domain.model.ChatSession session = chatSessions.get(position);
                    openChatWithUser(session.getOtherUserId(), session.getOtherUserName());
                }
            }
        });
    }

    private void openChatWithUser(String userId, String userName) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("otherUserId", userId);
        intent.putExtra("otherUserName", userName);
        startActivity(intent);
    }

    private void showEmptyState() {
        rvChatList.setVisibility(View.GONE);
        emptyContainer.setVisibility(View.VISIBLE);
        tvEmpty.setText("暂无聊天记录");
    }

    private void hideEmptyState() {
        rvChatList.setVisibility(View.VISIBLE);
        emptyContainer.setVisibility(View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentNavItem = 3; // 消息中心
        updateNavSelection(3);
    }
}
