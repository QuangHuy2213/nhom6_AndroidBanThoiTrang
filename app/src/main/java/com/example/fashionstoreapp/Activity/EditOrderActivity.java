package com.example.fashionstoreapp.Activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Order;
import com.example.fashionstoreapp.R;

public class EditOrderActivity extends AppCompatActivity {
    
    private EditText etCustomerName, etCustomerPhone, etDeliveryAddress, etOrderTotal, etOrderDate, etOrderNotes;
    private Button btnStatusPending, btnStatusConfirmed, btnStatusShipped, btnStatusDelivered;
    private Button btnSave, btnCancel;
    private TextView tvDialogTitle, tvStatusPreview;
    
    private DatabaseHelper databaseHelper;
    private Order currentOrder;
    private String selectedStatus = "Đang xử lý";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_edit_order);
        
        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupListeners();
        

        currentOrder = (Order) getIntent().getSerializableExtra("order");
        if (currentOrder != null) {
            loadOrderData();
        }
    }

    private void initViews() {
        etCustomerName = findViewById(R.id.etCustomerName);
        etCustomerPhone = findViewById(R.id.etCustomerPhone);
        etDeliveryAddress = findViewById(R.id.etDeliveryAddress);
        etOrderTotal = findViewById(R.id.etOrderTotal);
        etOrderDate = findViewById(R.id.etOrderDate);
        etOrderNotes = findViewById(R.id.etOrderNotes);
        btnStatusPending = findViewById(R.id.btnStatusPending);
        btnStatusConfirmed = findViewById(R.id.btnStatusConfirmed);
        btnStatusShipped = findViewById(R.id.btnStatusShipped);
        btnStatusDelivered = findViewById(R.id.btnStatusDelivered);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        tvDialogTitle = findViewById(R.id.tvDialogTitle);
        tvStatusPreview = findViewById(R.id.tvStatusPreview);
    }

    private void setupListeners() {
        btnStatusPending.setOnClickListener(v -> setStatus("Đang xử lý"));
        btnStatusConfirmed.setOnClickListener(v -> setStatus("Đã xác nhận"));
        btnStatusShipped.setOnClickListener(v -> setStatus("Đã giao hàng"));
        btnStatusDelivered.setOnClickListener(v -> setStatus("Đã nhận hàng"));
        
        btnSave.setOnClickListener(v -> saveOrder());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadOrderData() {
        if (currentOrder != null) {
            tvDialogTitle.setText("Sửa đơn hàng");
            etCustomerName.setText(currentOrder.getFullname());
            etCustomerPhone.setText(currentOrder.getPhone());
            etDeliveryAddress.setText(currentOrder.getAddress());
            etOrderTotal.setText(String.valueOf(currentOrder.getTotal()));
            etOrderDate.setText(currentOrder.getBooking_Date() != null ? currentOrder.getBooking_Date().toString() : "");
            etOrderNotes.setText("");
            selectedStatus = currentOrder.getStatus() != null ? currentOrder.getStatus() : "Đang xử lý";
            updateStatusPreview();
        } else {
            tvDialogTitle.setText("Thêm đơn hàng");
            selectedStatus = "Đang xử lý";
            updateStatusPreview();
        }
    }

    private void setStatus(String status) {
        selectedStatus = status;
        updateStatusPreview();
    }

    private void updateStatusPreview() {
        tvStatusPreview.setText(selectedStatus);

        resetButtonStyles();
        switch (selectedStatus) {
            case "Đang xử lý":
                btnStatusPending.setBackgroundResource(R.drawable.status_pending_background);
                break;
            case "Đã xác nhận":
                btnStatusConfirmed.setBackgroundResource(R.drawable.status_confirmed_background);
                break;
            case "Đã giao hàng":
                btnStatusShipped.setBackgroundResource(R.drawable.status_shipped_background);
                break;
            case "Đã nhận hàng":
                btnStatusDelivered.setBackgroundResource(R.drawable.status_delivered_background);
                break;
        }
    }

    private void resetButtonStyles() {
        btnStatusPending.setBackgroundResource(R.drawable.admin_cancel_button_background);
        btnStatusConfirmed.setBackgroundResource(R.drawable.admin_cancel_button_background);
        btnStatusShipped.setBackgroundResource(R.drawable.admin_cancel_button_background);
        btnStatusDelivered.setBackgroundResource(R.drawable.admin_cancel_button_background);
    }

    private void saveOrder() {
        String customerName = etCustomerName.getText().toString().trim();
        String phone = etCustomerPhone.getText().toString().trim();
        String address = etDeliveryAddress.getText().toString().trim();

        if (TextUtils.isEmpty(customerName)) {
            etCustomerName.setError("Tên khách hàng không được để trống");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            etCustomerPhone.setError("Số điện thoại không được để trống");
            return;
        }
        if (TextUtils.isEmpty(address)) {
            etDeliveryAddress.setError("Địa chỉ không được để trống");
            return;
        }

        boolean success = databaseHelper.updateOrderWithStatus(currentOrder.getId(), customerName, phone, address, currentOrder.getPayment_Method() != null ? currentOrder.getPayment_Method() : "COD", selectedStatus);

        if (success) {
            Toast.makeText(this, "Cập nhật đơn hàng thành công", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Cập nhật đơn hàng thất bại", Toast.LENGTH_SHORT).show();
        }
    }
}

