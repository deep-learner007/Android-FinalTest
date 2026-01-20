package com.example.invictus_shubham;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.invictus_shubham.util.PriceUtils;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class OrderDetailActivity extends AppCompatActivity {
    private TextView title;
    private TextView author;
    private TextView specs;
    private TextView amount;
    private TextView stepPending;
    private TextView stepPaid;
    private TextView stepShipping;
    private TextView stepCompleted;
    private TextView stepCanceled;
    private TextView statusTip;
    private Button btnPay;
    private Button btnCancel;
    private ImageView imageView;
    private OrderHistoryAdapter historyAdapter;
    private com.example.invictus_shubham.ui.viewmodel.OrderViewModel orderViewModel;
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        orderId = getIntent().getStringExtra("order_id");
        if (orderId == null || orderId.isEmpty()) {
            finish();
            return;
        }

        orderViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.OrderViewModel.class);
        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        imageView = findViewById(R.id.detailBookImage);
        title = findViewById(R.id.detailBookTitle);
        author = findViewById(R.id.detailBookAuthor);
        specs = findViewById(R.id.detailBookSpecs);
        amount = findViewById(R.id.detailOrderAmount);
        stepPending = findViewById(R.id.stepPending);
        stepPaid = findViewById(R.id.stepPaid);
        stepShipping = findViewById(R.id.stepShipping);
        stepCompleted = findViewById(R.id.stepCompleted);
        stepCanceled = findViewById(R.id.stepCanceled);
        statusTip = findViewById(R.id.orderStatusTip);
        btnPay = findViewById(R.id.btnPay);
        btnCancel = findViewById(R.id.btnCancel);

        RecyclerView historyList = findViewById(R.id.orderHistoryList);
        historyList.setLayoutManager(new LinearLayoutManager(this));
        historyAdapter = new OrderHistoryAdapter(this, new java.util.ArrayList<>());
        historyList.setAdapter(historyAdapter);

        btnPay.setOnClickListener(v -> {
            String buyer = authViewModel.currentUserEmail();
            if (buyer == null || buyer.isEmpty()) {
                Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
                return;
            }
            orderViewModel.payOrder(orderId, buyer, "WALLET");
        });

        btnCancel.setOnClickListener(v -> {
            String userId = authViewModel.currentUserEmail();
            if (userId == null || userId.isEmpty()) {
                Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
                return;
            }
            orderViewModel.cancelOrder(orderId, userId);
        });

        orderViewModel.getOrderState().observe(this, state -> {
            if (state.getData() != null) {
                bindOrder(state.getData());
            } else if (state.getError() != null && !state.getError().isEmpty()) {
                Toast.makeText(this, state.getError(), Toast.LENGTH_SHORT).show();
            }
        });

        orderViewModel.orderHistory(orderId).observe(this, list -> {
            historyAdapter.updateData(list != null ? list : new java.util.ArrayList<>());
        });

        orderViewModel.loadOrder(orderId);
    }

    private void bindOrder(com.example.invictus_shubham.domain.model.Order order) {
        title.setText(order.getBookTitle() != null ? order.getBookTitle() : "未知商品");
        author.setText(order.getBookAuthor() != null ? order.getBookAuthor() : "未知作者");
        String specsText = "规格: " + safe(order.getBookBranch()) + " " + safe(order.getBookSemester()) + " " + safe(order.getBookCourse());
        specs.setText(specsText.trim());
        amount.setText("金额: " + PriceUtils.formatAmount(order.getTotalPriceCents()));
        if (order.getBookImageUrl() != null && !order.getBookImageUrl().isEmpty()) {
            Glide.with(this).load(order.getBookImageUrl()).centerCrop().into(imageView);
        }
        statusTip.setText(com.example.invictus_shubham.util.OrderStatusTextUtils.detail(order.getStatus()));
        updateProgress(order.getStatus());
        btnPay.setEnabled(order.getStatus() == com.example.invictus_shubham.domain.model.OrderStatus.PENDING_PAYMENT);
        btnCancel.setEnabled(order.getStatus() != com.example.invictus_shubham.domain.model.OrderStatus.COMPLETED
                && order.getStatus() != com.example.invictus_shubham.domain.model.OrderStatus.CANCELED);
    }

    private void updateProgress(com.example.invictus_shubham.domain.model.OrderStatus status) {
        int active = getResources().getColor(R.color.colorPrimary);
        int inactive = getResources().getColor(android.R.color.darker_gray);
        stepPending.setTextColor(status == com.example.invictus_shubham.domain.model.OrderStatus.PENDING_PAYMENT ? active : inactive);
        stepPaid.setTextColor(status == com.example.invictus_shubham.domain.model.OrderStatus.PAID ? active : inactive);
        stepShipping.setTextColor(status == com.example.invictus_shubham.domain.model.OrderStatus.SHIPPING ? active : inactive);
        stepCompleted.setTextColor(status == com.example.invictus_shubham.domain.model.OrderStatus.COMPLETED ? active : inactive);
        stepCanceled.setTextColor(status == com.example.invictus_shubham.domain.model.OrderStatus.CANCELED ? active : inactive);
    }

    private String safe(String text) {
        return text != null ? text : "";
    }
}
