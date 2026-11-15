package com.jojocode.mhorporn;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.messaging.FirebaseMessaging;
import com.jojocode.mhorporn.api.ApiClient;
import com.jojocode.mhorporn.api.BookingRequest;
import com.jojocode.mhorporn.api.DeviceRequest;
import com.jojocode.mhorporn.api.FindRequest;
import com.jojocode.mhorporn.api.QueueStatus;
import com.jojocode.mhorporn.data.BookingStore;

import java.util.function.Consumer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** หน้าจองคิว (หน้าแรกของแอป) ถ้าเคยจองไว้แล้วจะข้ามไปหน้าสถานะคิวทันที */
public class MainActivity extends AppCompatActivity {

    private TextInputEditText idCardInput, firstNameInput, lastNameInput, phoneInput, symptomInput;
    private MaterialButton bookButton;
    private ProgressBar progress;
    private TextView errorText;

    // Android 13+ ต้องขอสิทธิ์แสดงแจ้งเตือนจากผู้ใช้
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Toast.makeText(this, R.string.notification_denied, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (BookingStore.hasBooking(this)) {
            openStatus();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        idCardInput = findViewById(R.id.idCardInput);
        firstNameInput = findViewById(R.id.firstNameInput);
        lastNameInput = findViewById(R.id.lastNameInput);
        phoneInput = findViewById(R.id.phoneInput);
        symptomInput = findViewById(R.id.symptomInput);
        bookButton = findViewById(R.id.bookButton);
        progress = findViewById(R.id.progress);
        errorText = findViewById(R.id.errorText);

        bookButton.setOnClickListener(v -> book());
        findViewById(R.id.findButton).setOnClickListener(v -> showFindDialog());

        askNotificationPermission();
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    // ---------------- จองคิว ----------------

    private void book() {
        setLoading(true);
        // ขอรหัสเครื่องจาก Firebase ก่อน แล้วส่งไปพร้อมข้อมูลจอง เซิร์ฟเวอร์จะได้ส่งแจ้งเตือนมาที่เครื่องนี้
        withFcmToken(fcmToken -> {
            BookingRequest request = new BookingRequest(
                    text(idCardInput), text(firstNameInput), text(lastNameInput),
                    text(phoneInput), text(symptomInput), fcmToken);

            ApiClient.get().book(request).enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call<QueueStatus> call, @NonNull Response<QueueStatus> response) {
                    setLoading(false);
                    if (response.isSuccessful() && response.body() != null) {
                        BookingStore.save(MainActivity.this, response.body().token);
                        openStatus();
                    } else {
                        showError(ApiClient.errorMessage(response));
                    }
                }

                @Override
                public void onFailure(@NonNull Call<QueueStatus> call, @NonNull Throwable t) {
                    setLoading(false);
                    showError(ApiClient.NETWORK_ERROR);
                }
            });
        });
    }

    // ---------------- ค้นหาคิวเดิม (เช่น ลบแอปแล้วติดตั้งใหม่ หรือเปลี่ยนเครื่อง) ----------------

    private void showFindDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_find, null);
        TextInputEditText idInput = view.findViewById(R.id.findIdCardInput);
        TextInputEditText phone = view.findViewById(R.id.findPhoneInput);

        new AlertDialog.Builder(this)
                .setTitle(R.string.find_title)
                .setView(view)
                .setPositiveButton(R.string.find_button, (d, w) -> find(text(idInput), text(phone)))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void find(String idCard, String phone) {
        setLoading(true);
        ApiClient.get().find(new FindRequest(idCard, phone)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<QueueStatus> call, @NonNull Response<QueueStatus> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    String queueToken = response.body().token;
                    BookingStore.save(MainActivity.this, queueToken);
                    // ผูกเครื่องนี้กับคิว เพื่อรับแจ้งเตือน
                    withFcmToken(fcm -> {
                        if (fcm != null) {
                            ApiClient.get().registerDevice(queueToken, new DeviceRequest(fcm)).enqueue(ignore());
                        }
                    });
                    openStatus();
                } else if (response.code() == 404) {
                    showError(getString(R.string.find_not_found));
                } else {
                    showError(ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<QueueStatus> call, @NonNull Throwable t) {
                setLoading(false);
                showError(ApiClient.NETWORK_ERROR);
            }
        });
    }

    // ---------------- ตัวช่วย ----------------

    /**
     * ขอรหัสเครื่องจาก Firebase (ถ้าไม่สำเร็จ ส่ง null ยังจองคิวได้ แค่ไม่ได้รับแจ้งเตือน)
     * หมายเหตุ: firebase-messaging 26 ประกาศเลิกใช้ getToken() และแนะนำ register()/onRegistered()
     * แต่ getToken() ยังทำงานและทดสอบกับเครื่องจริงแล้ว จะย้ายไป API ใหม่เมื่อทดสอบพฤติกรรมครบ
     */
    @SuppressWarnings("deprecation")
    static void withFcmToken(Consumer<String> then) {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> then.accept(task.isSuccessful() ? task.getResult() : null));
    }

    static <T> Callback<T> ignore() {
        return new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
            }
        };
    }

    private void openStatus() {
        startActivity(new Intent(this, StatusActivity.class));
        finish();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        bookButton.setEnabled(!loading);
        if (loading) {
            errorText.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private static String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
