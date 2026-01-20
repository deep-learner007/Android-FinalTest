package com.example.invictus_shubham;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import androidx.lifecycle.ViewModelProvider;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SearchResultActivity extends BaseActivity {

    private EditText searchEditText;
    private ImageButton searchButton;
    private RecyclerView rvSearchResults;
    private TextView tvEmpty;
    private MyPublishAdapter adapter;
    private List<com.example.invictus_shubham.domain.model.Book> searchResults;
    private String currentKeyword;
    private com.example.invictus_shubham.ui.viewmodel.BookViewModel bookViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_result);

        currentNavItem = 0;

        bookViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.BookViewModel.class);

        initViews();
        setupSearchFunction();
        loadSearchData();
    }

    private void initViews() {
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        rvSearchResults = findViewById(R.id.rvSearchResults);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyPublishAdapter(this, new ArrayList<com.example.invictus_shubham.domain.model.Book>());
        adapter.setShowEditDeleteButtons(false); // 搜索结果页面不显示编辑删除按钮
        rvSearchResults.setAdapter(adapter);

        adapter.setOnItemClickListener(new MyPublishAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                showBookDetails(position);
            }

            @Override
            public void onEditClick(int position) {
                // 搜索结果页面不支持编辑
            }

            @Override
            public void onDeleteClick(int position) {
                // 搜索结果页面不支持删除
            }
        });

        // 返回按钮
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupSearchFunction() {
        // 搜索按钮点击事件
        searchButton.setOnClickListener(v -> performSearch());

        // 搜索框回车事件
        searchEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                    performSearch();
                    return true;
                }
                return false;
            }
        });
    }

    private void performSearch() {
        String keyword = searchEditText.getText().toString().trim();
        if (!keyword.isEmpty()) {
            currentKeyword = keyword;
            searchBooks(keyword);
        } else {
            Toast.makeText(this, "请输入搜索关键词", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadSearchData() {
        // 从Intent获取搜索关键词
        Intent intent = getIntent();
        if (intent != null) {
            String keyword = intent.getStringExtra("search_keyword");
            if (keyword != null && !keyword.isEmpty()) {
                currentKeyword = keyword;
                searchEditText.setText(keyword);
                searchBooks(keyword);
            }
        }
    }

    private void searchBooks(String keyword) {
        Log.d("SearchResult", "搜索关键词: " + keyword);
        
        bookViewModel.searchBooks(keyword).observe(this, results -> {
            searchResults = results;
            Log.d("SearchResult", "搜索结果数量: " + (searchResults != null ? searchResults.size() : 0));

            if (searchResults != null && !searchResults.isEmpty()) {
                tvEmpty.setVisibility(View.GONE);
                rvSearchResults.setVisibility(View.VISIBLE);
                adapter.updateData(searchResults);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
                rvSearchResults.setVisibility(View.GONE);
                tvEmpty.setText("没有找到匹配的书籍");
            }
        });
    }

    private void showBookDetails(int position) {
        if (position < 0 || position >= searchResults.size()) {
            return;
        }

        com.example.invictus_shubham.domain.model.Book book = searchResults.get(position);
        Intent intent = new Intent(this, ProductProfile.class);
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

    @Override
    protected void onResume() {
        super.onResume();
        currentNavItem = 0;
        // 不调用updateNavSelection，因为当前Activity没有底部导航栏
    }
}
