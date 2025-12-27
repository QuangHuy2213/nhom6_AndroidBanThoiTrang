package com.example.fashionstoreapp.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoreapp.Adapter.ProductAdapter;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Category;
import com.example.fashionstoreapp.Model.Product;
import com.example.fashionstoreapp.R;

import java.util.List;

public class ProductsActivity extends AppCompatActivity {

    ProductAdapter productAdapter;
    EditText etSearch;

    TextView tvResult;
    ImageView ivSearch, ivHome, ivUser, ivCart, ivHistory;
    RecyclerView rcProduct;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);
        databaseHelper = new DatabaseHelper(this);
        AnhXa();
        appBarClick();
        Category category = (Category) getIntent().getSerializableExtra("category");
        String searchContent = getIntent().getStringExtra("searchContent");
        
        if (category != null) {
            loadProductCategory(category);
        } else if (searchContent != null && !searchContent.isEmpty()) {
            etSearch.setText(searchContent);
            loadProductSearch();
        } else {
            // Default: show empty state
            tvResult.setText("0 Results");
        }
        ivSearchClick();
    }

    private void loadProductCategory(Category category) {
        List<Product> products = databaseHelper.getProductsByCategory(category.getId());
        tvResult.setText(products.size()+ " Results of category: " + category.getCategory_Name());
        productAdapter=new ProductAdapter(products,ProductsActivity.this);
        rcProduct.setHasFixedSize(true);
        GridLayoutManager layoutManager=new GridLayoutManager(getApplicationContext(),2);
        rcProduct.setLayoutManager(layoutManager);
        rcProduct.setAdapter(productAdapter);
    }

    private void ivSearchClick() {
        ivSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProductsActivity.this, ProductsActivity.class);
                intent.putExtra("searchContent", etSearch.getText().toString());
                startActivity(intent);
            }
        });

        etSearch.setOnKeyListener(new View.OnKeyListener() {
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if ((event.getAction() == KeyEvent.ACTION_DOWN) &&
                        (keyCode == KeyEvent.KEYCODE_ENTER)) {
                    Intent intent = new Intent(ProductsActivity.this, ProductsActivity.class);
                    intent.putExtra("searchContent", etSearch.getText().toString());
                    intent.putExtra("category_id", "-1");
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });
    }

    private void loadProductSearch() {
        List<Product> newProductsList = databaseHelper.searchProducts(etSearch.getText().toString());
        tvResult.setText(newProductsList.size() +" Results");
        productAdapter=new ProductAdapter(newProductsList,ProductsActivity.this);
        rcProduct.setHasFixedSize(true);
        GridLayoutManager layoutManager=new GridLayoutManager(getApplicationContext(),2);
        rcProduct.setLayoutManager(layoutManager);
        rcProduct.setAdapter(productAdapter);
    }

    private void appBarClick() {
        ivHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProductsActivity.this, MainActivity.class));
                finish();
            }
        });
        ivUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProductsActivity.this, UserActivity.class));
                finish();
            }
        });
        ivCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProductsActivity.this, CartActivity.class));
                finish();
            }
        });

        ivHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProductsActivity.this, OrderActivity.class));
                finish();
            }
        });
    }
    private void AnhXa() {
        rcProduct = findViewById(R.id.view);
        etSearch = findViewById(R.id.etSearch);
        ivSearch = findViewById(R.id.ivSearch);
        //appBar
        ivHome = findViewById(R.id.ivHome);
        ivCart = findViewById(R.id.ivCart);
        ivHistory = findViewById(R.id.ivHistory);
        ivUser = findViewById(R.id.ivUser);
        //
        tvResult = findViewById(R.id.tvResult);
    }
}
