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
import com.example.fashionstoreapp.Model.Category;
import com.example.fashionstoreapp.R;

import java.io.IOException;

public class EditCategoryFragment extends Fragment {
    private static final int REQUEST_CODE_GALLERY = 1001;
    private static final int REQUEST_CODE_CAMERA = 1002;
    
    private EditText etCategoryName, etCategoryDescription;
    private ImageView ivCategoryPreview;
    private Button btnSelectImage, btnTakePhoto, btnSave, btnCancel;
    private TextView tvDialogTitle;
    
    private DatabaseHelper databaseHelper;
    private Category currentCategory;
    private Bitmap selectedImage;
    
    private OnEditCategoryListener listener;

    public interface OnEditCategoryListener {
        void onCategorySaved();
        void onEditCancelled();
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnEditCategoryListener) {
            listener = (OnEditCategoryListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_edit_category, container, false);
        
        databaseHelper = new DatabaseHelper(getContext());
        initViews(view);
        setupListeners();
        
        // Get category data from arguments
        Bundle args = getArguments();
        if (args != null) {
            currentCategory = (Category) args.getSerializable("category");
            if (currentCategory != null) {
                loadCategoryData();
            }
        }
        
        return view;
    }

    private void initViews(View view) {
        etCategoryName = view.findViewById(R.id.etCategoryName);
        etCategoryDescription = view.findViewById(R.id.etCategoryDescription);
        ivCategoryPreview = view.findViewById(R.id.ivCategoryPreview);
        btnSelectImage = view.findViewById(R.id.btnSelectImage);
        btnTakePhoto = view.findViewById(R.id.btnTakePhoto);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);
        tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
    }

    private void setupListeners() {
        btnSelectImage.setOnClickListener(v -> openGallery());
        btnTakePhoto.setOnClickListener(v -> openCamera());
        
        btnSave.setOnClickListener(v -> saveCategory());
        btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditCancelled();
            }
        });
    }

    private void loadCategoryData() {
        if (currentCategory != null) {
            tvDialogTitle.setText("Sửa Danh mục");
            etCategoryName.setText(currentCategory.getCategory_Name());
            etCategoryDescription.setText(""); // Add description if needed
        } else {
            tvDialogTitle.setText("Thêm Danh mục");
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
                    ivCategoryPreview.setImageBitmap(selectedImage);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else if (requestCode == REQUEST_CODE_CAMERA && data != null) {
                selectedImage = (Bitmap) data.getExtras().get("data");
                ivCategoryPreview.setImageBitmap(selectedImage);
            }
        }
    }

    private void saveCategory() {
        String name = etCategoryName.getText().toString().trim();
        String description = etCategoryDescription.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etCategoryName.setError("Tên danh mục không được để trống");
            return;
        }

        boolean success;
        if (currentCategory != null) {
            success = databaseHelper.updateCategory(currentCategory.getId(), name, "");
        } else {
            success = databaseHelper.addCategory(name, "");
        }

        if (success) {
            Toast.makeText(getContext(), "Lưu danh mục thành công", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onCategorySaved();
            }
        } else {
            Toast.makeText(getContext(), "Lưu danh mục thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    public void setCategory(Category category) {
        this.currentCategory = category;
        if (getView() != null) {
            loadCategoryData();
        }
    }
}


