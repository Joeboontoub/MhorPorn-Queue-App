<h1 align="center">🤝 วิธีร่วมพัฒนา <sub>(Contributing)</sub></h1>

<p align="center">
  คู่มือนี้พาตั้งแต่ clone โปรเจกต์จนถึง merge pull request ได้โดยไม่ต้องถามใคร<br>
  <i>This guide takes you from a fresh clone to a merged pull request without having to ask anyone.</i>
</p>

<p align="center">
  <a href="README.md"><b>← README</b></a>
  &nbsp;·&nbsp;
  <a href="SECURITY.md"><b>🔒 SECURITY.md</b></a>
  &nbsp;·&nbsp;
  <a href="AGENTS.md"><b>🤖 AGENTS.md</b></a>
  &nbsp;·&nbsp;
  <a href="#english">English ↓</a>
</p>

> ⚠️ ไฟล์นี้มีสองภาษาในไฟล์เดียว **แก้ส่วนภาษาไทยต้องแก้ส่วนภาษาอังกฤษใน commit เดียวกันเสมอ** (และกลับกัน)
> This file is bilingual. **Change the Thai and English sections together, in the same commit.**

---

## 🇹🇭 ภาษาไทย

> 🛑 **ห้ามใช้ข้อมูลผู้ป่วยจริง** ทั้งตอนทดสอบ ในภาพหน้าจอ issue และ PR และห้าม commit `google-services.json` หรือ keystore

### 1. ติดตั้ง

ต้องมี **Android Studio** (หรือ Android SDK), **JDK 25** (Gradle daemon ใช้), Git และ Node.js 24 (ใช้ตรวจเอกสารเท่านั้น)

```bash
git clone https://github.com/Joeboontoub/MhorPorn-Queue-App.git
cd MhorPorn-Queue-App
cp server.properties.example server.properties   # ตั้งที่อยู่เซิร์ฟเวอร์
```

