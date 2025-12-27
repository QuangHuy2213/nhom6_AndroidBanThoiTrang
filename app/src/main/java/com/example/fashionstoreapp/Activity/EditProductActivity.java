package com.example.fashionstoreapp.Activity;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Category;
import com.example.fashionstoreapp.Model.Product;
import com.example.fashionstoreapp.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class EditProductActivity extends AppCompatActivity {
    private EditText etProductName, etProductDescription, etProductPrice, etProductQuantity;
    private Spinner spProductCategory;
    private ImageView ivProductPreview;
    private Button btnSelectImage, btnTakePhoto, btnSave, btnCancel;
    private TextView tvDialogTitle;

    private DatabaseHelper databaseHelper;
    private Product currentProduct;
    private Uri imageUri;
    private Bitmap selectedImage;
    private List<Category> categoryList = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;
    private int selectedCategoryId = -1;

    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_edit_product);

        databaseHelper = new DatabaseHelper(this);
        currentProduct = (Product) getIntent().getSerializableExtra("product");
        initViews();
        setupCategorySpinner();
        setupListeners();

        if (currentProduct != null) loadProductData();
    }

    private void initViews() {
        etProductName = findViewById(R.id.etProductName);
        etProductDescription = findViewById(R.id.etProductDescription);
        etProductPrice = findViewById(R.id.etProductPrice);
        etProductQuantity = findViewById(R.id.etProductQuantity);
        spProductCategory = findViewById(R.id.spProductCategory);
        ivProductPreview = findViewById(R.id.ivProductPreview);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        tvDialogTitle = findViewById(R.id.tvDialogTitle);
    }

    private void setupCategorySpinner() {
        List<Category> categories = databaseHelper.getAllCategories();
        if (categories != null) {
            categoryList.clear();
            categoryList.addAll(categories);
        }

        List<String> categoryNames = new ArrayList<>();
        for (Category category : categoryList) {
            categoryNames.add(category.getCategory_Name());
        }

        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProductCategory.setAdapter(categoryAdapter);
        spProductCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < categoryList.size()) {
                    selectedCategoryId = categoryList.get(position).getId();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedCategoryId = -1;
            }
        });
    }

    private void setupListeners() {
        // Chọn ảnh từ thư viện / chụp ảnh, và lưu sản phẩm
        btnSelectImage.setOnClickListener(v -> checkGalleryPermission());
        btnTakePhoto.setOnClickListener(v -> checkCameraPermission());
        btnSave.setOnClickListener(v -> saveProduct());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadProductData() {
        tvDialogTitle.setText("Sửa Sản phẩm");
        etProductName.setText(currentProduct.getProduct_Name());
        etProductDescription.setText(currentProduct.getDescription());
        etProductPrice.setText(String.valueOf(currentProduct.getPrice()));
        etProductQuantity.setText(String.valueOf(currentProduct.getQuantity()));
        preselectCategory(currentProduct.getCategory().getId());
        // Load existing image if available
        try {
            if (currentProduct.getProductImage() != null && !currentProduct.getProductImage().isEmpty()) {
                String imagePath = currentProduct.getProductImage().get(0).getUrl_Image();
                if (imagePath != null && !imagePath.isEmpty()) {
                    File imageFile = new File(imagePath);
                    if (imageFile.exists()) {
                        // Load from file path using Glide (safer than setImageURI)
                        com.bumptech.glide.Glide.with(this).load(imageFile).into(ivProductPreview);
                    } else if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                        // Load from URL (for existing demo products)
                        com.bumptech.glide.Glide.with(this).load(imagePath).into(ivProductPreview);
                    } else {
                        // Try to load as URI using Glide (safer than setImageURI)
                        try {
                            com.bumptech.glide.Glide.with(this).load(imagePath).into(ivProductPreview);
                        } catch (Exception e) {
                            // Ignore
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== Gallery ====================
    private void checkGalleryPermission() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, PERMISSION_REQUEST_CODE);
        }
    }

    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    imageUri = result.getData().getData();
                    try {
                        // Use Glide to load image from URI (handles picker URIs safely)
                        com.bumptech.glide.Glide.with(this)
                                .load(imageUri)
                                .into(ivProductPreview);
                        
                        // Also get bitmap for saving later
                        try {
                            selectedImage = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                        } catch (Exception e) {
                            // If we can't get bitmap now, we'll copy from URI when saving
                            e.printStackTrace();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Không thể load ảnh", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    // ==================== Camera ====================
    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CODE);
        }
    }

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        selectedImage = (Bitmap) extras.get("data");
                        if (selectedImage != null) {
                            ivProductPreview.setImageBitmap(selectedImage);
                        }
                    }
                }
            });

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(intent);
    }

    private String saveImageToStorage(Bitmap bitmap) {
        try {
            // Create products directory in external storage
            File productsDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "products");
            if (!productsDir.exists()) {
                productsDir.mkdirs();
            }
            
            // Create file with unique name
            String filename = "product_" + System.currentTimeMillis() + ".jpg";
            File imageFile = new File(productsDir, filename);
            
            // Save bitmap to file
            FileOutputStream out = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();
            
            // Return the absolute path
            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private String copyImageFromUri(Uri uri) {
        try {
            // Create products directory
            File productsDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "products");
            if (!productsDir.exists()) {
                productsDir.mkdirs();
            }
            
            // Create file with unique name
            String filename = "product_" + System.currentTimeMillis() + ".jpg";
            File destFile = new File(productsDir, filename);
            
            // Copy from source URI to destination file
            InputStream in = getContentResolver().openInputStream(uri);
            if (in == null) return null;
            
            OutputStream out = new FileOutputStream(destFile);
            byte[] buffer = new byte[1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            in.close();
            out.flush();
            out.close();
            
            return destFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ==================== Save Product ====================
    private void saveProduct() {
        String name = etProductName.getText().toString().trim();
        String desc = etProductDescription.getText().toString().trim();
        String priceStr = etProductPrice.getText().toString().trim();
        String qtyStr = etProductQuantity.getText().toString().trim();

        if (TextUtils.isEmpty(name)) { etProductName.setError("Tên sản phẩm không được để trống"); return; }
        if (TextUtils.isEmpty(priceStr)) { etProductPrice.setError("Giá không được để trống"); return; }
        if (TextUtils.isEmpty(qtyStr)) { etProductQuantity.setError("Số lượng không được để trống"); return; }
        if (selectedCategoryId == -1) {
            Toast.makeText(this, "Vui lòng chọn danh mục", Toast.LENGTH_SHORT).show();
            spProductCategory.requestFocus();
            return;
        }

        try {
            int price = Integer.parseInt(priceStr);
            int quantity = Integer.parseInt(qtyStr);
            int categoryId = selectedCategoryId;

            // Save image and get file path
            String imagePath = "";
            
            if (selectedImage != null) {
                // User selected a new image - save it
                if (imageUri != null) {
                    // Image from gallery - copy it
                    imagePath = copyImageFromUri(imageUri);
                    if (imagePath == null) {
                        // Fallback: save bitmap directly
                        imagePath = saveImageToStorage(selectedImage);
                    }
                } else {
                    // Image from camera - save bitmap
                    imagePath = saveImageToStorage(selectedImage);
                }
                
                if (imagePath == null || imagePath.isEmpty()) {
                    Toast.makeText(this, "Lưu ảnh thất bại", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else if (currentProduct != null && currentProduct.getProductImage() != null && !currentProduct.getProductImage().isEmpty()) {
                // Keep existing image if no new image selected
                String existingPath = currentProduct.getProductImage().get(0).getUrl_Image();
                if (existingPath != null && !existingPath.isEmpty() && new File(existingPath).exists()) {
                    imagePath = existingPath;
                }
            }

            boolean success;
            if (currentProduct != null) {
                success = databaseHelper.updateProduct(currentProduct.getId(), name, desc, price, quantity, categoryId, imagePath);
            } else {
                success = databaseHelper.addProduct(name, desc, price, quantity, categoryId, imagePath);
            }

            if (success) {
                Toast.makeText(this, "Lưu sản phẩm thành công", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Lưu sản phẩm thất bại", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Vui lòng nhập số hợp lệ", Toast.LENGTH_SHORT).show();
        }
    }

    private void preselectCategory(int categoryId) {
        selectedCategoryId = categoryId;
        if (categoryList == null) {
            categoryList = new ArrayList<>();
        }
        if (categoryList.isEmpty()) {
            Category category = databaseHelper.getCategoryById(categoryId);
            if (category != null) {
                categoryList.add(category);
                if (categoryAdapter != null) {
                    categoryAdapter.add(category.getCategory_Name());
                    categoryAdapter.notifyDataSetChanged();
                }
            }
        }

        if (categoryAdapter == null || categoryList.isEmpty()) {
            return;
        }

        for (int i = 0; i < categoryList.size(); i++) {
            if (categoryList.get(i).getId() == categoryId) {
                spProductCategory.setSelection(i);
                return;
            }
        }

        Category category = databaseHelper.getCategoryById(categoryId);
        if (category != null) {
            categoryList.add(0, category);
            categoryAdapter.insert(category.getCategory_Name(), 0);
            categoryAdapter.notifyDataSetChanged();
            spProductCategory.setSelection(0);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (permissions[0].equals(Manifest.permission.CAMERA)) openCamera();
            else openGallery();
        }
    }
}
