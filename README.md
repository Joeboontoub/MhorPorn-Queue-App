<h1 align="center">📱 MhorPorn Queue <sub>(Android)</sub></h1>

<p align="center">
  แอปจองคิวโรงพยาบาลจากที่บ้าน พร้อมแจ้งเตือนแม้ปิดจอเมื่อใกล้ถึงคิว (Java)<br>
  <i>Book a hospital queue from home and get an alert, even with the screen off, when your turn is near (Java).</i>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8+">
  <img src="https://img.shields.io/badge/Java-11-007396?logo=openjdk" alt="Java">
  <img src="https://img.shields.io/badge/Retrofit-REST-48B983" alt="Retrofit">
  <img src="https://img.shields.io/badge/Firebase-Cloud%20Messaging-FFCA28?logo=firebase&logoColor=black" alt="FCM">
  <a href="https://github.com/Joeboontoub/MhorPorn-Queue-App/actions/workflows/ci.yml"><img src="https://github.com/Joeboontoub/MhorPorn-Queue-App/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="License: MIT"></a>
</p>

<p align="center">
  <a href="https://github.com/Joeboontoub/MhorPorn-Queue-System"><b>🏥 ระบบหลังบ้าน / Server (Spring Boot)</b></a>
  &nbsp;·&nbsp;
  <a href="CONTRIBUTING.md">🤝 Contributing</a>
  &nbsp;·&nbsp;
  <a href="SECURITY.md">🔒 Security</a>
  &nbsp;·&nbsp;
  <a href="#english">English ↓</a>
</p>

<p align="center">
  <img src="docs/app-status-called.jpg" alt="Queue status screen" width="300">
</p>

---

## 🇹🇭 ภาษาไทย

