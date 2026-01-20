package com.example.invictus_shubham;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class UploadingPhoto extends AppCompatActivity {

    ImageView imageView;
    Button SelectBtn, ProfilePageBtn;

    private static final int IMAGE_PICK_CODE = 1000;
    private static final int PERMISSION_CODE = 1001;

    // 新增变量
    private Uri imageUri;
    private Bitmap selectedBitmap;

    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private com.example.invictus_shubham.ui.viewmodel.BookViewModel bookViewModel;

    // 从SellerPage传递过来的数据
    private String bookName, authorOrPublication, sellerName, phoneNo;
    private float price;
    private String branch, semester, course, bookType, condition, sellerId, sellerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uploading_photo);

        Log.d("UploadingPhoto", "=== 上传图片界面启动 ===");

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        bookViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.BookViewModel.class);

        // 检查登录状态
        if (!authViewModel.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        // VIEWS
        imageView = findViewById(R.id.UploadedImage);
        SelectBtn = findViewById(R.id.SelectImageButton);
        ProfilePageBtn = findViewById(R.id.btnMoveToProfile);

        // 返回按钮
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // 获取从SellerPage传递过来的数据
        Intent intent = getIntent();
        if (intent != null) {
            bookName = intent.getStringExtra("bookName");
            authorOrPublication = intent.getStringExtra("authorOrPublication");
            sellerName = intent.getStringExtra("sellerName");
            phoneNo = intent.getStringExtra("phoneNo");
            price = intent.getFloatExtra("price", 0.0f);
            branch = intent.getStringExtra("branch");
            semester = intent.getStringExtra("semester");
            course = intent.getStringExtra("course");
            bookType = intent.getStringExtra("bookType");
            condition = intent.getStringExtra("condition");
            sellerId = intent.getStringExtra("sellerId");
            sellerEmail = intent.getStringExtra("sellerEmail");

            // 调试信息
            Log.d("UploadingPhoto", "接收到书籍信息:");
            Log.d("UploadingPhoto", "书名: " + bookName);
            Log.d("UploadingPhoto", "作者: " + authorOrPublication);
            Log.d("UploadingPhoto", "卖家: " + sellerName);
            Log.d("UploadingPhoto", "卖家邮箱: " + sellerEmail);
            Log.d("UploadingPhoto", "价格: " + price);
            Log.d("UploadingPhoto", "专业: " + branch);
            Log.d("UploadingPhoto", "学期: " + semester);
            Log.d("UploadingPhoto", "课程: " + course);
            Log.d("UploadingPhoto", "类型: " + bookType);
            Log.d("UploadingPhoto", "新旧: " + condition);
        }

        SelectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    showImagePickerDialog();
                } else {
                    if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                        showImagePickerDialog();
                    } else {
                        requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_CODE);
                    }
                }
            }
        });

        ProfilePageBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // 检查是否已登录
                if (!authViewModel.isLoggedIn()) {
                    Toast.makeText(UploadingPhoto.this, "请先登录", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(UploadingPhoto.this, Login.class));
                    finish();
                    return;
                }

                // 检查是否已选择图片
                if (selectedBitmap == null && imageUri == null) {
                    Toast.makeText(UploadingPhoto.this, "请先选择图片", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 检查是否有书籍信息
                if (bookName == null || bookName.isEmpty()) {
                    Toast.makeText(UploadingPhoto.this, "书籍信息不完整", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 执行上传操作
                uploadBookInfo();
            }
        });
    }

    // 显示图片选择对话框
    private void showImagePickerDialog() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        Intent chooserIntent = Intent.createChooser(galleryIntent, "选择图片");
        chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{cameraIntent});

        startActivityForResult(chooserIntent, IMAGE_PICK_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showImagePickerDialog();
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Toast.makeText(this, "请在设置中授予存储权限，或使用内置图片", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "权限被拒绝，无法选择图片", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == IMAGE_PICK_CODE) {
                if (data != null && data.getData() != null) {
                    // 从相册选择图片
                    imageUri = data.getData();
                    try {
                        selectedBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                        imageView.setImageBitmap(selectedBitmap);
                        Toast.makeText(this, "图片已选择", Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "加载图片失败", Toast.LENGTH_SHORT).show();
                    }
                } else if (data != null && data.getExtras() != null) {
                    // 从相机拍摄图片
                    selectedBitmap = (Bitmap) data.getExtras().get("data");
                    imageView.setImageBitmap(selectedBitmap);
                    Toast.makeText(this, "图片已拍摄", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    // 上传书籍信息
    private void uploadBookInfo() {
        // 显示上传中提示
        Toast.makeText(this, "正在保存书籍信息...", Toast.LENGTH_SHORT).show();

        // 检查必要的书籍信息
        if (bookName == null || bookName.isEmpty()) {
            Toast.makeText(this, "书籍信息不完整", Toast.LENGTH_SHORT).show();
            return;
        }

        // 获取当前用户信息
        String currentUserId = authViewModel.currentUserEmail();
        String currentUserName = authViewModel.currentUserName();
        String currentUserEmail = authViewModel.currentUserEmail();

        // 如果没有从Intent获取到卖家信息，使用当前登录用户信息
        if (sellerId == null || sellerId.isEmpty()) {
            sellerId = currentUserId;
        }
        if (sellerName == null || sellerName.isEmpty()) {
            sellerName = currentUserName;
        }
        if (sellerEmail == null || sellerEmail.isEmpty()) {
            sellerEmail = currentUserEmail;
        }

        // 保存图片到本地存储
        String imagePath = null;
        if (selectedBitmap != null) {
            String tempBookId = "book_" + System.currentTimeMillis();
            imagePath = saveImageToStorage(selectedBitmap, tempBookId);
        }

        // 创建 BookInfo 对象
        com.example.invictus_shubham.domain.model.Book book = new com.example.invictus_shubham.domain.model.Book(
                "",
                bookName,
                authorOrPublication != null ? authorOrPublication : "",
                bookType != null ? bookType : "未知",
                branch != null ? branch : "未知",
                semester != null ? semester : "未知",
                course != null ? course : "",
                condition != null ? condition : "未知",
                String.valueOf(price),
                sellerId,
                sellerName,
                sellerName,
                phoneNo != null ? phoneNo : "",
                imagePath != null ? imagePath : "",
                sellerEmail != null ? sellerEmail : currentUserEmail,
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()),
                "",
                false
        );

        // 打印调试信息
        Log.d("UploadingPhoto", "保存书籍信息:");
        Log.d("UploadingPhoto", "标题: " + book.getTitle());
        Log.d("UploadingPhoto", "作者: " + book.getAuthor());
        Log.d("UploadingPhoto", "价格: " + book.getPrice());
        Log.d("UploadingPhoto", "卖家: " + book.getSeller());
        Log.d("UploadingPhoto", "卖家ID: " + book.getSellerId());
        Log.d("UploadingPhoto", "卖家邮箱: " + book.getUserEmail());
        Log.d("UploadingPhoto", "类型: " + book.getBookType());
        Log.d("UploadingPhoto", "新旧: " + book.getCondition());
        Log.d("UploadingPhoto", "学期: " + book.getSemester());
        Log.d("UploadingPhoto", "专业: " + book.getBranch());
        Log.d("UploadingPhoto", "电话: " + book.getPhone());
        Log.d("UploadingPhoto", "图片路径: " + book.getImageUrl());
        Log.d("UploadingPhoto", "发布时间: " + book.getPublishDate());

        bookViewModel.addBook(book);
        Toast.makeText(UploadingPhoto.this, "书籍发布成功！", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(UploadingPhoto.this, MyPublishActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    // 保存图片到本地存储
    private String saveImageToStorage(Bitmap bitmap, String bookId) {
        if (bitmap == null) {
            return "";
        }

        try {
            File storageDir = getFilesDir();

            File booksImageDir = new File(storageDir, "books_images");
            if (!booksImageDir.exists()) {
                booksImageDir.mkdirs();
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = "book_" + timeStamp + "_" + bookId + ".jpg";
            File imageFile = new File(booksImageDir, imageFileName);

            FileOutputStream fos = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.flush();
            fos.close();

            Log.d("UploadingPhoto", "图片保存成功: " + imageFile.getAbsolutePath());
            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("UploadingPhoto", "保存图片失败: " + e.getMessage());
            return "";
        }
    }
}