1. รัน[เซิร์ฟเวอร์](https://github.com/Joeboontoub/MhorPorn-Queue-System)ไว้ที่ port 8080
2. สร้างโปรเจกต์ Firebase ของคุณเอง เพิ่มแอป Android package `com.jojocode.mhorporn` แล้ววาง `google-services.json` ไว้ใน `app/`
3. เปิดใน Android Studio แล้วกด ▶ Run

### 2. โครงสร้างโปรเจกต์

```
app/src/main/java/com/jojocode/mhorporn/
  MainActivity, StatusActivity   หน้าจองคิว และหน้าสถานะคิว
  api/                           Retrofit และ live updates (STOMP over WebSocket)
  data/BookingStore              เก็บเฉพาะรหัสคิว
  notify/                        รับ push จาก Firebase และช่องแจ้งเตือน
gradle/libs.versions.toml        เวอร์ชันของ library ทั้งหมด
scripts/                         check-bilingual.mjs ตรวจว่าเอกสารมีครบสองภาษา
```

### 3. การตัดสินใจด้านดีไซน์ (กรุณาคงไว้ หรือคุยกันก่อนเปลี่ยน)

| การตัดสินใจ | เหตุผล |
| --- | --- |
| ใช้รหัสคิว (UUID) แทนการล็อกอิน และไม่เก็บข้อมูลส่วนตัวในเครื่อง | ผู้ป่วยไม่ต้องสมัครบัญชี และมือถือหายก็ไม่เสียข้อมูล |
| ที่อยู่เซิร์ฟเวอร์อยู่ใน `server.properties` นอก git | แต่ละเครื่องและมือถือตั้งค่าต่างกัน |
| release บังคับ HTTPS, debug ใช้ HTTP ได้ | ทดสอบในวงแลนได้ แต่ของจริงต้องเข้ารหัส |
| แก้ API ต้องแก้เซิร์ฟเวอร์ด้วย | แอปและเซิร์ฟเวอร์ออกเวอร์ชันแยกกัน |
| ทุกอย่างบน GitHub มีสองภาษา (ไทยก่อน แล้วอังกฤษ) | ให้คนที่ไม่เก่งภาษาอังกฤษตามงานได้ทุกขั้น และถ้าแยกไฟล์ ฉบับแปลจะค่อย ๆ ไม่ตรงกัน |

### 4. ขั้นตอนการแก้ไข

1. **เลือกหรือเปิด issue** ใช้ template แจ้งปัญหาหรือขอฟีเจอร์ และห้ามใส่ข้อมูลผู้ป่วยจริง
2. **สร้าง branch** จาก `main` ล่าสุด: `git switch main && git pull && git switch -c fix/short-description`
3. **แก้งาน** ให้มีเรื่องเดียวต่อ PR
4. **ตรวจในเครื่อง** ด้วยคำสั่งเดียวกับที่ CI รัน แล้วลองบนมือถือหรือ emulator:
   ```bash
   node scripts/check-bilingual.mjs
   ./gradlew assembleDebug testDebugUnitTest lintDebug
   ```
5. **Commit** บรรทัดแรกใช้รูปแบบ `English / ไทย` ขึ้นต้นด้วยคำกริยา รวมไม่เกิน ~72 ตัวอักษร เช่น
   `Add queue reminder / เพิ่มเตือนคิว` ถ้ายาวเกิน ให้บรรทัดแรกเป็นอังกฤษ แล้วใส่ภาษาไทยเป็นบรรทัดแรกของเนื้อหา
   เนื้อหาอธิบายว่า*ทำไม* เป็นภาษาไทยก่อนแล้วตามด้วยอังกฤษ
6. **Push แล้วเปิด pull request** ตั้งชื่อ PR แบบเดียวกับ commit (PR จะถูก squash และชื่อ PR จะกลายเป็น commit บน `main`)
   เขียนภาษาไทยก่อน แล้วตามด้วยอังกฤษใต้เส้น `---` ใส่ `Closes #<เลข issue>`
7. **เอกสารสองภาษา** ถ้าแก้ README, CONTRIBUTING หรือ SECURITY ต้องแก้ทั้งสองภาษาใน commit เดียวกัน

### 5. รีวิวและ merge

| ตั้งค่า | ทำไม |
| --- | --- |
| `main`: ต้องผ่าน PR และ CI (`check-build`) ห้าม force push ห้ามลบ ใช้กับผู้ดูแลด้วย | โค้ดที่ build, เทสต์ หรือ lint ไม่ผ่านจะเข้า `main` ไม่ได้ |
| จำนวนคน approve ที่ต้องมี: **0** | ตอนนี้มีผู้ดูแลคนเดียว และ GitHub ไม่ให้ approve PR ของตัวเอง **เมื่อมีคนเข้าทีมเพิ่ม ให้เปลี่ยนเป็น 1** และเปิด "Require review from Code Owners" |
| merge ได้แบบ squash อย่างเดียว และลบ branch อัตโนมัติหลัง merge | `main` มีหนึ่ง commit ต่อหนึ่งเรื่อง |
| Dependabot, secret scanning และ push protection | ดู [SECURITY.md](SECURITY.md) |

---

<a id="english"></a>

## 🇬🇧 English

> 🛑 **Never use real patient data** in testing, screenshots, issues or PRs, and never commit `google-services.json`
> or a keystore.

### 1. Set up

You need **Android Studio** (or the Android SDK), **JDK 25** (for the Gradle daemon), Git and Node.js 24 (for the docs
check only).

```bash
git clone https://github.com/Joeboontoub/MhorPorn-Queue-App.git
cd MhorPorn-Queue-App
cp server.properties.example server.properties   # set the server URL
```

1. Start the [server](https://github.com/Joeboontoub/MhorPorn-Queue-System) on port 8080.
2. Create your own Firebase project, add an Android app with package `com.jojocode.mhorporn`, and put
   `google-services.json` in `app/`.
3. Open it in Android Studio and press ▶ Run.

### 2. How the project is organised

```
app/src/main/java/com/jojocode/mhorporn/
  MainActivity, StatusActivity   booking screen and status screen
  api/                           Retrofit and live updates (STOMP over WebSocket)
  data/BookingStore              keeps only the queue token
  notify/                        Firebase push and the notification channel
gradle/libs.versions.toml        every library version
scripts/                         check-bilingual.mjs keeps the docs bilingual
```

### 3. Design decisions (please keep them, or discuss first)

| Decision | Why |
| --- | --- |
| A queue token (UUID) instead of a login; nothing personal stored on the phone | Patients need no account, and a lost phone leaks nothing. |
| The server URL lives in `server.properties`, outside git | Every computer and phone is set up differently. |
| Release builds require HTTPS; debug may use HTTP | Local-network testing works, but real use is encrypted. |
| API changes need a matching server change | The app and the server are released separately. |
| Everything on GitHub is bilingual (Thai first, then English) | Teammates who are not strong in English can follow every step; separate translations drift. |

### 4. Making a change

1. **Pick or open an issue** with the bug or feature template, and leave real patient data out of it.
2. **Create a branch** from an up-to-date `main`: `git switch main && git pull && git switch -c fix/short-description`
3. **Make the change.** One topic per PR.
4. **Check locally** with the same commands CI runs, then try it on a phone or emulator:
   ```bash
   node scripts/check-bilingual.mjs
   ./gradlew assembleDebug testDebugUnitTest lintDebug
   ```
5. **Commit** with an `English / ไทย` subject, imperative, under ~72 characters, e.g.
   `Add queue reminder / เพิ่มเตือนคิว`. If both do not fit, English subject and Thai as the first body line.
   Explain _why_ in the body, in Thai and then English.
6. **Push and open a pull request.** Title it like a commit (PRs are squash-merged, so the title becomes the commit on
   `main`). Write Thai first, then English below the `---` line. Add `Closes #<issue>`.
7. **Bilingual docs.** When you change README, CONTRIBUTING or SECURITY, change both languages in the same commit.

### 5. Review and merge

| Setting | Why |
| --- | --- |
| `main`: pull request and passing CI (`check-build`) required; no force push or deletion; applies to the maintainer too | Code that fails the build, tests or lint cannot reach `main`. |
| Required approvals: **0** | There is one maintainer, and GitHub does not let you approve your own PR. **When a teammate joins, raise it to 1** and turn on "Require review from Code Owners". |
| Squash merge only; branches deleted after merge | One commit per topic on `main`. |
| Dependabot, secret scanning and push protection | See [SECURITY.md](SECURITY.md). |
