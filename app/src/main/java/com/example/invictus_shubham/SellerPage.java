package com.example.invictus_shubham;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import androidx.lifecycle.ViewModelProvider;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SellerPage extends BaseActivity {

    private EditText etBookTitle, etAuthor, etPrice, etSellerName, etPhone;
    private Spinner spinnerBookType, spinnerSemester, spinnerBranch, spinnerCondition;
    private Button btnSubmit;
    private Button btnScanBook;
    private static final int SCAN_REQUEST_CODE = 3001;

    private String selectedBookType = "";
    private String selectedSemester = "";
    private String selectedBranch = "";
    private String selectedCondition = "";
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_page);

        currentNavItem = 2;

        Log.d("SellerPage", "=== SellerPage启动 ===");

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);

        if (!authViewModel.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, Login.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return;
        }

        Log.d("SellerPage", "登录状态: " + authViewModel.isLoggedIn());
        Log.d("SellerPage", "用户邮箱: " + authViewModel.currentUserEmail());
        Log.d("SellerPage", "用户名: " + authViewModel.currentUserName());

        initViews();
        setupSpinners();
        setupClickListeners();
    }

    private void initViews() {
        Log.d("SellerPage", "开始初始化视图");

        etBookTitle = findViewById(R.id.book_name);
        etAuthor = findViewById(R.id.author_or_publication);
        etSellerName = findViewById(R.id.seller_name);
        etPhone = findViewById(R.id.phone_no);
        etPrice = findViewById(R.id.Price);
        btnSubmit = findViewById(R.id.submitBtn);
        btnScanBook = findViewById(R.id.btnScanBook);

        spinnerBookType = findViewById(R.id.spinner_book_type);
        spinnerSemester = findViewById(R.id.spinner_semester);
        spinnerBranch = findViewById(R.id.spinner_branch);
        spinnerCondition = findViewById(R.id.spinner_condition);

        Log.d("SellerPage", "视图初始化完成");
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> bookTypeAdapter = ArrayAdapter.createFromResource(
                this, R.array.book_types, android.R.layout.simple_spinner_item);
        bookTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBookType.setAdapter(bookTypeAdapter);
        spinnerBookType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedBookType = parent.getItemAtPosition(position).toString();
                    Log.d("SellerPage", "选择书籍类型: " + selectedBookType);
                } else {
                    selectedBookType = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedBookType = "";
            }
        });

        ArrayAdapter<CharSequence> semesterAdapter = ArrayAdapter.createFromResource(
                this, R.array.semesters, android.R.layout.simple_spinner_item);
        semesterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSemester.setAdapter(semesterAdapter);
        spinnerSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedSemester = parent.getItemAtPosition(position).toString();
                    Log.d("SellerPage", "选择学期: " + selectedSemester);
                } else {
                    selectedSemester = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedSemester = "";
            }
        });

        ArrayAdapter<CharSequence> branchAdapter = ArrayAdapter.createFromResource(
                this, R.array.branches, android.R.layout.simple_spinner_item);
        branchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBranch.setAdapter(branchAdapter);
        spinnerBranch.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedBranch = parent.getItemAtPosition(position).toString();
                    Log.d("SellerPage", "选择专业: " + selectedBranch);
                } else {
                    selectedBranch = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedBranch = "";
            }
        });

        ArrayAdapter<CharSequence> conditionAdapter = ArrayAdapter.createFromResource(
                this, R.array.conditions, android.R.layout.simple_spinner_item);
        conditionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCondition.setAdapter(conditionAdapter);
        spinnerCondition.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedCondition = parent.getItemAtPosition(position).toString();
                    Log.d("SellerPage", "选择新旧程度: " + selectedCondition);
                } else {
                    selectedCondition = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedCondition = "";
            }
        });
    }

    private void setupClickListeners() {
        btnSubmit.setOnClickListener(v -> publishBook());
        btnScanBook.setOnClickListener(v -> {
            Intent intent = new Intent(SellerPage.this, ScanBookActivity.class);
            startActivityForResult(intent, SCAN_REQUEST_CODE);
        });
    }

    private void publishBook() {
        String title = etBookTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String sellerName = etSellerName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String price = etPrice.getText().toString().trim();

        String currentUserId = authViewModel.currentUserEmail();
        String currentUserName = authViewModel.currentUserName();
        String currentUserEmail = authViewModel.currentUserEmail();

        if (title.isEmpty()) {
            Toast.makeText(this, "请输入书籍名称", Toast.LENGTH_SHORT).show();
            return;
        }

        if (author.isEmpty()) {
            Toast.makeText(this, "请输入作者或出版社", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedBookType.isEmpty()) {
            Toast.makeText(this, "请选择书籍类型", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedSemester.isEmpty()) {
            Toast.makeText(this, "请选择适用学期", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedBranch.isEmpty()) {
            Toast.makeText(this, "请选择适用专业", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedCondition.isEmpty()) {
            Toast.makeText(this, "请选择新旧程度", Toast.LENGTH_SHORT).show();
            return;
        }

        if (price.isEmpty()) {
            Toast.makeText(this, "请输入价格", Toast.LENGTH_SHORT).show();
            return;
        }

        String finalSellerName = !sellerName.isEmpty() ? sellerName : (currentUserName != null ? currentUserName : "");

        float priceFloat;
        try {
            priceFloat = Float.parseFloat(price);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "价格格式错误，请输入数字", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("SellerPage", "发布书籍信息:");
        Log.d("SellerPage", "标题: " + title);
        Log.d("SellerPage", "作者: " + author);
        Log.d("SellerPage", "类型: " + selectedBookType);
        Log.d("SellerPage", "学期: " + selectedSemester);
        Log.d("SellerPage", "专业: " + selectedBranch);
        Log.d("SellerPage", "新旧: " + selectedCondition);
        Log.d("SellerPage", "价格: " + price);
        Log.d("SellerPage", "卖家: " + finalSellerName);
        Log.d("SellerPage", "电话: " + phone);
        Log.d("SellerPage", "卖家ID: " + currentUserId);
        Log.d("SellerPage", "卖家邮箱: " + currentUserEmail);

        Intent intent = new Intent(SellerPage.this, UploadingPhoto.class);
        intent.putExtra("bookName", title);
        intent.putExtra("authorOrPublication", author);
        intent.putExtra("sellerName", finalSellerName);
        intent.putExtra("phoneNo", phone);
        intent.putExtra("price", priceFloat);
        intent.putExtra("branch", selectedBranch);
        intent.putExtra("semester", selectedSemester);
        intent.putExtra("bookType", selectedBookType);
        intent.putExtra("condition", selectedCondition);
        intent.putExtra("sellerId", currentUserId);
        intent.putExtra("sellerEmail", currentUserEmail);

        startActivity(intent);

        clearInputs();
    }

    private void clearInputs() {
        etBookTitle.setText("");
        etAuthor.setText("");
        etSellerName.setText("");
        etPhone.setText("");
        etPrice.setText("");

        spinnerBookType.setSelection(0);
        spinnerSemester.setSelection(0);
        spinnerBranch.setSelection(0);
        spinnerCondition.setSelection(0);

        selectedBookType = "";
        selectedSemester = "";
        selectedBranch = "";
        selectedCondition = "";
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentNavItem = 2; // 发布
        updateNavSelection(2);
        Log.d("SellerPage", "SellerPage恢复显示");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SCAN_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            String scannedCode = data.getStringExtra("scanned_code");
            if (scannedCode != null && !scannedCode.isEmpty()) {
                etBookTitle.setText(scannedCode);
                Toast.makeText(this, "已识别条码: " + scannedCode, Toast.LENGTH_SHORT).show();
            }
        }
    }
}
