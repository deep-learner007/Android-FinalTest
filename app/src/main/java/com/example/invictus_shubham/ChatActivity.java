package com.example.invictus_shubham;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ChatActivity extends AppCompatActivity {

    private static final String TAG = "ChatActivity";

    private TextView tvUserName;
    private RecyclerView rvMessages;
    private EditText etMessage;
    private ImageButton btnSend;
    private ImageButton btnBack;

    private MessageAdapter messageAdapter;
    private List<com.example.invictus_shubham.domain.model.Message> messages;

    private String currentUserId;
    private String otherUserId;
    private String otherUserName;

    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private com.example.invictus_shubham.ui.viewmodel.ChatViewModel chatViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // 隐藏标题栏
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        chatViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.ChatViewModel.class);

        // 初始化视图
        initViews();

        // 获取聊天信息
        boolean chatInfoLoaded = getChatInfoFromIntent();
        if (!chatInfoLoaded) {
            Toast.makeText(this, "无法获取聊天对象信息", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 获取当前用户ID
        currentUserId = authViewModel.currentUserEmail();
        if (currentUserId == null || currentUserId.isEmpty()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            Intent loginIntent = new Intent(this, Login.class);
            loginIntent.putExtra("target_activity", "ChatActivity");
            loginIntent.putExtra("otherUserId", otherUserId);
            loginIntent.putExtra("otherUserName", otherUserName);
            startActivity(loginIntent);
            finish();
            return;
        }

        // 初始化消息列表
        messages = new ArrayList<>();
        messageAdapter = new MessageAdapter(this, messages, currentUserId);
        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        rvMessages.setAdapter(messageAdapter);

        // 加载消息
        loadMessages();

        // 设置监听器
        setupListeners();

        // 确保聊天会话存在
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tvUserName);
        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnBack = findViewById(R.id.btnBack);
    }

    private boolean getChatInfoFromIntent() {
        Intent intent = getIntent();
        if (intent != null) {
            // 尝试从多种可能的参数名称中获取聊天对象ID
            otherUserId = intent.getStringExtra("otherUserId");
            if (otherUserId == null || otherUserId.isEmpty()) {
                otherUserId = intent.getStringExtra("other_user_id");
            }
            if (otherUserId == null || otherUserId.isEmpty()) {
                otherUserId = intent.getStringExtra("sellerId");
            }
            if (otherUserId == null || otherUserId.isEmpty()) {
                otherUserId = intent.getStringExtra("book_seller_email");
            }

            // 尝试从多种可能的参数名称中获取聊天对象名称
            otherUserName = intent.getStringExtra("otherUserName");
            if (otherUserName == null || otherUserName.isEmpty()) {
                otherUserName = intent.getStringExtra("other_user_name");
            }
            if (otherUserName == null || otherUserName.isEmpty()) {
                otherUserName = intent.getStringExtra("sellerName");
            }
            if (otherUserName == null || otherUserName.isEmpty()) {
                otherUserName = intent.getStringExtra("book_seller");
            }

            if (otherUserName != null && !otherUserName.isEmpty()) {
                tvUserName.setText(otherUserName);
            } else {
                tvUserName.setText("未知用户");
                otherUserName = "未知用户";
            }
        }

        // 确保有聊天对象ID
        if (otherUserId == null || otherUserId.isEmpty()) {
            return false;
        }

        return true;
    }

    private void loadMessages() {
        chatViewModel.conversation(currentUserId, otherUserId).observe(this, loadedMessages -> {
            messages.clear();
            if (loadedMessages != null) {
                messages.addAll(loadedMessages);
            }
            messageAdapter.notifyDataSetChanged();
            scrollToBottom();
        });
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage();
            }
        });
    }

    private void sendMessage() {
        String messageText = etMessage.getText().toString().trim();
        if (messageText.isEmpty()) {
            return;
        }

        chatViewModel.sendMessage(currentUserId, otherUserId, messageText);
        etMessage.setText("");
    }

    private void scrollToBottom() {
        if (messages.size() > 0) {
            rvMessages.scrollToPosition(messages.size() - 1);
        }
    }
}
