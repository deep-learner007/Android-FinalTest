package com.example.invictus_shubham;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class Login extends AppCompatActivity {
    private static final String TAG = "LoginDebug";

    private EditText user_email, password;
    private com.google.android.material.button.MaterialButton loginBtn;
    private TextView registerLink;
    private ImageButton backButton;
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 检查登录状态
        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        if (authViewModel.isLoggedIn()) {
            navigateToDashboard();
            return;
        }

        setContentView(R.layout.activity_login);

        Log.d(TAG, "=== 登录页面启动 ===");

        user_email = findViewById(R.id.Login_email);
        password = findViewById(R.id.Login_password);
        loginBtn = findViewById(R.id.login_button);
        registerLink = findViewById(R.id.register_link);
        backButton = findViewById(R.id.back_button);

        // 返回按钮点击事件
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 注册链接点击事件
        registerLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Login.this, Registeration.class));
            }
        });

        // 登录按钮点击事件
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = user_email.getText().toString().trim().toLowerCase();
                String pwd = password.getText().toString().trim();

                if (TextUtils.isEmpty(email)) {
                    user_email.setError("请输入邮箱地址！");
                    user_email.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(pwd)) {
                    password.setError("请输入密码！");
                    password.requestFocus();
                    return;
                }

                if (pwd.length() < 6) {
                    password.setError("密码至少需要6位！");
                    password.requestFocus();
                    return;
                }

                Toast.makeText(Login.this, "正在登录...", Toast.LENGTH_SHORT).show();
                authViewModel.login(email, pwd);
            }
        });

        authViewModel.getAuthState().observe(this, state -> {
            if (state == null) {
                return;
            }
            if (state.getError() != null) {
                String errorMessage;
                if ("USER_NOT_FOUND".equals(state.getError())) {
                    errorMessage = "该邮箱未注册，请先注册";
                } else if ("INVALID_PASSWORD".equals(state.getError())) {
                    errorMessage = "密码错误，请重试";
                } else {
                    errorMessage = "登录失败，请重试";
                }
                Toast.makeText(Login.this, errorMessage, Toast.LENGTH_LONG).show();
            }
            if (state.getData() != null) {
                Toast.makeText(Login.this, "登录成功！欢迎 " + state.getData().getName(), Toast.LENGTH_SHORT).show();
                navigateToDashboard();
            }
        });
    }

    private void navigateToDashboard() {
        Log.d(TAG, "跳转到Dashboard");
        // 检查是否有来自其他界面的跳转请求
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("target_activity")) {
            String targetActivity = intent.getStringExtra("target_activity");
            if ("ChatActivity".equals(targetActivity)) {
                // 如果是从聊天界面跳转过来的，登录成功后跳回聊天界面
                String otherUserId = intent.getStringExtra("otherUserId");
                String otherUserName = intent.getStringExtra("otherUserName");
                
                Intent chatIntent = new Intent(Login.this, ChatActivity.class);
                chatIntent.putExtra("otherUserId", otherUserId);
                chatIntent.putExtra("otherUserName", otherUserName);
                chatIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(chatIntent);
                finish();
                return;
            }
        }
        
        // 默认跳转到Dashboard
        Intent dashboardIntent = new Intent(Login.this, Dashboard.class);
        dashboardIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(dashboardIntent);
        finish();
    }
}
