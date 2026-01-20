package com.example.invictus_shubham;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.annotation.NonNull;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import androidx.lifecycle.ViewModelProvider;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ListingActivity extends BaseActivity {

    private List<com.example.invictus_shubham.domain.model.Book> bookList = new ArrayList<>();
    private RecyclerView recyclerView;
    private MyPublishAdapter adapter;
    private com.example.invictus_shubham.ui.viewmodel.BookViewModel bookViewModel;
    private List<com.example.invictus_shubham.domain.model.Book> filteredBooks = new ArrayList<>();
    private int currentPage = 0;
    private boolean isLoading = false;
    private static final int PAGE_SIZE = 20;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listing);

        currentNavItem = 0;

        bookViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.BookViewModel.class);

        Intent intent = getIntent();
        String selectedBranch = "";
        String selectedSemester = "";

        if (intent != null) {
            selectedBranch = intent.getStringExtra(BaseSemesterActivity.EXTRA_SELECTED_BRANCH);
            selectedSemester = intent.getStringExtra(BaseSemesterActivity.EXTRA_SELECTED_SEMESTER);
        }

        // 显示选择信息
        String selectionInfo = "";
        if (selectedBranch != null && !selectedBranch.isEmpty()) {
            selectionInfo += selectedBranch;
        }
        if (selectedSemester != null && !selectedSemester.isEmpty()) {
            if (!selectionInfo.isEmpty()) {
                selectionInfo += " | ";
            }
            selectionInfo += selectedSemester;
        }
        if (!selectionInfo.isEmpty()) {
            Toast.makeText(this, "当前选择: " + selectionInfo, Toast.LENGTH_SHORT).show();
            Log.d("ListingActivity", "接收到选择: " + selectionInfo);
        }

        initViews();
        loadBooks(selectedBranch, selectedSemester);
        setupBookAdapter();

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void loadBooks(String selectedBranch, String selectedSemester) {
        bookViewModel.getAllBooks().observe(this, allBooks -> {
            filteredBooks = new ArrayList<>();
            if (allBooks != null) {
                for (com.example.invictus_shubham.domain.model.Book book : allBooks) {
                    boolean matchesBranch = true;
                    boolean matchesSemester = true;

                    if (selectedBranch != null && !selectedBranch.isEmpty() && book.getBranch() != null) {
                        matchesBranch = book.getBranch().equals(selectedBranch);
                    }

                    if (selectedSemester != null && !selectedSemester.isEmpty() && book.getSemester() != null) {
                        matchesSemester = book.getSemester().equals(selectedSemester);
                    }

                    if (matchesBranch && matchesSemester) {
                        filteredBooks.add(book);
                    }
                }
            }
            resetPagination();
        });
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyPublishAdapter(this, new ArrayList<com.example.invictus_shubham.domain.model.Book>());
        recyclerView.setAdapter(adapter);
        
        // 在搜索结果界面隐藏编辑和删除按钮
        adapter.setShowEditDeleteButtons(false);

        adapter.setOnItemClickListener(new MyPublishAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                showBookDetails(position);
            }

            @Override
            public void onEditClick(int position) {
                // 搜索结果界面不需要编辑功能
                Toast.makeText(ListingActivity.this, "此功能仅在我的发布界面可用", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeleteClick(int position) {
                // 搜索结果界面不需要删除功能
                Toast.makeText(ListingActivity.this, "此功能仅在我的发布界面可用", Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy <= 0) return;
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager == null) return;
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
                if (!isLoading && (visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 4) {
                    appendPage();
                }
            }
        });
    }

    private void setupBookAdapter() {
        if (adapter != null) {
            adapter.updateData(bookList);
        }
    }

    private void resetPagination() {
        currentPage = 0;
        bookList = new ArrayList<>();
        appendPage();
    }

    private void appendPage() {
        if (isLoading) return;
        isLoading = true;
        int fromIndex = currentPage * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, filteredBooks.size());
        if (fromIndex < toIndex) {
            bookList.addAll(filteredBooks.subList(fromIndex, toIndex));
            currentPage++;
            setupBookAdapter();
        }
        isLoading = false;
        updateEmptyState();
    }

    private void showBookDetails(int position) {
        if (position >= 0 && position < bookList.size()) {
            com.example.invictus_shubham.domain.model.Book selectedBook = bookList.get(position);
            Toast.makeText(this, "已选择: " + selectedBook.getTitle(), Toast.LENGTH_SHORT).show();

            // 跳转到商品详情界面
            Intent intent = new Intent(ListingActivity.this, ProductProfile.class);
            intent.putExtra("book_title", selectedBook.getTitle());
            intent.putExtra("book_author", selectedBook.getAuthor());
            intent.putExtra("book_price", selectedBook.getPrice());
            intent.putExtra("book_seller", selectedBook.getSeller());
            intent.putExtra("book_phone", selectedBook.getPhone());
            intent.putExtra("book_image_path", selectedBook.getImageUrl());
            // 添加卖家邮箱信息
            intent.putExtra("book_seller_email", selectedBook.getUserEmail());
            intent.putExtra("book_id", selectedBook.getId());
            intent.putExtra("book_seller_id", selectedBook.getSellerId());
            startActivity(intent);
        }
    }

    private void updateEmptyState() {
        LinearLayout emptyContainer = findViewById(R.id.emptyContainer);
        if (emptyContainer != null) {
            if (bookList.isEmpty()) {
                emptyContainer.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                emptyContainer.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentNavItem = 0; // 浏览
        updateNavSelection(0);
    }
}
