package com.example.fashionstoreapp.Activity;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Category;
import com.example.fashionstoreapp.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import android.os.Environment;

public class EditCategoryActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_CAMERA = 1002;

    private EditText etCategoryName, etCategoryDescription;
    private ImageView ivCategoryPreview;
    private Button btnSelectImage, btnTakePhoto, btnSave, btnCancel;
    private TextView tvDialogTitle;

    private DatabaseHelper databaseHelper;
    private Category currentCategory;
    private Bitmap selectedImage;
    private Uri mUri;

    public static final int MY_REQUEST_CODE = 100;
    public static final String TAG = EditCategoryActivity.class.getName();
    public static String[] storge_permissions = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
    };

    public static String[] storge_permissions_33 = {
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.READ_MEDIA_VIDEO
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_edit_category);

        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupListeners();

        currentCategory = (Category) getIntent().getSerializableExtra("category");
        if (currentCategory != null) {
            loadCategoryData();
        }
    }

    private void initViews() {
        etCategoryName = findViewById(R.id.etCategoryName);
        etCategoryDescription = findViewById(R.id.etCategoryDescription);
        ivCategoryPreview = findViewById(R.id.ivCategoryPreview);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        tvDialogTitle = findViewById(R.id.tvDialogTitle);
    }

    private void setupListeners() {
        btnSelectImage.setOnClickListener(v -> checkPermissions());
        btnTakePhoto.setOnClickListener(v -> openCamera());

        btnSave.setOnClickListener(v -> saveCategory());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadCategoryData() {
        if (currentCategory != null) {
            tvDialogTitle.setText("Sửa Danh mục");
            etCategoryName.setText(currentCategory.getCategory_Name());
            etCategoryDescription.setText("");


            try {
                String imagePath = currentCategory.getCategory_Image();
                if (imagePath != null && !imagePath.isEmpty()) {
                    File imageFile = new File(imagePath);
                    if (imageFile.exists()) {

                        Glide.with(this).load(imageFile).into(ivCategoryPreview);
                    } else if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {

                        Glide.with(this).load(imagePath).into(ivCategoryPreview);
                    } else {

                        try {
                            Glide.with(this).load(imagePath).into(ivCategoryPreview);
                        } catch (Exception e) {

                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            tvDialogTitle.setText("Thêm Danh mục");
        }
    }

    public static String[] permissions() {
        String[] p;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            p = storge_permissions_33;
        } else {
            p = storge_permissions;
        }
        return p;
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            openGallery();
        } else {
            requestPermissions(permissions(), MY_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MY_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        mActivityResultLauncher.launch(Intent.createChooser(intent, "Select Picture"));
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, REQUEST_CODE_CAMERA);
    }

    private ActivityResultLauncher<Intent> mActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    Log.e(TAG, "onActivityResult");
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data == null) {
                            return;
                        }
                        Uri uri = data.getData();
                        mUri = uri;
                        try {

                            Glide.with(EditCategoryActivity.this)
                                    .load(uri)
                                    .into(ivCategoryPreview);

                            try {
                                selectedImage = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                            } catch (Exception e) {

                                e.printStackTrace();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(EditCategoryActivity.this, "Không thể load ảnh", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CODE_CAMERA && data != null) {
                Bundle extras = data.getExtras();
                if (extras != null) {
                    selectedImage = (Bitmap) extras.get("data");
                    if (selectedImage != null) {
                        ivCategoryPreview.setImageBitmap(selectedImage);
                    }
                }
            }
        }
    }

    private String saveImageToStorage(Bitmap bitmap) {
        try {
            File categoriesDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "categories");
            if (!categoriesDir.exists()) {
                categoriesDir.mkdirs();
            }

            String filename = "category_" + System.currentTimeMillis() + ".jpg";
            File imageFile = new File(categoriesDir, filename);

            FileOutputStream out = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();

            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private String copyImageFromUri(Uri uri) {
        try {
            File categoriesDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "categories");
            if (!categoriesDir.exists()) {
                categoriesDir.mkdirs();
            }

            String filename = "category_" + System.currentTimeMillis() + ".jpg";
            File destFile = new File(categoriesDir, filename);

            InputStream in = getContentResolver().openInputStream(uri);
            if (in == null)
                return null;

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

    private void saveCategory() {
        String name = etCategoryName.getText().toString().trim();
        String description = etCategoryDescription.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etCategoryName.setError("Tên danh mục không được để trống");
            return;
        }

        String imagePath = "";

        if (selectedImage != null) {
            if (mUri != null) {
                imagePath = copyImageFromUri(mUri);
                if (imagePath == null) {
                    imagePath = saveImageToStorage(selectedImage);
                }
            } else {
                imagePath = saveImageToStorage(selectedImage);
            }

            if (imagePath == null || imagePath.isEmpty()) {
                Toast.makeText(this, "Lưu ảnh thất bại", Toast.LENGTH_SHORT).show();
                return;
            }
        } else if (currentCategory != null && currentCategory.getCategory_Image() != null
                && !currentCategory.getCategory_Image().isEmpty()) {
            String existingPath = currentCategory.getCategory_Image();
            if (existingPath != null && !existingPath.isEmpty() && new File(existingPath).exists()) {
                imagePath = existingPath;
            } else if (existingPath != null
                    && (existingPath.startsWith("http://") || existingPath.startsWith("https://"))) {
                imagePath = existingPath;
            }
        }

        boolean success;
        if (currentCategory != null) {
            success = databaseHelper.updateCategory(currentCategory.getId(), name, imagePath);
        } else {
            success = databaseHelper.addCategory(name, imagePath);
        }

        if (success) {
            Toast.makeText(this, "Lưu danh mục thành công", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Lưu danh mục thất bại", Toast.LENGTH_SHORT).show();
        }
    }
}
