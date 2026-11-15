package com.jojocode.mhorporn;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.jojocode.mhorporn.api.ApiClient;
import com.jojocode.mhorporn.api.DeviceRequest;
import com.jojocode.mhorporn.api.QueueLiveUpdates;
import com.jojocode.mhorporn.api.QueueStatus;
import com.jojocode.mhorporn.data.BookingStore;
import com.jojocode.mhorporn.notify.NotificationHelper;

import java.lang.ref.WeakReference;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** หน้าสถานะคิว: เลขคิว, ขั้นตอน, อีกกี่คิว, คำแนะนำ (อัปเดตอัตโนมัติขณะเปิดหน้า) */
public class StatusActivity extends AppCompatActivity {

    // สำรองเผื่อ WebSocket หลุด (ปกติหน้าจออัปเดตทันทีผ่าน QueueLiveUpdates)
    private static final long REFRESH_MS = 30_000;

    // ให้ QueueMessagingService สั่งรีเฟรชหน้าได้ทันทีเมื่อแจ้งเตือนมาถึง
    private static WeakReference<StatusActivity> visible = new WeakReference<>(null);

    public static void refreshIfVisible() {
        StatusActivity activity = visible.get();
        if (activity != null) {
            activity.runOnUiThread(activity::refresh);
        }
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable autoRefresh = new Runnable() {
        @Override
        public void run() {
            refresh();
            handler.postDelayed(this, REFRESH_MS);
        }
    };

    // คิวเปลี่ยนเมื่อไหร่ อัปเดตทันที
    private final QueueLiveUpdates liveUpdates = new QueueLiveUpdates(new QueueLiveUpdates.Listener() {
        @Override
        public void onQueueChanged() {
            refresh();
        }

        @Override
        public void onConnectionChanged(boolean connected) {
            if (connected) {
                refresh(); // เชื่อมต่อใหม่ได้ ดึงสถานะล่าสุดเผื่อพลาดอะไรไปตอนหลุด
            }
        }
    });

    private String queueToken;
    private TextView queueNumber, statusText, aheadNumber, aheadLabel, adviceText, connectionText;
    private View aheadBox, notificationWarning;
    private TextView[] stepDots;
    private MaterialButton cancelButton, newBookingButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        queueToken = BookingStore.getToken(this);
        if (queueToken == null) {
            goToBooking();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_status);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        queueNumber = findViewById(R.id.queueNumber);
        statusText = findViewById(R.id.statusText);
        aheadBox = findViewById(R.id.aheadBox);
        aheadNumber = findViewById(R.id.aheadNumber);
        aheadLabel = findViewById(R.id.aheadLabel);
        adviceText = findViewById(R.id.adviceText);
        connectionText = findViewById(R.id.connectionText);
        notificationWarning = findViewById(R.id.notificationWarning);
        stepDots = new TextView[]{
                findViewById(R.id.step1), findViewById(R.id.step2), findViewById(R.id.step3),
                findViewById(R.id.step4), findViewById(R.id.step5)};
        cancelButton = findViewById(R.id.cancelButton);
        newBookingButton = findViewById(R.id.newBookingButton);

        cancelButton.setOnClickListener(v -> confirmCancel());
        newBookingButton.setOnClickListener(v -> {
            BookingStore.clear(this);
            goToBooking();
        });
        findViewById(R.id.reliableButton).setOnClickListener(v -> showReliabilityTips());
        findViewById(R.id.openSettingsButton).setOnClickListener(v -> openAppSettings());

        // ส่งรหัสเครื่องล่าสุดให้เซิร์ฟเวอร์ทุกครั้งที่เปิดหน้านี้ (กันกรณีรหัสเปลี่ยนตอนเน็ตหลุด)
        MainActivity.withFcmToken(fcm -> {
            if (fcm != null) {
                ApiClient.get().registerDevice(queueToken, new DeviceRequest(fcm)).enqueue(MainActivity.ignore());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        visible = new WeakReference<>(this);
        notificationWarning.setVisibility(NotificationHelper.canNotify(this) ? View.GONE : View.VISIBLE);
        handler.post(autoRefresh);
        liveUpdates.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        visible = new WeakReference<>(null);
        handler.removeCallbacks(autoRefresh);
        liveUpdates.stop(); // ปิดการเชื่อมต่อตอนออกจากหน้า (ประหยัดแบต) แจ้งเตือนยังมาทาง Firebase
    }

    // ---------------- โหลดและแสดงสถานะ ----------------

    void refresh() {
        ApiClient.get().status(queueToken).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<QueueStatus> call, @NonNull Response<QueueStatus> response) {
                if (response.isSuccessful() && response.body() != null) {
                    connectionText.setText(R.string.status_live);
                    connectionText.setTextColor(ContextCompat.getColor(StatusActivity.this, R.color.brand_green));
                    render(response.body());
                } else if (response.code() == 404) {
                    // คิวนี้ไม่มีในระบบแล้ว ให้จองใหม่
                    BookingStore.clear(StatusActivity.this);
                    goToBooking();
                }
            }

            @Override
            public void onFailure(@NonNull Call<QueueStatus> call, @NonNull Throwable t) {
                connectionText.setText(R.string.status_offline);
                connectionText.setTextColor(ContextCompat.getColor(StatusActivity.this, R.color.alert_red));
            }
        });
    }

