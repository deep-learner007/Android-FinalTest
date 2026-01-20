package com.example.invictus_shubham;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class Dashboard extends BaseActivity {

    private TextView welcomeText;
    private Button browseButton;
    private LinearLayout book1, book2, book3, book4;
    private ImageView book1Image, book2Image, book3Image, book4Image;
    private TextView book1Title, book1Author, book1Price;
    private TextView book2Title, book2Author, book2Price;
    private TextView book3Title, book3Author, book3Price;
    private TextView book4Title, book4Author, book4Price;
    private List<com.example.invictus_shubham.domain.model.Book> recommendedBooks;
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private com.example.invictus_shubham.ui.viewmodel.BookViewModel bookViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        currentNavItem = 0; // NAV_HOME

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        bookViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.BookViewModel.class);

        if (!authViewModel.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        welcomeText = findViewById(R.id.textView);
        browseButton = findViewById(R.id.browseButton);
        book1 = findViewById(R.id.book1);
        book2 = findViewById(R.id.book2);
        book3 = findViewById(R.id.book3);
        book4 = findViewById(R.id.book4);
        book1Image = findViewById(R.id.book1Image);
        book2Image = findViewById(R.id.book2Image);
        book3Image = findViewById(R.id.book3Image);
        book4Image = findViewById(R.id.book4Image);
        book1Title = findViewById(R.id.book1Title);
        book1Author = findViewById(R.id.book1Author);
        book1Price = findViewById(R.id.book1Price);
        book2Title = findViewById(R.id.book2Title);
        book2Author = findViewById(R.id.book2Author);
        book2Price = findViewById(R.id.book2Price);
        book3Title = findViewById(R.id.book3Title);
        book3Author = findViewById(R.id.book3Author);
        book3Price = findViewById(R.id.book3Price);
        book4Title = findViewById(R.id.book4Title);
        book4Author = findViewById(R.id.book4Author);
        book4Price = findViewById(R.id.book4Price);
        setWelcomeMessage();
        setupBrowseButton();
        setupBookClickListeners();
        loadRecommendedBooks();
    }

    private void setupBrowseButton() {
        browseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Dashboard.this, FilterBranch.class));
            }
        });
    }

    private void setupBookClickListeners() {
        // 为书籍1添加点击事件
        book1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (recommendedBooks != null && recommendedBooks.size() > 0) {
                    com.example.invictus_shubham.domain.model.Book book = recommendedBooks.get(0);
                    navigateToBookDetail(book);
                }
            }
        });
        
        // 为书籍2添加点击事件
        book2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (recommendedBooks != null && recommendedBooks.size() > 1) {
                    com.example.invictus_shubham.domain.model.Book book = recommendedBooks.get(1);
                    navigateToBookDetail(book);
                }
            }
        });
        
        // 为书籍3添加点击事件
        book3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (recommendedBooks != null && recommendedBooks.size() > 2) {
                    com.example.invictus_shubham.domain.model.Book book = recommendedBooks.get(2);
                    navigateToBookDetail(book);
                }
            }
        });
        
        // 为书籍4添加点击事件
        book4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (recommendedBooks != null && recommendedBooks.size() > 3) {
                    com.example.invictus_shubham.domain.model.Book book = recommendedBooks.get(3);
                    navigateToBookDetail(book);
                }
            }
        });
    }
    
    private void navigateToBookDetail(com.example.invictus_shubham.domain.model.Book book) {
        // 跳转到商品详情界面
        Intent intent = new Intent(Dashboard.this, ProductProfile.class);
        intent.putExtra("book_title", book.getTitle());
        intent.putExtra("book_author", book.getAuthor());
        intent.putExtra("book_price", book.getPrice());
        intent.putExtra("book_seller", book.getSellerName());
        intent.putExtra("book_phone", book.getPhone());
        intent.putExtra("book_image_path", book.getImageUrl());
        intent.putExtra("book_seller_email", book.getUserEmail());
        intent.putExtra("book_id", book.getId());
        intent.putExtra("book_seller_id", book.getSellerId());
        startActivity(intent);
    }

    private void loadRecommendedBooks() {
        bookViewModel.recommend(null, null, 4).observe(this, books -> {
            if (books == null || books.isEmpty()) {
                recommendedBooks = new ArrayList<>();
                return;
            }
            recommendedBooks = new ArrayList<>(books);
            bindBookCard(0, books.get(0));
            if (books.size() > 1) bindBookCard(1, books.get(1));
            if (books.size() > 2) bindBookCard(2, books.get(2));
            if (books.size() > 3) bindBookCard(3, books.get(3));
        });
    }

    private void bindBookCard(int index, com.example.invictus_shubham.domain.model.Book book) {
        ImageView imageView;
        TextView title;
        TextView author;
        TextView price;
        if (index == 0) {
            imageView = book1Image;
            title = book1Title;
            author = book1Author;
            price = book1Price;
        } else if (index == 1) {
            imageView = book2Image;
            title = book2Title;
            author = book2Author;
            price = book2Price;
        } else if (index == 2) {
            imageView = book3Image;
            title = book3Title;
            author = book3Author;
            price = book3Price;
        } else {
            imageView = book4Image;
            title = book4Title;
            author = book4Author;
            price = book4Price;
        }
        Glide.with(this)
                .load(book.getImageUrl())
                .centerCrop()
                .into(imageView);
        title.setText(book.getTitle());
        author.setText(book.getAuthor());
        price.setText("¥" + book.getPrice());
    }

    private void setWelcomeMessage() {
        String userName = authViewModel.currentUserName();
        String userEmail = authViewModel.currentUserEmail();

        if (userName != null && !userName.isEmpty() && !userName.equals("用户")) {
            welcomeText.setText("欢迎回来，" + userName + "！");
        } else if (userEmail != null && !userEmail.isEmpty()) {
            String emailPrefix = userEmail.split("@")[0];
            welcomeText.setText("欢迎，" + emailPrefix + "！");
        } else {
            welcomeText.setText("校园二手书交易平台");
        }

        Log.d("Dashboard", "设置欢迎信息 - 用户名: " + userName + ", 邮箱: " + userEmail);
    }

    @Override
    protected void onResume() {
        currentNavItem = 0; // NAV_HOME
        super.onResume();
        Log.d("Dashboard", "Dashboard恢复显示");
        Log.d("Dashboard", "登录状态: " + authViewModel.isLoggedIn());
        Log.d("Dashboard", "用户邮箱: " + authViewModel.currentUserEmail());
        Log.d("Dashboard", "用户名: " + authViewModel.currentUserName());
        setWelcomeMessage();
    }
}
