package com.example.invictus_shubham;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.invictus_shubham.util.PriceUtils;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class OrderCreateActivity extends AppCompatActivity {
    private LinearLayout stepSelect;
    private LinearLayout stepConfirm;
    private LinearLayout stepPay;
    private TextView stepIndicator;
    private TextView bookTitle;
    private TextView bookPrice;
    private TextView buyerInfo;
    private TextView sellerInfo;
    private TextView orderTotal;
    private TextView walletBalance;
    private TextView payableAmount;
    private EditText quantityInput;
    private ImageView bookImage;
    private Button btnPrev;
    private Button btnNext;
    private int currentStep = 1;
    private long unitPriceCents = 0;
    private String bookId;
    private String sellerId;
    private String buyerId;
    private boolean waitingForPayment = false;

    private com.example.invictus_shubham.ui.viewmodel.BookViewModel bookViewModel;
    private com.example.invictus_shubham.ui.viewmodel.AuthViewModel authViewModel;
    private com.example.invictus_shubham.ui.viewmodel.OrderViewModel orderViewModel;
    private com.example.invictus_shubham.ui.viewmodel.WalletViewModel walletViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_create);

        bookId = getIntent().getStringExtra("book_id");
        sellerId = getIntent().getStringExtra("seller_id");
        if (bookId == null || sellerId == null) {
            finish();
            return;
        }

        authViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.AuthViewModel.class);
        orderViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.OrderViewModel.class);
        bookViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.BookViewModel.class);
        walletViewModel = new ViewModelProvider(this).get(com.example.invictus_shubham.ui.viewmodel.WalletViewModel.class);

        buyerId = authViewModel.currentUserEmail();
        if (buyerId == null || buyerId.isEmpty()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        stepSelect = findViewById(R.id.stepSelect);
        stepConfirm = findViewById(R.id.stepConfirm);
        stepPay = findViewById(R.id.stepPay);
        stepIndicator = findViewById(R.id.stepIndicator);
        bookTitle = findViewById(R.id.orderBookTitle);
        bookPrice = findViewById(R.id.orderBookPrice);
        buyerInfo = findViewById(R.id.orderBuyer);
        sellerInfo = findViewById(R.id.orderSeller);
        orderTotal = findViewById(R.id.orderTotal);
        walletBalance = findViewById(R.id.walletBalance);
        payableAmount = findViewById(R.id.payableAmount);
        quantityInput = findViewById(R.id.orderQuantity);
        bookImage = findViewById(R.id.orderBookImage);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);

        btnPrev.setOnClickListener(v -> goPrev());
        btnNext.setOnClickListener(v -> goNext());

        quantityInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateTotals();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        buyerInfo.setText("买家: " + buyerId);
        sellerInfo.setText("卖家: " + sellerId);

        bookViewModel.getBookById(bookId).observe(this, book -> {
            if (book == null) {
                Toast.makeText(this, "商品不存在", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            bookTitle.setText(book.getTitle());
            bookPrice.setText("单价: " + (book.getPrice() != null ? book.getPrice() : "未知"));
            unitPriceCents = PriceUtils.parsePriceCents(book.getPrice());
            if (book.getImageUrl() != null && !book.getImageUrl().isEmpty()) {
                Glide.with(this).load(book.getImageUrl()).centerCrop().into(bookImage);
            }
            updateTotals();
        });

        walletViewModel.wallet(buyerId).observe(this, wallet -> {
            if (wallet != null) {
                walletBalance.setText("余额: " + PriceUtils.formatAmount(wallet.getBalanceCents()));
            }
        });

        orderViewModel.getOrderState().observe(this, state -> {
            if (state.getData() != null) {
                if (waitingForPayment) {
                    waitingForPayment = false;
                    orderViewModel.payOrder(state.getData().getId(), buyerId, "WALLET");
                } else {
                    Toast.makeText(this, "订单已创建", Toast.LENGTH_SHORT).show();
                }
            } else if (state.getError() != null && !state.getError().isEmpty()) {
                waitingForPayment = false;
                Toast.makeText(this, state.getError(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void goPrev() {
        if (currentStep > 1) {
            currentStep -= 1;
            updateStepUi();
        }
    }

    private void goNext() {
        if (currentStep == 1) {
            currentStep = 2;
            updateTotals();
            updateStepUi();
        } else if (currentStep == 2) {
            currentStep = 3;
            updateTotals();
            updateStepUi();
        } else {
            int quantity = getQuantity();
            if (unitPriceCents <= 0) {
                Toast.makeText(this, "价格校验失败", Toast.LENGTH_SHORT).show();
                return;
            }
            waitingForPayment = true;
            orderViewModel.createOrder(bookId, buyerId, sellerId, quantity, unitPriceCents);
        }
    }

    private void updateStepUi() {
        stepIndicator.setText("步骤 " + currentStep + "/3");
        stepSelect.setVisibility(currentStep == 1 ? android.view.View.VISIBLE : android.view.View.GONE);
        stepConfirm.setVisibility(currentStep == 2 ? android.view.View.VISIBLE : android.view.View.GONE);
        stepPay.setVisibility(currentStep == 3 ? android.view.View.VISIBLE : android.view.View.GONE);
        btnPrev.setEnabled(currentStep > 1);
        btnNext.setText(currentStep == 3 ? "立即支付" : "下一步");
    }

    private void updateTotals() {
        int quantity = getQuantity();
        long total = unitPriceCents * quantity;
        orderTotal.setText("合计: " + PriceUtils.formatAmount(total));
        payableAmount.setText("应付: " + PriceUtils.formatAmount(total));
    }

    private int getQuantity() {
        try {
            String text = quantityInput.getText().toString().trim();
            int value = Integer.parseInt(text);
            return Math.max(value, 1);
        } catch (Exception e) {
            return 1;
        }
    }

    
}