    private void render(QueueStatus s) {
        queueNumber.setText(s.queueNumber);
        statusText.setText(s.statusText);
        statusText.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, statusColor(s))));

        aheadBox.setVisibility(s.isWaiting() ? View.VISIBLE : View.GONE);
        aheadNumber.setText(String.valueOf(s.queuesAhead));
        int aheadColor = s.near ? R.color.alert_orange : R.color.brand_green;
        aheadNumber.setTextColor(ContextCompat.getColor(this, aheadColor));
        aheadLabel.setText(s.queuesAhead == 0 ? R.string.ahead_next : R.string.ahead_label);

        adviceText.setText(s.advice);
        adviceText.setBackgroundResource(s.near || s.called ? R.drawable.bg_advice_near : R.drawable.bg_advice);

        for (int i = 0; i < stepDots.length; i++) {
            int n = i + 1;
            boolean done = s.step > n || s.step == QueueStatus.STEP_DONE;
            boolean current = s.step == n && s.step != QueueStatus.STEP_DONE;
            stepDots[i].setBackgroundResource(done ? R.drawable.bg_step_done
                    : current ? R.drawable.bg_step_current : R.drawable.bg_step_todo);
            stepDots[i].setTextColor(ContextCompat.getColor(this, current ? R.color.brand_green : R.color.white));
        }

        cancelButton.setVisibility(s.canCancel ? View.VISIBLE : View.GONE);
        newBookingButton.setVisibility(s.isFinished() ? View.VISIBLE : View.GONE);
    }

    private int statusColor(QueueStatus s) {
        switch (s.step) {
            case QueueStatus.STEP_CANCELLED: return R.color.alert_red;
            case QueueStatus.STEP_EXAM_ROOM: return R.color.brand_green;
            case QueueStatus.STEP_DONE: return R.color.done_green;
            default: return s.near ? R.color.alert_orange : R.color.waiting_gold;
        }
    }

    // ---------------- ยกเลิกคิว ----------------

    private void confirmCancel() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.cancel_title)
                .setMessage(R.string.cancel_message)
                .setPositiveButton(R.string.cancel_confirm, (d, w) -> cancelQueue())
                .setNegativeButton(R.string.cancel_keep, null)
                .show();
    }

    private void cancelQueue() {
        ApiClient.get().cancel(queueToken).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<QueueStatus> call, @NonNull Response<QueueStatus> response) {
                if (response.isSuccessful() && response.body() != null) {
                    render(response.body());
                } else {
                    showMessage(ApiClient.errorMessage(response));
                    refresh();
                }
            }

            @Override
            public void onFailure(@NonNull Call<QueueStatus> call, @NonNull Throwable t) {
                showMessage(ApiClient.NETWORK_ERROR);
            }
        });
    }

    // ---------------- ให้แจ้งเตือนทำงานแน่นอน (มือถือบางยี่ห้อปิดแอปเบื้องหลังทิ้ง) ----------------

    private void showReliabilityTips() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reliable_title)
                .setMessage(R.string.reliable_message)
                .setPositiveButton(R.string.open_settings, (d, w) -> openAppSettings())
                .setNegativeButton(android.R.string.ok, null)
                .show();
    }

    private void openAppSettings() {
        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null)));
    }

    private void showMessage(String message) {
        new AlertDialog.Builder(this).setMessage(message).setPositiveButton(android.R.string.ok, null).show();
    }

    private void goToBooking() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
