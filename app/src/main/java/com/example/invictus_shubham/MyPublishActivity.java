package com.example.invictus_shubham;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import androidx.lifecycle.ViewModelProvider;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MyPublishActivity extends BaseActivity {

    private RecyclerView rvMyPublish;
    private TextView tvEmpty;
    private MyPublishAdapter adapter;
    private List<com.example.invictus_shubham.domain.model.Book> myBooks;
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private com.example.invictus_shubham.ui.viewmodel.BookViewModel bookViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_publish);

        currentNavItem = 1;

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        bookViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.BookViewModel.class);

        String currentUserEmail = authViewModel.currentUserEmail();
        String currentUserName = authViewModel.currentUserName();

        Log.d("MyPublish", "=== 我的发布页面启动 ===");
        Log.d("MyPublish", "当前用户邮箱: " + currentUserEmail);
        Log.d("MyPublish", "当前用户名: " + currentUserName);

        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_LONG).show();
            Log.e("MyPublish", "用户邮箱为空！无法显示我的发布");
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        initViews();
        loadMyPublishData();
    }

    private void initViews() {
        rvMyPublish = findViewById(R.id.rvMyPublish);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvMyPublish.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyPublishAdapter(this, new ArrayList<com.example.invictus_shubham.domain.model.Book>());
        adapter.setShowEditDeleteButtons(false); // 隐藏编辑和删除按钮
        rvMyPublish.setAdapter(adapter);

        adapter.setOnItemClickListener(new MyPublishAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                showBookDetails(position);
            }

            @Override
            public void onEditClick(int position) {
                editBook(myBooks.get(position), position);
            }

            @Override
            public void onDeleteClick(int position) {
                confirmDeleteBook(position);
            }
        });
    }

    private void loadMyPublishData() {
        String currentUserEmail = authViewModel.currentUserEmail();
        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            tvEmpty.setText("请先登录");
            findViewById(R.id.emptyContainer).setVisibility(View.VISIBLE);
            rvMyPublish.setVisibility(View.GONE);
            return;
        }

        bookViewModel.getBooksByUser(currentUserEmail).observe(this, books -> {
            myBooks = books;
            if (books == null || books.isEmpty()) {
                tvEmpty.setText("暂无发布记录");
                findViewById(R.id.emptyContainer).setVisibility(View.VISIBLE);
                rvMyPublish.setVisibility(View.GONE);
            } else {
                findViewById(R.id.emptyContainer).setVisibility(View.GONE);
                rvMyPublish.setVisibility(View.VISIBLE);
                adapter.updateData(books);
            }
        });
    }

    private void showBookDetails(int position) {
        if (position < 0 || position >= myBooks.size()) {
            return;
        }

        com.example.invictus_shubham.domain.model.Book book = myBooks.get(position);

        // 跳转到编辑商品界面
        Intent intent = new Intent(this, EditBookActivity.class);
        intent.putExtra("book_id", book.getId());
        startActivityForResult(intent, 1);
    }

    private void editBook(com.example.invictus_shubham.domain.model.Book book, int position) {
        Toast.makeText(this, "编辑功能开发中", Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteBook(int position) {
        if (position < 0 || position >= myBooks.size()) {
            return;
        }

        com.example.invictus_shubham.domain.model.Book book = myBooks.get(position);

        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除《" + book.getTitle() + "》吗？\n此操作不可撤销。")
                .setPositiveButton("确定", (dialog, which) -> deleteBook(position))
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteBook(int position) {
        if (position < myBooks.size()) {
            com.example.invictus_shubham.domain.model.Book book = myBooks.get(position);
            bookViewModel.deleteBook(book.getId());
            myBooks.remove(position);
            adapter.updateData(myBooks);
            Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();

            if (myBooks.isEmpty()) {
                tvEmpty.setText("暂无发布记录");
                findViewById(R.id.emptyContainer).setVisibility(View.VISIBLE);
                rvMyPublish.setVisibility(View.GONE);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentNavItem = 1; // 我的发布
        updateNavSelection(1);
        loadMyPublishData();
    }
}
