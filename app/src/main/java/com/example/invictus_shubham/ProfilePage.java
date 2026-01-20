package com.example.invictus_shubham;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.example.invictus_shubham.util.PriceUtils;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ProfilePage extends BaseActivity {

    ImageView userAvatar;
    TextView userName, userEmail, userPhone, walletBalance;
    Button editProfileButton, myOrdersButton, myListingsButton, logoutButton, rechargeButton, withdrawButton;
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private com.example.invictus_shubham.ui.viewmodel.WalletViewModel walletViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_page);

        currentNavItem = 4;

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        walletViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.WalletViewModel.class);

        if (!authViewModel.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        Log.d("ProfilePage", "=== 个人中心页面启动 ===");
        Log.d("ProfilePage", "用户登录状态: " + authViewModel.isLoggedIn());
        Log.d("ProfilePage", "用户邮箱: " + authViewModel.currentUserEmail());
        Log.d("ProfilePage", "用户名: " + authViewModel.currentUserName());

        initViews();
        observeProfile();
        observeWallet();
        loadUserInfo();
        setupButtonListeners();
    }

    private void initViews() {
        userAvatar = findViewById(R.id.userAvatar);
        userName = findViewById(R.id.userName);
        userEmail = findViewById(R.id.userEmail);
        userPhone = findViewById(R.id.userPhone);
        walletBalance = findViewById(R.id.walletBalance);
        rechargeButton = findViewById(R.id.rechargeButton);
        withdrawButton = findViewById(R.id.withdrawButton);
        editProfileButton = findViewById(R.id.editProfileButton);
        myOrdersButton = findViewById(R.id.myOrdersButton);
        myListingsButton = findViewById(R.id.myListingsButton);
        logoutButton = findViewById(R.id.logoutButton);
    }

    private void loadUserInfo() {
        authViewModel.loadCurrentUser();
    }

    private void observeProfile() {
        authViewModel.getProfileState().observe(this, state -> {
            if (state == null || state.getData() == null) {
                return;
            }
            com.example.invictus_shubham.domain.model.User user = state.getData();
            String savedName = user.getName();
            String savedEmail = user.getEmail();
            String savedPhone = user.getPhone();

            if (savedName != null && !savedName.isEmpty() && !savedName.equals("用户")) {
                userName.setText(savedName);
            } else if (savedEmail != null && savedEmail.contains("@")) {
                userName.setText(savedEmail.split("@")[0]);
            } else {
                userName.setText("用户");
            }

            if (savedEmail != null && !savedEmail.isEmpty()) {
                userEmail.setText(savedEmail);
            } else {
                userEmail.setText("未设置邮箱");
            }

            if (savedPhone != null && !savedPhone.isEmpty()) {
                userPhone.setText(savedPhone);
            } else {
                userPhone.setText("点击设置联系方式");
            }
        });
    }

    private void observeWallet() {
        String userId = authViewModel.currentUserEmail();
        if (userId == null || userId.isEmpty()) {
            return;
        }
        walletViewModel.wallet(userId).observe(this, wallet -> {
            if (wallet != null) {
                walletBalance.setText(PriceUtils.formatAmount(wallet.getBalanceCents()));
            }
        });
        walletViewModel.getWalletState().observe(this, state -> {
            if (state == null) {
                return;
            }
            if (state.getError() != null && !state.getError().isEmpty()) {
                Toast.makeText(ProfilePage.this, state.getError(), Toast.LENGTH_SHORT).show();
            } else if (state.getData() != null) {
                walletBalance.setText(PriceUtils.formatAmount(state.getData().getBalanceCents()));
                Toast.makeText(ProfilePage.this, "余额已更新", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupButtonListeners() {
        // 编辑资料按钮
        editProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditProfileDialog();
            }
        });

        myOrdersButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfilePage.this, OrderTrackingActivity.class);
                startActivity(intent);
            }
        });

        // 我的发布按钮 - 跳转到 MyPublishActivity
        myListingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("ProfilePage", "点击我的发布按钮");
                Intent intent = new Intent(ProfilePage.this, MyPublishActivity.class);
                startActivity(intent);
            }
        });

        // 退出登录按钮
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutUser();
            }
        });

        rechargeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAmountDialog("充值金额", true);
            }
        });

        withdrawButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAmountDialog("提现金额", false);
            }
        });

        // 电话点击事件
        userPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditPhoneDialog();
            }
        });

        // 头像点击事件
        userAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfilePage.this, "修改头像功能开发中", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 显示编辑资料对话框
     */
    private void showEditProfileDialog() {
        // 创建对话框布局
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        EditText etName = dialogView.findViewById(R.id.etEditName);
        EditText etPhone = dialogView.findViewById(R.id.etEditPhone);

        // 设置当前值
        etName.setText(userName.getText().toString());
        etPhone.setText(userPhone.getText().toString());

        // 创建对话框
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("编辑资料")
                .setView(dialogView)
                .setPositiveButton("保存", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newPhone = etPhone.getText().toString().trim();

                    // 验证输入
                    if (newName.isEmpty()) {
                        Toast.makeText(ProfilePage.this, "请输入用户名", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 更新用户信息
                    authViewModel.updateProfile(newName, newPhone);
                    Toast.makeText(ProfilePage.this, "资料更新成功", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .create()
                .show();
    }

    /**
     * 显示编辑电话对话框
     */
    private void showEditPhoneDialog() {
        // 创建对话框布局
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_phone, null);
        EditText etPhone = dialogView.findViewById(R.id.etEditPhone);

        // 设置当前值
        etPhone.setText(userPhone.getText().toString());

        // 创建对话框
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("编辑手机号")
                .setView(dialogView)
                .setPositiveButton("保存", (dialog, which) -> {
                    String newPhone = etPhone.getText().toString().trim();

                    // 验证输入
                    if (newPhone.isEmpty()) {
                        Toast.makeText(ProfilePage.this, "请输入手机号", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 更新电话号码
                    authViewModel.updateProfile(null, newPhone);
                    userPhone.setText(newPhone);
                    Toast.makeText(ProfilePage.this, "手机号已更新", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .create()
                .show();
    }

    private void showAmountDialog(String title, boolean isRecharge) {
        EditText input = new EditText(this);
        input.setHint("请输入金额");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title)
                .setView(input)
                .setPositiveButton("确认", (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    long amountCents = PriceUtils.parsePriceCents(raw);
                    if (amountCents <= 0) {
                        Toast.makeText(ProfilePage.this, "请输入有效金额", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String userId = authViewModel.currentUserEmail();
                    if (userId == null || userId.isEmpty()) {
                        Toast.makeText(ProfilePage.this, "请先登录", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (isRecharge) {
                        walletViewModel.recharge(userId, amountCents, "PROFILE_RECHARGE");
                    } else {
                        walletViewModel.withdraw(userId, amountCents, "PROFILE_WITHDRAW");
                    }
                })
                .setNegativeButton("取消", null)
                .create()
                .show();
    }

    /**
     * 退出登录
     */
    private void logoutUser() {
        // 使用 LocalDataManager 登出
        authViewModel.logout();

        Toast.makeText(ProfilePage.this, "已退出登录", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(getApplicationContext(), Login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentNavItem = 4;
        initBottomNavigation();
        updateNavSelection(4);
        Log.d("ProfilePage", "ProfilePage恢复显示");
        loadUserInfo();
    }
}
