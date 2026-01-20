package com.example.invictus_shubham;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class EditBookActivity extends AppCompatActivity {

    private EditText etBookTitle, etAuthor, etPrice, etPhone, etDescription;
    private Spinner spinnerBranch, spinnerSemester, spinnerBookType, spinnerCondition, spinnerSoldStatus;
    private Button btnSave, btnCancel, btnDeleteBook;

    private String bookId;
    private com.example.invictus_shubham.domain.model.Book currentBook;
    private com.example.invictus_shubham.ui.viewmodel.BookViewModel bookViewModel;

    // 选择的选项
    private String selectedBranch = "";
    private String selectedSemester = "";
    private String selectedBookType = "";
    private String selectedCondition = "";
    private boolean selectedSoldStatus = false; // false表示待出售，true表示已出售

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_book);

        // 获取传递的书籍ID
        Intent intent = getIntent();
        if (intent == null || !intent.hasExtra("book_id")) {
            Toast.makeText(this, "书籍信息错误", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bookId = intent.getStringExtra("book_id");

        // 初始化视图
        initViews();

        // 设置Spinner
        setupSpinners();

        bookViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.BookViewModel.class);
        bookViewModel.getBookById(bookId).observe(this, book -> {
            if (book == null) {
                Toast.makeText(this, "书籍不存在", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            currentBook = book;
            populateBookData();
        });

        // 设置按钮点击事件
        setupButtonListeners();

        // 返回按钮
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> onBackPressed());
    }

    private void initViews() {
        etBookTitle = findViewById(R.id.etBookTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etPrice = findViewById(R.id.etPrice);
        etPhone = findViewById(R.id.etPhone);
        etDescription = findViewById(R.id.etDescription);

        spinnerBranch = findViewById(R.id.spinnerBranch);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        spinnerBookType = findViewById(R.id.spinnerBookType);
        spinnerCondition = findViewById(R.id.spinnerCondition);
        spinnerSoldStatus = findViewById(R.id.spinnerSoldStatus);

        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnDeleteBook = findViewById(R.id.btnDeleteBook);
    }

    private void setupSpinners() {
        // 专业Spinner
        ArrayAdapter<CharSequence> branchAdapter = ArrayAdapter.createFromResource(
                this, R.array.branches, android.R.layout.simple_spinner_item);
        branchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBranch.setAdapter(branchAdapter);
        spinnerBranch.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // branches数组没有占位符，所有选项都有效
                selectedBranch = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedBranch = "";
            }
        });

        // 学期Spinner
        ArrayAdapter<CharSequence> semesterAdapter = ArrayAdapter.createFromResource(
                this, R.array.semesters, android.R.layout.simple_spinner_item);
        semesterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSemester.setAdapter(semesterAdapter);
        spinnerSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedSemester = parent.getItemAtPosition(position).toString();
                } else {
                    selectedSemester = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedSemester = "";
            }
        });

        // 书籍类型Spinner
        ArrayAdapter<CharSequence> bookTypeAdapter = ArrayAdapter.createFromResource(
                this, R.array.book_types, android.R.layout.simple_spinner_item);
        bookTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBookType.setAdapter(bookTypeAdapter);
        spinnerBookType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedBookType = parent.getItemAtPosition(position).toString();
                } else {
                    selectedBookType = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedBookType = "";
            }
        });

        // 新旧程度Spinner
        ArrayAdapter<CharSequence> conditionAdapter = ArrayAdapter.createFromResource(
                this, R.array.conditions, android.R.layout.simple_spinner_item);
        conditionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCondition.setAdapter(conditionAdapter);
        spinnerCondition.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedCondition = parent.getItemAtPosition(position).toString();
                } else {
                    selectedCondition = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedCondition = "";
            }
        });
        
        // 出售状态Spinner
        ArrayAdapter<CharSequence> soldStatusAdapter = ArrayAdapter.createFromResource(
                this, R.array.sold_status, android.R.layout.simple_spinner_item);
        soldStatusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSoldStatus.setAdapter(soldStatusAdapter);
        spinnerSoldStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // 第一个选项是"待出售"，对应false；第二个选项是"已出售"，对应true
                selectedSoldStatus = (position == 1);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedSoldStatus = false;
            }
        });
    }

    private void populateBookData() {
        // 填充文本框
        etBookTitle.setText(currentBook.getTitle());
        etAuthor.setText(currentBook.getAuthor());
        etPrice.setText(currentBook.getPrice());
        etPhone.setText(currentBook.getPhone());
        etDescription.setText(currentBook.getDescription());

        // 设置Spinner选中项
        setSpinnerSelection(spinnerBranch, currentBook.getBranch());
        setSpinnerSelection(spinnerSemester, currentBook.getSemester());
        setSpinnerSelection(spinnerBookType, currentBook.getBookType());
        setSpinnerSelection(spinnerCondition, currentBook.getCondition());
        
        // 设置出售状态Spinner选中项
        spinnerSoldStatus.setSelection(currentBook.isSold() ? 1 : 0);
        
        // 更新选择的变量
        selectedBranch = currentBook.getBranch() != null ? currentBook.getBranch() : "";
        selectedSemester = currentBook.getSemester() != null ? currentBook.getSemester() : "";
        selectedBookType = currentBook.getBookType() != null ? currentBook.getBookType() : "";
        selectedCondition = currentBook.getCondition() != null ? currentBook.getCondition() : "";
        selectedSoldStatus = currentBook.isSold();
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        if (value != null && !value.isEmpty()) {
            for (int i = 0; i < spinner.getCount(); i++) {
                if (spinner.getItemAtPosition(i).toString().equals(value)) {
                    spinner.setSelection(i);
                    // 手动触发onItemSelected事件，确保selected变量被正确设置
                    if (spinner == spinnerBranch) {
                        selectedBranch = value;
                    } else if (spinner == spinnerSemester) {
                        selectedSemester = value;
                    } else if (spinner == spinnerBookType) {
                        selectedBookType = value;
                    } else if (spinner == spinnerCondition) {
                        selectedCondition = value;
                    }
                    break;
                }
            }
        }
    }

    private void setupButtonListeners() {
        // 保存按钮
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBookChanges();
            }
        });

        // 取消按钮
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 下架按钮
        btnDeleteBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmRemoveBook();
            }
        });
    }

    private void saveBookChanges() {
        // 获取用户输入
        String title = etBookTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // 验证必填字段
        if (title.isEmpty()) {
            Toast.makeText(this, "请输入书籍名称", Toast.LENGTH_SHORT).show();
            return;
        }

        if (author.isEmpty()) {
            Toast.makeText(this, "请输入作者/出版社", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedBranch.isEmpty()) {
            Toast.makeText(this, "请选择专业", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedSemester.isEmpty()) {
            Toast.makeText(this, "请选择学期", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedBookType.isEmpty()) {
            Toast.makeText(this, "请选择书籍类型", Toast.LENGTH_SHORT).show();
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

        // 验证价格格式
        try {
            float priceValue = Float.parseFloat(price);
            if (priceValue <= 0) {
                Toast.makeText(this, "价格必须大于0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "价格格式错误，请输入数字", Toast.LENGTH_SHORT).show();
            return;
        }

        // 更新书籍信息
        com.example.invictus_shubham.domain.model.Book updatedBook = new com.example.invictus_shubham.domain.model.Book(
                currentBook.getId(),
                title,
                author,
                selectedBookType,
                selectedBranch,
                selectedSemester,
                currentBook.getCourse(),
                selectedCondition,
                price,
                currentBook.getSellerId(),
                currentBook.getSellerName(),
                currentBook.getSeller(),
                phone,
                currentBook.getImageUrl(),
                currentBook.getUserEmail(),
                currentBook.getPublishDate(),
                description,
                selectedSoldStatus
        );

        bookViewModel.updateBook(updatedBook);
        Toast.makeText(this, "修改保存成功", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }

    private void confirmRemoveBook() {
        new AlertDialog.Builder(this)
                .setTitle("确认下架")
                .setMessage("确定要下架《" + currentBook.getTitle() + "》吗？此操作不可撤销。")
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        removeBook();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void removeBook() {
        bookViewModel.deleteBook(bookId);
        Toast.makeText(this, "书籍下架成功", Toast.LENGTH_SHORT).show();
        Intent resultIntent = new Intent();
        resultIntent.putExtra("book_deleted", true);
        resultIntent.putExtra("book_id", bookId);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    // 添加返回按钮处理
    @Override
    public void onBackPressed() {
        // 检查是否有未保存的更改
        if (hasUnsavedChanges()) {
            new AlertDialog.Builder(this)
                    .setTitle("确认离开")
                    .setMessage("您有未保存的更改，确定要离开吗？")
                    .setPositiveButton("离开", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            finish();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }

    private boolean hasUnsavedChanges() {
        // 检查是否有字段被修改
        return !etBookTitle.getText().toString().equals(currentBook.getTitle()) ||
                !etAuthor.getText().toString().equals(currentBook.getAuthor()) ||
                !etPrice.getText().toString().equals(currentBook.getPrice()) ||
                !etPhone.getText().toString().equals(currentBook.getPhone()) ||
                !etDescription.getText().toString().equals(currentBook.getDescription()) ||
                !selectedBranch.equals(currentBook.getBranch()) ||
                !selectedSemester.equals(currentBook.getSemester()) ||
                !selectedBookType.equals(currentBook.getBookType()) ||
                !selectedCondition.equals(currentBook.getCondition());
    }
}
