package com.jojocode.mhorporn.api;

/** ส่งรหัสเครื่องใหม่ไปให้เซิร์ฟเวอร์ (Firebase เปลี่ยนรหัสเครื่องได้เป็นครั้งคราว) */
public class DeviceRequest {
    public final String fcmToken;

    public DeviceRequest(String fcmToken) {
        this.fcmToken = fcmToken;
    }
}
