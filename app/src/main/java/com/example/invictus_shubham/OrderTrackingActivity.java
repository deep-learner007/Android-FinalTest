package com.example.invictus_shubham;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageButton;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class OrderTrackingActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TextView emptyView;
    private OrderAdapter adapter;
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private com.example.invictus_shubham.ui.viewmodel.OrderViewModel orderViewModel;
    private EditText searchInput;
    private Spinner statusFilter;
    private Spinner timeFilter;
    private List<com.example.invictus_shubham.domain.model.Order> allOrders = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_tracking);

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        orderViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.OrderViewModel.class);

        recyclerView = findViewById(R.id.orderRecyclerView);
        emptyView = findViewById(R.id.orderEmpty);
        searchInput = findViewById(R.id.orderSearch);
        statusFilter = findViewById(R.id.statusFilter);
        timeFilter = findViewById(R.id.timeFilter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(this, new ArrayList<com.example.invictus_shubham.domain.model.Order>());
        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(true);
        adapter.setOnOrderClickListener(order -> {
            Intent intent = new Intent(OrderTrackingActivity.this, OrderDetailActivity.class);
            intent.putExtra("order_id", order.getId());
            startActivity(intent);
        });

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        String userId = authViewModel.currentUserEmail();
        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        setupFilterOptions();

        orderViewModel.orders(userId).observe(this, orders -> {
            allOrders = orders != null ? orders : new ArrayList<>();
            applyFilters();
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        statusFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                applyFilters();
            }
        });

        timeFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                applyFilters();
            }
        });
    }

    private void setupFilterOptions() {
        android.widget.ArrayAdapter<CharSequence> adapter = android.widget.ArrayAdapter.createFromResource(
                this,
                R.array.order_status_filter,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusFilter.setAdapter(adapter);

        android.widget.ArrayAdapter<CharSequence> timeAdapter = android.widget.ArrayAdapter.createFromResource(
                this,
                R.array.order_time_filter,
                android.R.layout.simple_spinner_item
        );
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        timeFilter.setAdapter(timeAdapter);
    }

    private void applyFilters() {
        String keyword = searchInput.getText() != null ? searchInput.getText().toString().trim().toLowerCase(Locale.getDefault()) : "";
        String status = statusFilter.getSelectedItem() != null ? statusFilter.getSelectedItem().toString() : "全部状态";
        String timeRange = timeFilter.getSelectedItem() != null ? timeFilter.getSelectedItem().toString() : "全部时间";
        long now = System.currentTimeMillis();
        long minTime = 0;
        if ("近7天".equals(timeRange)) {
            minTime = now - 7L * 24 * 60 * 60 * 1000;
        } else if ("近30天".equals(timeRange)) {
            minTime = now - 30L * 24 * 60 * 60 * 1000;
        }
        List<com.example.invictus_shubham.domain.model.Order> filtered = new ArrayList<>();
        for (com.example.invictus_shubham.domain.model.Order order : allOrders) {
            String statusText = com.example.invictus_shubham.util.OrderStatusTextUtils.text(order.getStatus());
            boolean matchStatus = "全部状态".equals(status) || statusText.equals(status);
            if (minTime > 0 && order.getUpdatedAt() < minTime) {
                continue;
            }
            String orderId = order.getId() != null ? order.getId().toLowerCase(Locale.getDefault()) : "";
            boolean matchKeyword = keyword.isEmpty()
                    || orderId.contains(keyword)
                    || (order.getBookTitle() != null && order.getBookTitle().toLowerCase(Locale.getDefault()).contains(keyword))
                    || (order.getBookAuthor() != null && order.getBookAuthor().toLowerCase(Locale.getDefault()).contains(keyword));
            if (matchStatus && matchKeyword) {
                filtered.add(order);
            }
        }
        adapter.updateData(filtered);
        if (filtered.isEmpty()) {
            emptyView.setVisibility(TextView.VISIBLE);
            recyclerView.setVisibility(RecyclerView.GONE);
        } else {
            emptyView.setVisibility(TextView.GONE);
            recyclerView.setVisibility(RecyclerView.VISIBLE);
        }
    }
}
