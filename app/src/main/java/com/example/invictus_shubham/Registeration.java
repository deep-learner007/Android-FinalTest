package com.example.invictus_shubham;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.regex.Pattern;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class Registeration extends AppCompatActivity {
    EditText registerFullname, registerEmailid, registerPassword, registerConpassword;
    com.google.android.material.button.MaterialButton register_user_new;
    TextView goToLogin;

    // QQ邮箱验证正则表达式
    private static final Pattern QQ_EMAIL_PATTERN = Pattern.compile("^[1-9][0-9]{4,}@qq\\.com$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registeration);

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);

        // 初始化视图
        registerFullname = findViewById(R.id.register_Fullname);
        registerEmailid = findViewById(R.id.register_Emailid);
        registerPassword = findViewById(R.id.set_password);
        registerConpassword = findViewById(R.id.set_con_password);
        register_user_new = findViewById(R.id.register_button_new);
        goToLogin = findViewById(R.id.go_to_login);

        register_user_new.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 提取用户输入的数据
                String fullname = registerFullname.getText().toString().trim();
                String email = registerEmailid.getText().toString().trim().toLowerCase();
                String password = registerPassword.getText().toString().trim();
                String conpassword = registerConpassword.getText().toString().trim();

                // 验证全名
                if (TextUtils.isEmpty(fullname)) {
                    registerFullname.setError("请输入姓名！");
                    registerFullname.requestFocus();
                    return;
                }

                // 验证邮箱
                if (TextUtils.isEmpty(email)) {
                    registerEmailid.setError("请输入邮箱地址！");
                    registerEmailid.requestFocus();
                    return;
                }

                // 验证邮箱格式
                if (!isValidEmail(email)) {
                    registerEmailid.setError("邮箱格式不正确！");
                    registerEmailid.requestFocus();
                    return;
                }

                // 验证是否为QQ邮箱
                if (!isValidQQEmail(email)) {
                    registerEmailid.setError("请使用QQ邮箱注册！");
                    registerEmailid.requestFocus();
                    return;
                }

                // 验证密码
                if (TextUtils.isEmpty(password)) {
                    registerPassword.setError("请输入密码！");
                    registerPassword.requestFocus();
                    return;
                }

                // 验证密码长度
                if (password.length() < 6) {
                    registerPassword.setError("密码至少需要6位");
                    registerPassword.requestFocus();
                    return;
                }

                // 验证确认密码
                if (!password.equals(conpassword)) {
                    registerConpassword.setError("两次输入的密码不一致！");
                    registerConpassword.requestFocus();
                    return;
                }

                authViewModel.register(fullname, email, password);
            }
        });

        // 跳转到登录界面
        goToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), Login.class);
                startActivity(intent);
                finish(); // 结束当前活动
            }
        });

        authViewModel.getAuthState().observe(this, state -> {
            if (state == null) {
                return;
            }
            if (state.getError() != null) {
                String errorMessage;
                if ("EMAIL_EXISTS".equals(state.getError())) {
                    errorMessage = "该邮箱已被注册";
                } else {
                    errorMessage = "注册失败，请重试";
                }
                Toast.makeText(Registeration.this, errorMessage, Toast.LENGTH_LONG).show();
            }
            if (state.getData() != null) {
                Toast.makeText(Registeration.this, "注册成功！欢迎 " + state.getData().getName(), Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getApplicationContext(), Dashboard.class);
                startActivity(intent);
                finish();
            }
        });
    }

    /**
     * 验证邮箱是否为有效的QQ邮箱
     * QQ邮箱格式：数字@qq.com，数字不能以0开头，至少5位数字
     */
    private boolean isValidQQEmail(String email) {
        return QQ_EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * 验证邮箱格式是否基本有效
     */
    private boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }
}
