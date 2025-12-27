package com.example.fashionstoreapp.Activity;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;
import com.example.fashionstoreapp.Somethings.ObjectSharedPreferences;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


public class EditProfileActivity extends AppCompatActivity {

    ImageView ivAvatar, ivBack;
    EditText etFullName, etEmail, etPhoneNumber, etAddress;
    Button btnUpdate, btnSelectImage, btnTakePhoto;
    TextView tvError;
    ProgressDialog progressDialog;
    User user;
    private DatabaseHelper databaseHelper;
    private Bitmap selectedImage;
    private Uri imageUri;
    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        databaseHelper = new DatabaseHelper(this);
        AnhXa();
        LoadData();
        ivBackClick();
        setupImagePickers();
        btnUpdateClick();
    }

    private void AnhXa() {
        ivAvatar = findViewById(R.id.ivAvatar);
        ivBack = findViewById(R.id.ivBack);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etAddress = findViewById(R.id.etAddress);
        btnUpdate = findViewById(R.id.btnUpdate);
        tvError = findViewById(R.id.tvError);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
    }
    
    private void setupImagePickers() {
        if (btnSelectImage != null) {
            btnSelectImage.setOnClickListener(v -> checkGalleryPermission());
        }
        if (btnTakePhoto != null) {
            btnTakePhoto.setOnClickListener(v -> checkCameraPermission());
        }
        ivAvatar.setOnClickListener(v -> checkGalleryPermission());
    }
    
    private void checkGalleryPermission() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, PERMISSION_REQUEST_CODE);
        }
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CODE);
        }
    }

    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    imageUri = result.getData().getData();
                    try {

                        Glide.with(this)
                                .load(imageUri)
                                .into(ivAvatar);
                        

                        try {
                            selectedImage = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Không thể load ảnh", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        selectedImage = (Bitmap) extras.get("data");
                        if (selectedImage != null) {
                            ivAvatar.setImageBitmap(selectedImage);
                        }
                    }
                }
            });

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(intent);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (permissions[0].equals(Manifest.permission.CAMERA)) {
                openCamera();
            } else {
                openGallery();
            }
        }
    }

    private void LoadData() {
        user = ObjectSharedPreferences.getSavedObjectFromPreference(this, "User", "MODE_PRIVATE", User.class);

        etFullName.setText(user.getUser_Name());
        etEmail.setText(user.getEmail());
        if (user.getPhone_Number() != null) etPhoneNumber.setText(user.getPhone_Number());
        if (user.getAddress() != null) etAddress.setText(user.getAddress());

        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            try {
                File avatarFile = new File(user.getAvatar());
                if (avatarFile.exists()) {

                    Glide.with(this).load(avatarFile).into(ivAvatar);
                } else if (user.getAvatar().startsWith("http://") || user.getAvatar().startsWith("https://")) {

                    Glide.with(this).load(user.getAvatar()).into(ivAvatar);
                } else {
                    try {
                        int avatarResId = Integer.parseInt(user.getAvatar());
                        Glide.with(this).load(avatarResId).into(ivAvatar);
                    } catch (NumberFormatException e) {
                        ivAvatar.setImageResource(android.R.drawable.ic_menu_camera);
                    }
                }
            } catch (Exception e) {
                ivAvatar.setImageResource(android.R.drawable.ic_menu_camera);
            }
        } else {
            ivAvatar.setImageResource(android.R.drawable.ic_menu_camera);
        }
    }

    private void ivBackClick() {
        ivBack.setOnClickListener(v -> finish());
    }

    private void btnUpdateClick() {
        btnUpdate.setOnClickListener(v -> {
            if (etFullName.getText().toString().isEmpty()) {
                tvError.setText("Please enter your name!");
                return;
            }
            if (etEmail.getText().toString().isEmpty()) {
                tvError.setText("Please enter your email!");
                return;
            }
            if (etPhoneNumber.getText().toString().isEmpty()) {
                tvError.setText("Please enter your phone number!");
                return;
            }
            if (etAddress.getText().toString().isEmpty()) {
                tvError.setText("Please enter your address!");
                return;
            }

            progressDialog = new ProgressDialog(EditProfileActivity.this);
            progressDialog.setMessage("Loading...");
            progressDialog.setTitle("Update Profile");
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            progressDialog.show();
            progressDialog.setCancelable(false);


            String avatarPath = "";
            
            if (selectedImage != null) {

                if (imageUri != null) {

                    avatarPath = copyImageFromUri(imageUri);
                    if (avatarPath == null) {

                        avatarPath = saveImageToStorage(selectedImage);
                    }
                } else {

                    avatarPath = saveImageToStorage(selectedImage);
                }
                
                if (avatarPath == null || avatarPath.isEmpty()) {
                    Toast.makeText(this, "Lưu ảnh thất bại", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {

                String existingPath = user.getAvatar();
                if (existingPath != null && !existingPath.isEmpty()) {
                    File avatarFile = new File(existingPath);
                    if (avatarFile.exists()) {
                        avatarPath = existingPath;
                    } else if (existingPath.startsWith("http://") || existingPath.startsWith("https://")) {
                        avatarPath = existingPath;
                    } else {

                        avatarPath = existingPath;
                    }
                }
            }
            
            boolean ok = databaseHelper.updateUserProfile(
                    user.getId(),
                    etFullName.getText().toString(),
                    etEmail.getText().toString(),
                    etPhoneNumber.getText().toString(),
                    etAddress.getText().toString(),
                    avatarPath
            );
            progressDialog.dismiss();

            if (ok) {
                User refreshed = databaseHelper.getUserById(user.getId());
                ObjectSharedPreferences.saveObjectToSharedPreference(this, "User", "MODE_PRIVATE", refreshed);
                setResult(RESULT_OK);
                finish();
            }
        });
    }
    
    private String saveImageToStorage(Bitmap bitmap) {
        try {
            File avatarsDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "avatars");
            if (!avatarsDir.exists()) {
                avatarsDir.mkdirs();
            }

            String filename = "avatar_" + System.currentTimeMillis() + ".jpg";
            File imageFile = new File(avatarsDir, filename);
            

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

            File avatarsDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "avatars");
            if (!avatarsDir.exists()) {
                avatarsDir.mkdirs();
            }

            String filename = "avatar_" + System.currentTimeMillis() + ".jpg";
            File destFile = new File(avatarsDir, filename);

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

}