แอปฝั่งผู้ป่วยของ [ระบบคิวหมอพรออนไลน์](https://github.com/Joeboontoub/MhorPorn-Queue-System) จุดประสงค์คือ**ลดการกระจุกตัวหน้าห้องตรวจ**: ผู้ป่วยจองคิวแล้วรอที่บ้าน แอปจะเตือนเมื่อถึงเวลาเดินทาง

### ฟีเจอร์
- **จองคิวของวันนี้** และค้นหาคิวเดิมด้วยเลขบัตร + เบอร์โทร (เปลี่ยนเครื่องหรือติดตั้งแอปใหม่ได้)
- **หน้าสถานะคิว:** เลขคิว, ขั้นตอน 5 ขั้น (จองคิว → คัดกรอง → รอพบแพทย์ → ห้องตรวจ → เสร็จสิ้น), **อีกกี่คิวจะถึงห้องตรวจ** และคำแนะนำว่าควรทำอะไรต่อ
- **อัปเดตทันที:** เชื่อม WebSocket (STOMP) กับเซิร์ฟเวอร์ระหว่างเปิดหน้า มีระบบเชื่อมต่อใหม่อัตโนมัติ และเช็กสำรองเป็นรอบ
- **แจ้งเตือนแม้ปิดจอ** (Firebase Cloud Messaging) ช่องแจ้งเตือนความสำคัญสูง มีเสียง สั่น และขึ้นบนหน้าจอล็อก
  - ⏰ "อีก 5 คิวจะถึงคุณ กรุณาเดินทางมาโรงพยาบาล"
  - 🔔 "ถึงคิวของคุณแล้ว! เชิญเข้าห้องตรวจ"
- **หน้าแนะนำการตั้งค่าแบตเตอรี่** สำหรับมือถือที่ปิดแอปเบื้องหลัง (OPPO, realme, Xiaomi, vivo)

### โครงสร้างโค้ด
```
com.jojocode.mhorporn
├─ MainActivity            หน้าจองคิว + ค้นหาคิวเดิม + ขอสิทธิ์แจ้งเตือน
├─ StatusActivity          หน้าสถานะคิว
├─ MhorPornApp             สร้างช่องแจ้งเตือนตอนเปิดแอป
├─ api/
│  ├─ MhorPornApi          Retrofit interface ของ REST API
│  ├─ ApiClient            ตั้งค่า Retrofit/OkHttp และอ่านข้อความ error จากเซิร์ฟเวอร์
│  ├─ QueueLiveUpdates     รับสัญญาณ "คิวเปลี่ยน" แบบ real-time ผ่าน STOMP over WebSocket
│  └─ *Request / QueueStatus   ข้อมูลที่รับส่งกับเซิร์ฟเวอร์
├─ data/BookingStore       จำคิวที่จองไว้ (SharedPreferences)
└─ notify/
   ├─ QueueMessagingService    รับ push จาก Firebase และส่งรหัสเครื่องใหม่ให้เซิร์ฟเวอร์
   └─ NotificationHelper       ช่องแจ้งเตือนและการแสดงแจ้งเตือน
```

### วิธีรัน
1. รัน[เซิร์ฟเวอร์ Spring Boot](https://github.com/Joeboontoub/MhorPorn-Queue-System) ให้เปิดอยู่ที่ port 8080
2. สร้างโปรเจกต์ใน Firebase Console → เพิ่มแอป Android package `com.jojocode.mhorporn` → วาง `google-services.json` ไว้ในโฟลเดอร์ `app/`
3. คัดลอก `server.properties.example` เป็น `server.properties` แล้วตั้งที่อยู่เซิร์ฟเวอร์:
   - มือถือต่อสาย USB: `http://localhost:8080/` แล้วรัน `usb-connect-server.bat` (`adb reverse tcp:8080 tcp:8080`)
   - มือถือจำลอง (Emulator): `http://10.0.2.2:8080/`
4. เปิดใน Android Studio แล้วกด ▶ Run

> เวอร์ชัน release บังคับใช้ HTTPS ส่วน debug อนุญาต HTTP เพื่อทดสอบในวงแลน

### เทคโนโลยีที่ใช้
Java 11 · Android SDK (min 26 / target 37) · Material 3 · Retrofit + Gson · OkHttp WebSocket (STOMP) · Firebase Cloud Messaging · Gradle (Kotlin DSL)

### สัญญาอนุญาต
[MIT](LICENSE) ถ้าอยากร่วมพัฒนา อ่าน [CONTRIBUTING.md](CONTRIBUTING.md) และแจ้งช่องโหว่ตาม [SECURITY.md](SECURITY.md)

---

<a id="english"></a>

## 🇬🇧 English

The patient app of the [MhorPorn queue system](https://github.com/Joeboontoub/MhorPorn-Queue-System). Its goal is to **stop patients crowding in front of the exam room**: book, wait at home, and leave when the app tells you.

### Features
- **Book today's queue**; find an existing booking by ID card + phone (works after reinstalling or on a new phone)
- **Status screen:** queue number, 5-step progress, **queues ahead of the exam room**, and next-step advice
- **Instant updates** over STOMP/WebSocket while the screen is open, with auto-reconnect and a polling fallback
- **Alerts with the screen off** (Firebase Cloud Messaging) on a high-importance channel with sound, vibration and lock-screen visibility, when 5 queues remain and when called into the exam room
- **Battery settings guide** for phones that kill background apps (OPPO, realme, Xiaomi, vivo)

### Code structure
```
com.jojocode.mhorporn
├─ MainActivity            booking screen + find an existing booking + notification permission
├─ StatusActivity          queue status screen
├─ MhorPornApp             creates the notification channel at start-up
├─ api/
│  ├─ MhorPornApi          Retrofit interface of the REST API
│  ├─ ApiClient            Retrofit/OkHttp setup; reads error messages from the server
│  ├─ QueueLiveUpdates     real-time "queue changed" signals over STOMP/WebSocket
│  └─ *Request / QueueStatus   data sent to and received from the server
├─ data/BookingStore       remembers the booked queue token (SharedPreferences)
└─ notify/
   ├─ QueueMessagingService    receives Firebase push; sends a new device token to the server
   └─ NotificationHelper       notification channel and display
```

### Run
1. Start the [Spring Boot server](https://github.com/Joeboontoub/MhorPorn-Queue-System) on port 8080
2. Create a Firebase project, add an Android app with package `com.jojocode.mhorporn`, and put `google-services.json` in `app/`
3. Copy `server.properties.example` to `server.properties` and set the server URL (`http://localhost:8080/` with `adb reverse` over USB, or `http://10.0.2.2:8080/` on the emulator)
4. Open in Android Studio and press ▶ Run

Release builds require HTTPS; debug builds allow HTTP for local testing.

### Tech stack
Java 11 · Android SDK (min 26 / target 37) · Material 3 · Retrofit + Gson · OkHttp WebSocket (STOMP) · Firebase Cloud Messaging · Gradle (Kotlin DSL)

### License
[MIT](LICENSE). To contribute, read [CONTRIBUTING.md](CONTRIBUTING.md); to report a vulnerability, see [SECURITY.md](SECURITY.md).
