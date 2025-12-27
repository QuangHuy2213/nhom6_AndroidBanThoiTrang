package com.example.fashionstoreapp.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Fragment.AdminCategoryFragment;
import com.example.fashionstoreapp.Fragment.AdminProductFragment;
import com.example.fashionstoreapp.Fragment.AdminUserFragment;
import com.example.fashionstoreapp.Fragment.AdminOrderFragment;
import com.example.fashionstoreapp.Fragment.AdminStatisticsFragment;
import com.example.fashionstoreapp.Model.Category;
import com.example.fashionstoreapp.Model.Product;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.Model.Order;
import com.example.fashionstoreapp.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import android.view.View;

public class AdminActivity extends AppCompatActivity implements
        AdminCategoryFragment.OnCategoryFragmentListener,
        AdminProductFragment.OnProductFragmentListener,
        AdminUserFragment.OnUserFragmentListener,
        AdminOrderFragment.OnOrderFragmentListener {

    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private FloatingActionButton fabAdd;
    private ImageView ivLogout;
    private DatabaseHelper databaseHelper;

    // Các fragment quản lý
    private AdminCategoryFragment categoryFragment;
    private AdminProductFragment productFragment;
    private AdminUserFragment userFragment;
    private AdminOrderFragment orderFragment;
    private AdminStatisticsFragment statisticsFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupViewPager();
        setupListeners();
    }

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        fabAdd = findViewById(R.id.fabAdd);
        ivLogout = findViewById(R.id.ivLogout);
    }

    private void setupViewPager() {
        AdminPagerAdapter adapter = new AdminPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Đặt tên tab
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Danh mục");
                    break;
                case 1:
                    tab.setText("Sản phẩm");
                    break;
                case 2:
                    tab.setText("Người dùng");
                    break;
                case 3:
                    tab.setText("Đơn hàng");
                    break;
                case 4:
                    tab.setText("Thống kê");
                    break;
            }
        }).attach();

        // Ẩn nút thêm khi ở tab Thống kê
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position == 4) { // Tab Thống kê
                    fabAdd.setVisibility(View.GONE);
                } else {
                    fabAdd.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void setupListeners() {
        // Xử lý nút Thêm (+)
        fabAdd.setOnClickListener(v -> {
            int currentTab = tabLayout.getSelectedTabPosition();
            switch (currentTab) {
                case 0: // Danh mục
                    showCategoryDialog(null);
                    break;
                case 1: // Sản phẩm
                    showProductDialog(null);
                    break;
                case 2: // Người dùng
                    showUserDialog(null);
                    break;
                case 3:
                    break;
                case 4:
                    break;
            }
        });


        ivLogout.setOnClickListener(v -> {

            getSharedPreferences("User", 0).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }


    @Override
    public void onAddCategory() {
        showCategoryDialog(null);
    }

    @Override
    public void onEditCategory(Category category) {
        Intent intent = new Intent(this, EditCategoryActivity.class);
        intent.putExtra("category", category);
        startActivityForResult(intent, 1001);
    }

    @Override
    public void onAddProduct() {
        showProductDialog(null);
    }

    @Override
    public void onEditProduct(Product product) {
        Intent intent = new Intent(this, EditProductActivity.class);
        intent.putExtra("product", product);
        startActivityForResult(intent, 1002);
    }

    @Override
    public void onAddUser() {
        showUserDialog(null);
    }

    @Override
    public void onEditUser(User user) {
        Intent intent = new Intent(this, EditUserActivity.class);
        intent.putExtra("user", user);
        startActivityForResult(intent, 1003);
    }

    @Override
    public void onAddOrder() {
    }

    @Override
    public void onEditOrder(Order order) {
        Intent intent = new Intent(this, EditOrderActivity.class);
        intent.putExtra("order", order);
        startActivityForResult(intent, 1004);
    }

    private void showCategoryDialog(Category category) {

        Intent intent = new Intent(this, EditCategoryActivity.class);
        if (category != null)
            intent.putExtra("category", category);
        startActivityForResult(intent, 1001);
    }


    private void showProductDialog(Product product) {

        Intent intent = new Intent(this, EditProductActivity.class);
        if (product != null)
            intent.putExtra("product", product);
        startActivityForResult(intent, 1002);
    }


    private void showUserDialog(User user) {

        Intent intent = new Intent(this, EditUserActivity.class);
        if (user != null)
            intent.putExtra("user", user);
        startActivityForResult(intent, 1003);
    }



    private class AdminPagerAdapter extends FragmentStateAdapter {
        public AdminPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    categoryFragment = new AdminCategoryFragment();
                    return categoryFragment;
                case 1:
                    productFragment = new AdminProductFragment();
                    return productFragment;
                case 2:
                    userFragment = new AdminUserFragment();
                    return userFragment;
                case 3:
                    orderFragment = new AdminOrderFragment();
                    return orderFragment;
                case 4:
                    statisticsFragment = new AdminStatisticsFragment();
                    return statisticsFragment;
                default:
                    return new AdminCategoryFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 5;
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case 1001: // Sửa Danh mục
                    if (categoryFragment != null) {
                        categoryFragment.refreshData();
                    }
                    break;
                case 1002: // Sửa Sản phẩm
                    if (productFragment != null) {
                        productFragment.refreshData();
                    }
                    break;
                case 1003: // Sửa Người dùng
                    if (userFragment != null) {
                        userFragment.refreshData();
                    }
                    break;
                case 1004: // Sửa Đơn hàng
                    if (orderFragment != null) {
                        orderFragment.refreshData();
                    }
                    if (statisticsFragment != null) {
                        statisticsFragment.refreshData();
                    }
                    break;
            }
        }
    }
}
