package com.example.project_music;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.imageview.ShapeableImageView;

public class AccountFragment extends Fragment {


    private ShapeableImageView imgAccountAvatar;
    private FrameLayout layoutAvatarContainer;
    private LinearLayout layoutEditName;
    private TextView tvAccountName;

    private ActivityResultLauncher<Intent> resultLauncher;
    private SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.account_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPreferences = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        // 1. Ánh xạ View
        imgAccountAvatar = view.findViewById(R.id.imgAccountAvatar);
        layoutAvatarContainer = view.findViewById(R.id.layoutAvatarContainer);
        layoutEditName = view.findViewById(R.id.layoutEditName);
        tvAccountName = view.findViewById(R.id.tvAccountName);

        // 2. Tải dữ liệu đã lưu
        loadSavedData();

        // 3. Đăng ký chọn ảnh
        registerImagePicker();

        // 4. Sự kiện click đổi Avatar
        layoutAvatarContainer.setOnClickListener(v -> openGallery());

        // 5. Sự kiện click đổi Tên
        layoutEditName.setOnClickListener(v -> showEditNameDialog());
    }

    // --- XỬ LÝ ĐỔI TÊN ---
    private void showEditNameDialog() {
        // Tạo ô nhập liệu
        final EditText input = new EditText(getContext());
        input.setText(tvAccountName.getText().toString());
        input.setSingleLine(true);
        input.setPadding(60, 40, 60, 40); // Thêm padding cho đẹp

        // Container bọc EditText để căn lề trong Dialog
        FrameLayout container = new FrameLayout(requireContext());
        container.addView(input);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Đổi tên người dùng")
                .setMessage("Nhập tên mới của bạn:")
                .setView(container)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        tvAccountName.setText(newName);
                        saveData("user_name", newName);
                        Toast.makeText(getContext(), "Đã đổi tên!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // --- XỬ LÝ ĐỔI AVATAR ---
    private void registerImagePicker() {
        resultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            try {
                                // Xin quyền truy cập Uri lâu dài
                                requireContext().getContentResolver().takePersistableUriPermission(imageUri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (Exception e) { e.printStackTrace(); }

                            imgAccountAvatar.setImageURI(imageUri);
                            saveData("avatar_uri", imageUri.toString());
                        }
                    }
                }
        );
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        resultLauncher.launch(intent);
    }

    // --- LƯU TRỮ VÀ KHÔI PHỤC ---
    private void saveData(String key, String value) {
        sharedPreferences.edit().putString(key, value).apply();
    }

    private void loadSavedData() {
        String uriString = sharedPreferences.getString("avatar_uri", null);
        String userName = sharedPreferences.getString("user_name", "User Name");

        tvAccountName.setText(userName);
        if (uriString != null) {
            imgAccountAvatar.setImageURI(Uri.parse(uriString));
        }
    }
}