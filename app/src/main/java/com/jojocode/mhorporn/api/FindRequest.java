package com.jojocode.mhorporn.api;

/** ค้นหาคิวของวันนี้ด้วยเลขบัตรประชาชน + เบอร์โทรที่ใช้ตอนจอง */
public class FindRequest {
    public final String idCardNumber;
    public final String phoneNumber;

    public FindRequest(String idCardNumber, String phoneNumber) {
        this.idCardNumber = idCardNumber;
        this.phoneNumber = phoneNumber;
    }
}
