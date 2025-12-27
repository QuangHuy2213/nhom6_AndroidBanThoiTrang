package com.example.fashionstoreapp.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoreapp.Adapter.CheckOutAdapter;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Address;
import com.example.fashionstoreapp.Model.Cart;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;
import com.example.fashionstoreapp.Somethings.ObjectSharedPreferences;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CheckOutActivity extends AppCompatActivity {

    ImageView ivBack;
    TextView tvUserName, tvAddress, tvTotalPrice, tvPhoneNumber, tvChangeAddress, tvAddAddress, tvPayOnDelivery;
    Button btnPlaceOrder;
    ConstraintLayout constraintLayoutAddress, constraintLayoutNotAddress, placeOrder, placeOrderSuccess;

    RadioButton rbPayOnDelivery;

    RecyclerView.Adapter checkOutAdapter;

    RecyclerView recyclerView;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_out);
        databaseHelper = new DatabaseHelper(this);
        AnhXa();
        LoadAddress();
        LoadProductItem();
        ivBackClick();
        constraintLayoutNotAddressClick();
        tvChangeAddressClick();
        btnPlaceOrderClick();
    }

    private void btnPlaceOrderClick() {
        btnPlaceOrder.setOnClickListener(v -> {
            if (rbPayOnDelivery.isChecked()) {
                newOrder("Pay on Delivery");
            } else {
                Toast.makeText(getApplicationContext(), "Please choose a payment method", Toast.LENGTH_LONG).show();
            }
        });

    }

    private void newOrder(String method) {
        Address address = ObjectSharedPreferences.getSavedObjectFromPreference(CheckOutActivity.this, "address", "MODE_PRIVATE", Address.class);
        if (address == null) {
            Toast.makeText(CheckOutActivity.this.getApplicationContext(), "Please add your address before place order", Toast.LENGTH_SHORT).show();
        } else {
            long id = databaseHelper.placeOrder(
                    ObjectSharedPreferences.getSavedObjectFromPreference(CheckOutActivity.this, "User", "MODE_PRIVATE", User.class).getId(),
                    tvUserName.getText().toString(),
                    tvPhoneNumber.getText().toString().replace("(", "").replace(")", ""),
                    tvAddress.getText().toString(),
                    method
            );
            if (id > 0) {
                placeOrder.setVisibility(View.GONE);
                placeOrderSuccess.setVisibility(View.VISIBLE);
                Button btnContinueShopping = findViewById(R.id.btnContinueShopping);
                btnContinueShopping.setOnClickListener(v1 -> {
                    placeOrder.setVisibility(View.VISIBLE);
                    placeOrderSuccess.setVisibility(View.GONE);
                    startActivity(new Intent(CheckOutActivity.this, MainActivity.class));
                });
            }
        }
    }

    private void tvChangeAddressClick() {
        tvChangeAddress.setOnClickListener(v -> {
            startActivity(new Intent(CheckOutActivity.this, AddressActivity.class));
            finish();
        });
    }

    private void constraintLayoutNotAddressClick() {
        constraintLayoutNotAddress.setOnClickListener(v -> {
            startActivity(new Intent(CheckOutActivity.this, AddressActivity.class));
            finish();
        });
    }

    private void ivBackClick() {
        ivBack.setOnClickListener(v -> {
            onBackPressed();
        });
    }

    private void LoadProductItem() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        recyclerView = findViewById(R.id.view);
        recyclerView.setLayoutManager(linearLayoutManager);
        User user = ObjectSharedPreferences.getSavedObjectFromPreference(CheckOutActivity.this, "User", "MODE_PRIVATE", User.class);
        List<Cart> listCart = databaseHelper.getCartByUser(user.getId());
        checkOutAdapter = new CheckOutAdapter(listCart, CheckOutActivity.this);
        recyclerView.setAdapter(checkOutAdapter);

        int Total = 0;
        for (Cart y : listCart) {
            Total += y.getCount() * y.getProduct().getPrice();
        }
        Locale localeEN = new Locale("en", "EN");
        NumberFormat en = NumberFormat.getInstance(localeEN);
        tvTotalPrice.setText(en.format(Total));
    }

    private void LoadAddress() {
        Address address = ObjectSharedPreferences.getSavedObjectFromPreference(CheckOutActivity.this, "address", "MODE_PRIVATE", Address.class);
        if (address == null) {
            constraintLayoutAddress.setVisibility(View.GONE);
            constraintLayoutNotAddress.setVisibility(View.VISIBLE);
        } else {
            tvPhoneNumber.setText("(" + address.getPhoneNumber() + ")");
            tvUserName.setText(address.getFullName());
            tvAddress.setText(address.getAddress());
        }
    }

    private void AnhXa() {
        ivBack = findViewById(R.id.ivBack);
        tvUserName = findViewById(R.id.tvUserName);
        tvPhoneNumber = findViewById(R.id.tvPhoneNumber);
        tvAddress = findViewById(R.id.tvAddress);
        tvChangeAddress = findViewById(R.id.tvChangeAddress);
        tvAddAddress = findViewById(R.id.tvAddAddress);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        constraintLayoutAddress = findViewById(R.id.constraintLayoutAddress);
        constraintLayoutNotAddress = findViewById(R.id.constraintLayoutNotAddress);
        placeOrderSuccess = findViewById(R.id.placeOrderSuccess);
        placeOrder = findViewById(R.id.placeOrder);
        tvPayOnDelivery = findViewById(R.id.tvPayOnDelivery);
        rbPayOnDelivery = findViewById(R.id.rbPayOnDelivery);
    }
}