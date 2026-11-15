package com.jojocode.mhorporn.notify;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.jojocode.mhorporn.StatusActivity;
import com.jojocode.mhorporn.api.ApiClient;
import com.jojocode.mhorporn.api.DeviceRequest;
import com.jojocode.mhorporn.data.BookingStore;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * รับแจ้งเตือนจาก Firebase Cloud Messaging
 * - แอปปิดอยู่/ปิดจอ: ระบบ Android แสดงแจ้งเตือนให้เอง (ผ่านช่อง queue_alerts)
 * - แอปเปิดอยู่: Android ไม่แสดงให้ จึงต้องแสดงเองที่ onMessageReceived
 */
public class QueueMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        RemoteMessage.Notification n = message.getNotification();
        if (n != null) {
            NotificationHelper.show(this, n.getTitle(), n.getBody());
        }
        StatusActivity.refreshIfVisible(); // อัปเดตหน้าสถานะทันทีถ้าเปิดอยู่
    }

    /** Firebase ออกรหัสเครื่องใหม่ -> แจ้งเซิร์ฟเวอร์ ไม่งั้นแจ้งเตือนจะส่งไปที่รหัสเก่า */
    @SuppressWarnings("deprecation") // คู่กับ getToken() ดูหมายเหตุใน MainActivity.withFcmToken
    @Override
    public void onNewToken(@NonNull String fcmToken) {
        String queueToken = BookingStore.getToken(this);
        if (queueToken == null) {
            return; // ยังไม่ได้จองคิว รหัสเครื่องจะถูกส่งไปตอนจอง
        }
        ApiClient.get().registerDevice(queueToken, new DeviceRequest(fcmToken)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                // ส่งไม่สำเร็จ เปิดหน้าสถานะครั้งหน้าจะส่งซ้ำให้อัตโนมัติ
            }
        });
    }
}
