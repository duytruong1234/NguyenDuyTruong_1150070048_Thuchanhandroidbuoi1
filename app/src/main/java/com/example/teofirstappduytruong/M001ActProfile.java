package com.example.teofirstappduytruong;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.annotation.NonNull;

public class M001ActProfile extends AppCompatActivity {

    private ImageView ivProfilePicture;
    private ImageView ivCallIcon;
    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvProfilePhone;

    // Request code for runtime CALL_PHONE permission
    private static final int REQUEST_CALL_PERMISSION = 100;
    // Store phone to call after permission is granted
    private String pendingPhoneToCall = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_m001_act_profile);

        // Khởi tạo các thành phần
        ivProfilePicture = findViewById(R.id.ivProfilePicture);
        ivCallIcon = findViewById(R.id.ivCallIcon);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfilePhone = findViewById(R.id.tvProfilePhone);

        // Thiết lập thông tin profile
        tvProfileName.setText("Ali Connors");
        tvProfileEmail.setText("aliconnors@example.com");
        tvProfilePhone.setText("(650) 555-1234");

        // Xử lý sự kiện click vào icon cuộc gọi
        ivCallIcon.setOnClickListener(v -> {
            // Gọi trực tiếp mà không qua màn hình PhoneActivity
            String phone = tvProfilePhone.getText().toString().trim();
            // Chuẩn hoá: bỏ ký tự không phải số (giữ + nếu có)
            final String normalized = phone.replaceAll("[^+0-9]", "");
            if (normalized.isEmpty()) {
                Toast.makeText(M001ActProfile.this, "Số điện thoại không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }
            // Nếu đã có quyền thì gọi luôn, nếu không thì request quyền
            if (ContextCompat.checkSelfPermission(M001ActProfile.this, Manifest.permission.CALL_PHONE)
                    == PackageManager.PERMISSION_GRANTED) {
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + normalized));
                startActivity(callIntent);
            } else {
                // Lưu số tạm để gọi sau khi user cấp quyền
                pendingPhoneToCall = normalized;
                ActivityCompat.requestPermissions(M001ActProfile.this,
                        new String[]{Manifest.permission.CALL_PHONE},
                        REQUEST_CALL_PERMISSION);
            }
        });

        // Có thể thêm click cho profile picture để chuyển sang cuộc gọi
        ivProfilePicture.setOnClickListener(v -> {
            // Chuyển sang PhoneActivity
            Intent intent = new Intent(M001ActProfile.this, PhoneActivity.class);
            // truyền số điện thoại từ profile sang PhoneActivity
            String phone = tvProfilePhone.getText().toString().trim();
            intent.putExtra("phone_number", phone);
            startActivity(intent);
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (pendingPhoneToCall != null && !pendingPhoneToCall.isEmpty()) {
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(Uri.parse("tel:" + pendingPhoneToCall));
                    startActivity(callIntent);
                }
            } else {
                Toast.makeText(this, "Cần cấp quyền để gọi điện", Toast.LENGTH_SHORT).show();
            }
            // clear pending number regardless
            pendingPhoneToCall = null;
        }
    }
}
