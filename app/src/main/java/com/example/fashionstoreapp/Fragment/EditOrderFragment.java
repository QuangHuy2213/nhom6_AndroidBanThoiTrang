package com.example.fashionstoreapp.Fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Order;
import com.example.fashionstoreapp.R;

public class EditOrderFragment extends Fragment {
    
    private EditText etCustomerName, etCustomerPhone, etDeliveryAddress, etOrderTotal, etOrderDate, etOrderNotes;
    private Button btnStatusPending, btnStatusConfirmed, btnStatusShipped, btnStatusDelivered;
    private Button btnSave, btnCancel;
    private TextView tvDialogTitle, tvStatusPreview;
    
    private DatabaseHelper databaseHelper;
    private Order currentOrder;
    private String selectedStatus = "Đang xử lý";
    
    private OnEditOrderListener listener;

    public interface OnEditOrderListener {
        void onOrderSaved();
        void onEditCancelled();
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnEditOrderListener) {
            listener = (OnEditOrderListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_edit_order, container, false);
        
        databaseHelper = new DatabaseHelper(getContext());
        initViews(view);
        setupListeners();
        
        // Get order data from arguments
        Bundle args = getArguments();
        if (args != null) {
            currentOrder = (Order) args.getSerializable("order");
            if (currentOrder != null) {
                loadOrderData();
            }
        }
        
        return view;
    }

    private void initViews(View view) {
        etCustomerName = view.findViewById(R.id.etCustomerName);
        etCustomerPhone = view.findViewById(R.id.etCustomerPhone);
        etDeliveryAddress = view.findViewById(R.id.etDeliveryAddress);
        etOrderTotal = view.findViewById(R.id.etOrderTotal);
        etOrderDate = view.findViewById(R.id.etOrderDate);
        etOrderNotes = view.findViewById(R.id.etOrderNotes);
        btnStatusPending = view.findViewById(R.id.btnStatusPending);
        btnStatusConfirmed = view.findViewById(R.id.btnStatusConfirmed);
        btnStatusShipped = view.findViewById(R.id.btnStatusShipped);
        btnStatusDelivered = view.findViewById(R.id.btnStatusDelivered);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);
        tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
        tvStatusPreview = view.findViewById(R.id.tvStatusPreview);
    }

    private void setupListeners() {
        btnStatusPending.setOnClickListener(v -> setStatus("Đang xử lý"));
        btnStatusConfirmed.setOnClickListener(v -> setStatus("Đã xác nhận"));
        btnStatusShipped.setOnClickListener(v -> setStatus("Đã giao hàng"));
        btnStatusDelivered.setOnClickListener(v -> setStatus("Đã nhận hàng"));
        
        btnSave.setOnClickListener(v -> saveOrder());
        btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditCancelled();
            }
        });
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
        // Update button styles based on selected status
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

        boolean success = databaseHelper.updateOrder(currentOrder.getId(), customerName, phone, address, "COD");

        if (success) {
            Toast.makeText(getContext(), "Cập nhật đơn hàng thành công", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onOrderSaved();
            }
        } else {
            Toast.makeText(getContext(), "Cập nhật đơn hàng thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    public void setOrder(Order order) {
        this.currentOrder = order;
        if (getView() != null) {
            loadOrderData();
        }
    }
}


