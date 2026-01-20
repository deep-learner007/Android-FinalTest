package com.example.invictus_shubham;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ProductProfile extends AppCompatActivity {

    ImageView bookImage;
    TextView bookName, authorOrPublication, sellerName, sellerContact, price;
    Button contactButton;
    Button placeOrderButton;
    Button trackOrderButton;
    
    // 卖家邮箱信息
    private String sellerEmail;
    private String bookId;
    private String sellerId;
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private com.example.invictus_shubham.ui.viewmodel.OrderViewModel orderViewModel;

    // 默认数据
    String defaultBookName = "基础电工学";
    String defaultAuthor = "B. R. Patil";
    String defaultSeller = "张三";
    String defaultContact = "138****5678";
    String defaultPrice = "¥15";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_profile);

        // 初始化视图
        bookImage = findViewById(R.id.BookImage);
        bookName = findViewById(R.id.BookName);
        authorOrPublication = findViewById(R.id.AuthorOrPublication);
        sellerName = findViewById(R.id.SellerName);
        sellerContact = findViewById(R.id.SellerContact);
        price = findViewById(R.id.Price);
        contactButton = findViewById(R.id.contactButton);
        placeOrderButton = findViewById(R.id.placeOrderButton);
        trackOrderButton = findViewById(R.id.trackOrderButton);

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        orderViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.OrderViewModel.class);

        // 获取从MyPublishActivity传递过来的数据
        Intent intent = getIntent();
        if (intent != null) {
            // 书籍名称
            String bookTitle = intent.getStringExtra("book_title");
            if (bookTitle != null && !bookTitle.isEmpty()) {
                bookName.setText(bookTitle);
            } else {
                bookName.setText(defaultBookName);
            }

            // 作者/出版社
            String author = intent.getStringExtra("book_author");
            if (author != null && !author.isEmpty()) {
                authorOrPublication.setText(author);
            } else {
                authorOrPublication.setText(defaultAuthor);
            }

            // 卖家姓名
            String seller = intent.getStringExtra("book_seller");
            if (seller != null && !seller.isEmpty()) {
                sellerName.setText(seller);
            } else {
                sellerName.setText(defaultSeller);
            }

            // 联系方式
            String phone = intent.getStringExtra("book_phone");
            if (phone != null && !phone.isEmpty()) {
                // 脱敏处理显示
                if (phone.length() >= 11) {
                    String visible = phone.substring(0, 3) + "****" + phone.substring(7);
                    sellerContact.setText(visible);
                } else {
                    sellerContact.setText(phone);
                }
            } else {
                sellerContact.setText(defaultContact);
            }

            // 价格
            String priceValue = intent.getStringExtra("book_price");
            if (priceValue != null && !priceValue.isEmpty()) {
                price.setText("¥" + priceValue);
            } else {
                price.setText(defaultPrice);
            }

            bookId = intent.getStringExtra("book_id");
            sellerId = intent.getStringExtra("book_seller_id");

            // 书籍图片
            String imagePath = intent.getStringExtra("book_image_path");
            if (imagePath != null && !imagePath.isEmpty()) {
                Glide.with(this).load(imagePath).centerCrop().into(bookImage);
            }

            // 卖家邮箱
            sellerEmail = intent.getStringExtra("book_seller_email");
        } else {
            // 如果没有传递数据，使用默认值
            bookName.setText(defaultBookName);
            authorOrPublication.setText(defaultAuthor);
            sellerName.setText(defaultSeller);
            sellerContact.setText(defaultContact);
            price.setText(defaultPrice);
        }

        // 联系卖家按钮点击事件
        contactButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sellerNameText = sellerName.getText().toString();
                
                // 添加日志输出，调试跳转问题
                Log.d("ProductProfile", "联系卖家按钮被点击");
                Log.d("ProductProfile", "卖家名称: " + sellerNameText);
                Log.d("ProductProfile", "卖家邮箱: " + sellerEmail);
                
                // 检查用户是否已登录
                Log.d("ProductProfile", "用户是否已登录: " + authViewModel.isLoggedIn());

                if (authViewModel.isLoggedIn()) {
                    // 用户已登录，直接跳转到ChatActivity
                    Intent chatIntent = new Intent(ProductProfile.this, ChatActivity.class);
                    
                    // 传递卖家的用户信息（使用卖家邮箱作为用户ID）
                    String userId = sellerEmail;
                    if (userId == null || userId.isEmpty()) {
                        // 如果没有邮箱信息，使用卖家名称作为fallback
                        userId = sellerNameText;
                    }
                    chatIntent.putExtra("otherUserId", userId);
                    chatIntent.putExtra("otherUserName", sellerNameText);
                    
                    Log.d("ProductProfile", "准备跳转到ChatActivity，传递的参数: otherUserId=" + userId + ", otherUserName=" + sellerNameText);
                    
                    // 启动聊天活动
                    startActivity(chatIntent);
                } else {
                    // 用户未登录，跳转到登录界面，并传递目标活动信息
                    Intent loginIntent = new Intent(ProductProfile.this, Login.class);
                    loginIntent.putExtra("target_activity", "ChatActivity");
                    loginIntent.putExtra("otherUserId", sellerEmail != null ? sellerEmail : sellerNameText);
                    loginIntent.putExtra("otherUserName", sellerNameText);
                    
                    Log.d("ProductProfile", "准备跳转到LoginActivity，传递的参数: target_activity=ChatActivity, otherUserId=" + (sellerEmail != null ? sellerEmail : sellerNameText) + ", otherUserName=" + sellerNameText);
                    
                    startActivity(loginIntent);
                }
            }
        });

        placeOrderButton.setOnClickListener(v -> {
            String buyerId = authViewModel.currentUserEmail();
            if (buyerId == null || buyerId.isEmpty()) {
                Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(ProductProfile.this, Login.class));
                return;
            }
            String targetBookId = bookId != null ? bookId : bookName.getText().toString();
            String targetSellerId = sellerId != null ? sellerId : sellerEmail;
            if (targetSellerId == null || targetSellerId.isEmpty()) {
                Toast.makeText(this, "无法获取卖家信息", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent orderIntent = new Intent(ProductProfile.this, OrderCreateActivity.class);
            orderIntent.putExtra("book_id", targetBookId);
            orderIntent.putExtra("seller_id", targetSellerId);
            startActivity(orderIntent);
        });

        trackOrderButton.setOnClickListener(v -> {
            Intent orderIntent = new Intent(ProductProfile.this, OrderTrackingActivity.class);
            startActivity(orderIntent);
        });

        // 返回按钮
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

}
