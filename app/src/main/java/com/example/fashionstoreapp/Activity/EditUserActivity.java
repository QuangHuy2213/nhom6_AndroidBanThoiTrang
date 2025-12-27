package com.example.fashionstoreapp.Activity;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;

import java.util.List;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import android.os.Environment;

public class EditUserActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_GALLERY = 1001;
    private static final int REQUEST_CODE_CAMERA = 1002;
    
    private EditText etUserName, etUserEmail, etUserPhone, etUserAddress, etUserPassword, etUserRole;
    private ImageView ivAvatarPreview;
    private Button btnSelectAvatar, btnTakeAvatar, btnSave, btnCancel;
    private TextView tvDialogTitle;
    
    private DatabaseHelper databaseHelper;
    private User currentUser;
    private Bitmap selectedImage;
    private Uri imageUri;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_edit_user);
        
        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupListeners();

        currentUser = (User) getIntent().getSerializableExtra("user");
        if (currentUser != null) {
            loadUserData();
        }
    }

    private void initViews() {
        etUserName = findViewById(R.id.etUserName);
        etUserEmail = findViewById(R.id.etUserEmail);
        etUserPhone = findViewById(R.id.etUserPhone);
        etUserAddress = findViewById(R.id.etUserAddress);
        etUserPassword = findViewById(R.id.etUserPassword);
        etUserRole = findViewById(R.id.etUserRole);
        ivAvatarPreview = findViewById(R.id.ivAvatarPreview);
        btnSelectAvatar = findViewById(R.id.btnSelectAvatar);
        btnTakeAvatar = findViewById(R.id.btnTakeAvatar);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        tvDialogTitle = findViewById(R.id.tvDialogTitle);
    }

    private void setupListeners() {
        // Chọn/chụp avatar người dùng
        btnSelectAvatar.setOnClickListener(v -> openGallery());
        btnTakeAvatar.setOnClickListener(v -> openCamera());
        
        btnSave.setOnClickListener(v -> saveUser());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadUserData() {
        if (currentUser != null) {
            tvDialogTitle.setText("Sửa thông tin người dùng");
            etUserName.setText(currentUser.getUser_Name());
            etUserEmail.setText(currentUser.getEmail());
            etUserPhone.setText(currentUser.getPhone_Number());
            etUserAddress.setText(currentUser.getAddress());
            etUserRole.setText(currentUser.getRole());

            try {
                String avatarPath = currentUser.getAvatar();
                if (avatarPath != null && !avatarPath.isEmpty()) {
                    File avatarFile = new File(avatarPath);
                    if (avatarFile.exists()) {

                        com.bumptech.glide.Glide.with(this).load(avatarFile).into(ivAvatarPreview);
                    } else if (avatarPath.startsWith("http://") || avatarPath.startsWith("https://")) {
                        com.bumptech.glide.Glide.with(this).load(avatarPath).into(ivAvatarPreview);
                    } else {
                        try {
                            int avatarResId = Integer.parseInt(avatarPath);
                            ivAvatarPreview.setImageResource(avatarResId);
                        } catch (NumberFormatException e) {

                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            tvDialogTitle.setText("Thêm người dùng mới");
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_CODE_GALLERY);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, REQUEST_CODE_CAMERA);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CODE_GALLERY && data != null) {
                imageUri = data.getData();
                try {
                    // Use Glide to load image from URI (handles picker URIs safely)
                    com.bumptech.glide.Glide.with(this)
                            .load(imageUri)
                            .into(ivAvatarPreview);
                    

                    try {
                        selectedImage = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                    } catch (Exception e) {

                        e.printStackTrace();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Không thể load ảnh", Toast.LENGTH_SHORT).show();
                }
            } else if (requestCode == REQUEST_CODE_CAMERA && data != null) {
                Bundle extras = data.getExtras();
                if (extras != null) {
                    selectedImage = (Bitmap) extras.get("data");
                    if (selectedImage != null) {
                        ivAvatarPreview.setImageBitmap(selectedImage);
                    }
                }
            }
        }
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

    private void saveUser() {
        String userName = etUserName.getText().toString().trim();
        String email = etUserEmail.getText().toString().trim();
        String phone = etUserPhone.getText().toString().trim();
        String address = etUserAddress.getText().toString().trim();
        String password = etUserPassword.getText().toString().trim();
        String role = etUserRole.getText().toString().trim();

        if (TextUtils.isEmpty(userName)) {
            etUserName.setError("Tên người dùng không được để trống");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etUserEmail.setError("Email không được để trống");
            return;
        }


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
        } else if (currentUser != null && currentUser.getAvatar() != null && !currentUser.getAvatar().isEmpty()) {

            String existingPath = currentUser.getAvatar();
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

        boolean success;
        if (currentUser != null) {

            String passwordToUpdate = password.isEmpty() ? null : password;
            success = databaseHelper.updateUserWithAvatar(currentUser.getId(), userName, email, phone, address, passwordToUpdate, role, avatarPath);
        } else {

            String newPassword = password.isEmpty() ? "123456" : password;
            success = databaseHelper.addUser(userName, userName, email, phone, address, newPassword, role);

            if (success && !avatarPath.isEmpty()) {
                
                List<User> allUsers = databaseHelper.getAllUsers();
                User newUser = null;
                for (User u : allUsers) {
                    if (u.getUser_Name().equals(userName) && u.getEmail().equals(email)) {
                        newUser = u;
                        break;
                    }
                }
                if (newUser != null) {
                    databaseHelper.updateUserWithAvatar(newUser.getId(), userName, email, phone, address, null, role, avatarPath);
                }
            }
        }

        if (success) {
            Toast.makeText(this, "Lưu người dùng thành công", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Lưu người dùng thất bại", Toast.LENGTH_SHORT).show();
        }
    }
}
