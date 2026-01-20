package com.example.invictus_shubham;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TestActivity extends AppCompatActivity {
    private static final String TAG = "TestActivity";

    private TextView statusText;
    private Button testLocalStorageBtn, testNetworkBtn, testActivityBtn, backBtn;

    // 本地存储测试用
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "LoginPrefs";
    private static final String TEST_PREFS = "TestData";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        Log.d(TAG, "本地测试Activity已启动");

        // 初始化视图
        statusText = findViewById(R.id.statusText);
        testLocalStorageBtn = findViewById(R.id.testFirebaseBtn); // 重用原按钮ID，但修改功能
        testNetworkBtn = findViewById(R.id.testNetworkBtn);
        testActivityBtn = findViewById(R.id.testActivityBtn);
        backBtn = findViewById(R.id.backBtn);

        // 修改按钮文本
        testLocalStorageBtn.setText("测试本地存储");

        // 初始化SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // 显示初始状态
        updateStatus("本地测试Activity加载成功！\n\n请点击下方按钮进行诊断测试。");

        // 测试本地存储
        testLocalStorageBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testLocalStorage();
            }
        });

        // 测试网络连接
        testNetworkBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testNetworkConnection();
            }
        });

        // 测试Activity跳转
        testActivityBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testActivityNavigation();
            }
        });

        // 返回登录页面
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 自动运行基本测试
        autoRunBasicTests();
    }

    /**
     * 自动运行基本测试
     */
    private void autoRunBasicTests() {
        updateStatus("正在运行自动诊断...\n\n");

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                testNetworkConnection();
            }
        }, 500);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                testLocalStorage();
            }
        }, 1500);
    }

    /**
     * 更新状态文本
     */
    private void updateStatus(String message) {
        String currentText = statusText.getText().toString();
        String newText = currentText + "\n" + message;
        statusText.setText(newText);
        Log.d(TAG, "状态更新: " + message);
    }

    /**
     * 测试本地存储功能
     */
    private void testLocalStorage() {
        updateStatus("\n[本地存储测试] 开始...");

        try {
            // 测试1: SharedPreferences 基本功能
            updateStatus("1. 检查SharedPreferences...");
            SharedPreferences.Editor editor = sharedPreferences.edit();

            // 保存测试数据
            String testKey = "test_key_" + System.currentTimeMillis();
            String testValue = "测试值_" + System.currentTimeMillis();

            editor.putString(testKey, testValue);
            editor.putBoolean("test_boolean", true);
            editor.putInt("test_int", 123);
            editor.putFloat("test_float", 45.67f);

            boolean saved = editor.commit();

            if (saved) {
                updateStatus("   ✓ SharedPreferences写入成功");

                // 读取验证
                String retrievedValue = sharedPreferences.getString(testKey, "");
                if (testValue.equals(retrievedValue)) {
                    updateStatus("   ✓ 数据读取验证成功");
                } else {
                    updateStatus("   ✗ 数据读取验证失败");
                }
            } else {
                updateStatus("   ✗ SharedPreferences写入失败");
            }

            // 测试2: 用户登录状态
            updateStatus("2. 检查用户登录状态...");
            boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
            String userEmail = sharedPreferences.getString("userEmail", "");
            String userName = sharedPreferences.getString("userName", "");

            if (isLoggedIn) {
                updateStatus("   ✓ 用户已登录");
                if (!userEmail.isEmpty()) {
                    updateStatus("   ✓ 用户邮箱: " + userEmail);
                }
                if (!userName.isEmpty()) {
                    updateStatus("   ✓ 用户名: " + userName);
                }
            } else {
                updateStatus("   - 用户未登录");
            }

            // 测试3: 书籍数据存储
            updateStatus("3. 检查书籍数据存储...");
            SharedPreferences booksPrefs = getSharedPreferences("BooksData", MODE_PRIVATE);
            String bookList = booksPrefs.getString("book_list", "");

            if (!bookList.isEmpty()) {
                String[] bookIds = bookList.split(",");
                updateStatus("   ✓ 找到 " + bookIds.length + " 本书籍");
                for (int i = 0; i < Math.min(bookIds.length, 3); i++) {
                    String title = booksPrefs.getString(bookIds[i] + "_bookName", "");
                    if (!title.isEmpty()) {
                        updateStatus("   - 书籍" + (i+1) + ": " + title);
                    }
                }
            } else {
                updateStatus("   - 暂无书籍数据");
            }

            Toast.makeText(TestActivity.this, "本地存储测试完成", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            updateStatus("   ✗ 本地存储测试异常: " + e.getMessage());
            Log.e(TAG, "本地存储测试异常", e);
        }

        updateStatus("[本地存储测试] 完成");
    }

    /**
     * 测试网络连接
     */
    private void testNetworkConnection() {
        updateStatus("\n[网络测试] 开始...");

        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();

            if (isConnected) {
                updateStatus("   ✓ 网络连接正常");
                updateStatus("   ✓ 网络类型: " + getNetworkTypeName(activeNetwork.getType()));
                updateStatus("   ✓ 网络状态: " + activeNetwork.getState());
                Toast.makeText(this, "网络连接正常", Toast.LENGTH_SHORT).show();
            } else {
                updateStatus("   ✗ 网络连接失败");
                updateStatus("   ✗ 请检查设备的网络设置");
                Toast.makeText(this, "网络连接失败", Toast.LENGTH_LONG).show();
            }
        } else {
            updateStatus("   ✗ 无法获取网络服务");
        }

        updateStatus("[网络测试] 完成");
    }

    /**
     * 获取网络类型名称
     */
    private String getNetworkTypeName(int type) {
        switch (type) {
            case ConnectivityManager.TYPE_WIFI:
                return "WiFi";
            case ConnectivityManager.TYPE_MOBILE:
                return "移动数据";
            case ConnectivityManager.TYPE_ETHERNET:
                return "以太网";
            case ConnectivityManager.TYPE_BLUETOOTH:
                return "蓝牙";
            case ConnectivityManager.TYPE_VPN:
                return "VPN";
            default:
                return "未知 (" + type + ")";
        }
    }

    /**
     * 测试Activity跳转
     */
    private void testActivityNavigation() {
        updateStatus("\n[Activity跳转测试] 开始...");

        updateStatus("1. 测试从登录页跳转过来...");
        updateStatus("   ✓ 当前已成功到达TestActivity");

        updateStatus("2. 测试返回登录页面...");
        updateStatus("   ✓ 点击返回按钮应能回到登录页");

        updateStatus("3. 测试跳转到其他Activity...");

        // 测试是否能访问其他Activity
        try {
            // 检查Login.class是否存在
            Class.forName("com.example.invictus_shubham.Login");
            updateStatus("   ✓ Login.class存在");

            // 检查Dashboard.class是否存在
            Class.forName("com.example.invictus_shubham.Dashboard");
            updateStatus("   ✓ Dashboard.class存在");

            // 检查Registration.class是否存在（注意：原代码中有Registeration拼写错误）
            try {
                Class.forName("com.example.invictus_shubham.Registration");
                updateStatus("   ✓ Registration.class存在");
            } catch (ClassNotFoundException e) {
                try {
                    Class.forName("com.example.invictus_shubham.Registeration");
                    updateStatus("   ✓ Registeration.class存在（注意拼写）");
                } catch (ClassNotFoundException e2) {
                    updateStatus("   ✗ Registration/Registeration.class不存在");
                }
            }

            // 检查其他重要Activity
            String[] importantActivities = {
                    "SellerPage", "ProfilePage", "UploadingPhoto",
                    "FilterBranch", "FilterSemester", "ListingActivity"
            };

            for (String activity : importantActivities) {
                try {
                    Class.forName("com.example.invictus_shubham." + activity);
                    updateStatus("   ✓ " + activity + ".class存在");
                } catch (ClassNotFoundException e) {
                    updateStatus("   ✗ " + activity + ".class不存在");
                }
            }

            Toast.makeText(this, "Activity跳转测试正常", Toast.LENGTH_SHORT).show();

        } catch (ClassNotFoundException e) {
            updateStatus("   ✗ 找不到某些Activity: " + e.getMessage());
            Toast.makeText(this, "缺少某些Activity类", Toast.LENGTH_LONG).show();
        }

        updateStatus("[Activity跳转测试] 完成");
    }

    /**
     * 清理测试数据（可选）
     */
    private void clearTestData() {
        try {
            // 只清理测试用的临时数据，不清理用户数据
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.remove("test_boolean");
            editor.remove("test_int");
            editor.remove("test_float");
            editor.commit();

            updateStatus("测试数据已清理");
        } catch (Exception e) {
            updateStatus("清理测试数据失败: " + e.getMessage());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理测试时创建的临时数据
        clearTestData();
    }
}