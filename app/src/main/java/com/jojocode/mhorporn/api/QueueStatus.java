package com.jojocode.mhorporn.api;

/** สถานะคิวที่เซิร์ฟเวอร์ส่งกลับมา (ชื่อตัวแปรตรงกับ JSON) */
public class QueueStatus {

    // ขั้นตอนของคิว
    public static final int STEP_CANCELLED = 0;
    public static final int STEP_BOOKED = 1;      // จองแล้ว ยังไม่มาถึงโรงพยาบาล
    public static final int STEP_TRIAGE = 2;      // รอซักประวัติ
    public static final int STEP_DOCTOR = 3;      // รอพบแพทย์
    public static final int STEP_EXAM_ROOM = 4;   // ถูกเรียกเข้าห้องตรวจ
    public static final int STEP_DONE = 5;        // ตรวจเสร็จ

    public String token;
    public String queueNumber;
    public int step;
    public String statusText;
    public int queuesAhead;
    public int alertThreshold;
    public boolean near;
    public boolean called;
    public boolean canCancel;
    public String advice;

    public boolean isWaiting() {
        return step >= STEP_BOOKED && step <= STEP_DOCTOR;
    }

    public boolean isFinished() {
        return step == STEP_CANCELLED || step == STEP_DONE;
    }
}
