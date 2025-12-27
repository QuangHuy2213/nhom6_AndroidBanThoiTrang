package com.example.fashionstoreapp.Fragment;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;

import java.io.IOException;

public class EditUserFragment extends Fragment {
    private static final int REQUEST_CODE_GALLERY = 1001;
    private static final int REQUEST_CODE_CAMERA = 1002;
    
    private EditText etUserName, etUserEmail, etUserPhone, etUserAddress, etUserRole;
    private ImageView ivAvatarPreview;
    private Button btnSelectAvatar, btnTakeAvatar, btnSave, btnCancel;
    private TextView tvDialogTitle;
    
    private DatabaseHelper databaseHelper;
    private User currentUser;
    private Bitmap selectedImage;
    
    private OnEditUserListener listener;

    public interface OnEditUserListener {
        void onUserSaved();
        void onEditCancelled();
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnEditUserListener) {
            listener = (OnEditUserListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_edit_user, container, false);
        
        databaseHelper = new DatabaseHelper(getContext());
        initViews(view);
        setupListeners();
        
        // Get user data from arguments
        Bundle args = getArguments();
        if (args != null) {
            currentUser = (User) args.getSerializable("user");
            if (currentUser != null) {
                loadUserData();
            }
        }
        
        return view;
    }

    private void initViews(View view) {
        etUserName = view.findViewById(R.id.etUserName);
        etUserEmail = view.findViewById(R.id.etUserEmail);
        etUserPhone = view.findViewById(R.id.etUserPhone);
        etUserAddress = view.findViewById(R.id.etUserAddress);
        etUserRole = view.findViewById(R.id.etUserRole);
        ivAvatarPreview = view.findViewById(R.id.ivAvatarPreview);
        btnSelectAvatar = view.findViewById(R.id.btnSelectAvatar);
        btnTakeAvatar = view.findViewById(R.id.btnTakeAvatar);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);
        tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
    }

    private void setupListeners() {
        btnSelectAvatar.setOnClickListener(v -> openGallery());
        btnTakeAvatar.setOnClickListener(v -> openCamera());
        
        btnSave.setOnClickListener(v -> saveUser());
        btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditCancelled();
            }
        });
    }

    private void loadUserData() {
        if (currentUser != null) {
            tvDialogTitle.setText("Sửa thông tin người dùng");
            etUserName.setText(currentUser.getUser_Name());
            etUserEmail.setText(currentUser.getEmail());
            etUserPhone.setText(currentUser.getPhone_Number());
            etUserAddress.setText(currentUser.getAddress());
            etUserRole.setText(currentUser.getRole());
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
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CODE_GALLERY && data != null) {
                Uri imageUri = data.getData();
                try {
                    selectedImage = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), imageUri);
                    ivAvatarPreview.setImageBitmap(selectedImage);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else if (requestCode == REQUEST_CODE_CAMERA && data != null) {
                selectedImage = (Bitmap) data.getExtras().get("data");
                ivAvatarPreview.setImageBitmap(selectedImage);
            }
        }
    }

    private void saveUser() {
        String userName = etUserName.getText().toString().trim();
        String email = etUserEmail.getText().toString().trim();
        String phone = etUserPhone.getText().toString().trim();
        String address = etUserAddress.getText().toString().trim();
        String role = etUserRole.getText().toString().trim();

        if (TextUtils.isEmpty(userName)) {
            etUserName.setError("Tên người dùng không được để trống");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etUserEmail.setError("Email không được để trống");
            return;
        }

        boolean success;
        if (currentUser != null) {
            success = databaseHelper.updateUser(currentUser.getId(), userName, email, phone, address, "", role);
        } else {
            success = databaseHelper.addUser(userName, userName, email, phone, address, "123456", role);
        }

        if (success) {
            Toast.makeText(getContext(), "Lưu người dùng thành công", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onUserSaved();
            }
        } else {
            Toast.makeText(getContext(), "Lưu người dùng thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    public void setUser(User user) {
        this.currentUser = user;
        if (getView() != null) {
            loadUserData();
        }
    }
}


