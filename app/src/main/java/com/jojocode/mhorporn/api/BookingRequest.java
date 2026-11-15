package com.jojocode.mhorporn.api;

/** ข้อมูลที่ส่งไปจองคิว */
public class BookingRequest {
    public final String idCardNumber;
    public final String firstName;
    public final String lastName;
    public final String phoneNumber;
    public final String symptomNote;
    public final String fcmToken; // รหัสเครื่องสำหรับรับแจ้งเตือน (อาจเป็น null ถ้าขอจาก Firebase ไม่สำเร็จ)

    public BookingRequest(String idCardNumber, String firstName, String lastName,
                          String phoneNumber, String symptomNote, String fcmToken) {
        this.idCardNumber = idCardNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.symptomNote = symptomNote;
        this.fcmToken = fcmToken;
    }
}
