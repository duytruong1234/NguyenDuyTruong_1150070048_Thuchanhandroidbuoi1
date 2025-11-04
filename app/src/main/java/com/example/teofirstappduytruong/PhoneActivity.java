package com.example.teofirstappduytruong;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
public class PhoneActivity extends AppCompatActivity {
    private EditText etPhoneNumber;
    private static final int REQUEST_CALL_PERMISSION = 1;
    private static final int REQUEST_SMS_PERMISSION = 2;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Use a dedicated layout for the phone/calls UI
        setContentView(R.layout.activity_phone);
        // Khởi tạo các thành phần
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        // Nếu được mở bằng Intent với extra "phone_number", thì tự động điền trường số
        Intent incoming = getIntent();
        if (incoming != null && incoming.hasExtra("phone_number")) {
            String phoneFromProfile = incoming.getStringExtra("phone_number");
            if (phoneFromProfile != null && !phoneFromProfile.trim().isEmpty()) {
                // Loại bỏ ký tự không phải số (giữ + nếu có)
                String normalized = phoneFromProfile.replaceAll("[^+0-9]", "");
                etPhoneNumber.setText(normalized);
            }
        }
        // Make these local since they're only used inside onCreate
        Button btnCall = findViewById(R.id.btnCall);
        Button btnSMS = findViewById(R.id.btnSMS);
        btnCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall();
            }
        });
        btnSMS.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendSMS();
            }
        });

        // Removed auto-call-on-launch behaviour. Now PhoneActivity will only make a call
        // when the user explicitly taps the call button in this UI.

        // Nếu Intent yêu cầu auto_call (ví dụ: vừa bấm icon cuộc gọi trên Profile),
        // thì khởi tạo cuộc gọi ngay sau khi UI đã được thiết lập.
        boolean autoCall = false;
        if (incoming != null) {
            autoCall = incoming.getBooleanExtra("auto_call", false);
        }
        if (autoCall) {
            makePhoneCall();
        }
    }
    private void makePhoneCall() {
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số điện thoại!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    REQUEST_CALL_PERMISSION);
        } else {
            String dial = "tel:" + phoneNumber;
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse(dial));
            startActivity(callIntent);
        }
    }

    private void sendSMS() {
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số điện thoại!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    REQUEST_SMS_PERMISSION);
        } else {
            Intent smsIntent = new Intent(Intent.ACTION_VIEW);
            smsIntent.setData(Uri.parse("sms:" + phoneNumber));
            startActivity(smsIntent);
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CALL_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makePhoneCall();
            } else {
                Toast.makeText(this, "Cần cấp quyền để gọi điện!", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_SMS_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendSMS();
            } else {
                Toast.makeText(this, "Cần cấp quyền để gửi SMS!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}