<h1 align="center">🔒 ความปลอดภัย <sub>(Security policy)</sub></h1>

<p align="center">
  <a href="README.md"><b>← README</b></a>
  &nbsp;·&nbsp;
  <a href="#english">English ↓</a>
</p>

> ⚠️ ไฟล์นี้มีสองภาษาในไฟล์เดียว **แก้ภาษาหนึ่งต้องแก้อีกภาษาใน commit เดียวกัน**
> This file is bilingual. **Change the Thai and English sections together, in the same commit.**

---

## 🇹🇭 ภาษาไทย

### แจ้งช่องโหว่

**อย่าเปิด issue สาธารณะ** ให้แจ้งแบบส่วนตัวที่
[Security → Report a vulnerability](https://github.com/Joeboontoub/MhorPorn-Queue-App/security/advisories/new)
ผู้ดูแลจะตอบกลับภายใน 7 วัน และจะเปิดเผยรายละเอียดหลังจากแก้ไขแล้วเท่านั้น

### ขอบเขต

- แอป Android ใน repo นี้ (ดูแลเฉพาะ `main` ล่าสุด) ส่วนเซิร์ฟเวอร์และ API อยู่ที่ [MhorPorn-Queue-System](https://github.com/Joeboontoub/MhorPorn-Queue-System)
- แอปส่ง**ข้อมูลผู้ป่วย** (ชื่อ เลขบัตรประชาชน เบอร์โทร อาการ) ไปที่เซิร์ฟเวอร์ และเก็บรหัสคิว (UUID) ไว้ในเครื่อง

### ไฟล์ที่ไม่อยู่ใน git

| ไฟล์ | ทำไม |
| --- | --- |
| `app/google-services.json` | ค่า Firebase ของแต่ละคน ไม่ใช่ความลับร้ายแรง แต่ไม่ควรเผยแพร่ CI ใช้ไฟล์ปลอมแทน |
| `server.properties`, `local.properties` | ที่อยู่เซิร์ฟเวอร์และ SDK ของแต่ละเครื่อง |
| keystore สำหรับเซ็นแอป (`*.jks`, `*.keystore`) | ใครได้ไปจะออกอัปเดตแอปปลอมในชื่อเราได้ |

### ข้อจำกัดที่รู้อยู่แล้ว (เวอร์ชันสาธิต)

- เวอร์ชัน debug อนุญาต HTTP เพื่อทดสอบในวงแลน ส่วนเวอร์ชัน release บังคับใช้ HTTPS
- เซิร์ฟเวอร์ยังเป็นเวอร์ชันสาธิต ดูข้อจำกัดใน [SECURITY.md ของเซิร์ฟเวอร์](https://github.com/Joeboontoub/MhorPorn-Queue-System/blob/main/SECURITY.md)

### สิ่งที่ repo นี้ทำไว้แล้ว

| มาตรการ | ป้องกันอะไร |
| --- | --- |
| ใช้รหัสคิว UUID แทนการล็อกอิน และไม่เก็บข้อมูลส่วนตัวในเครื่อง | ถ้ามือถือหาย ก็เห็นแค่สถานะคิว |
| CI ตรวจ checksum ของ `gradle-wrapper.jar` กับของทางการก่อน build | PR ที่แอบเปลี่ยน jar เป็นไฟล์อันตรายจะไม่ถูกรัน |
| Secret scanning + push protection | GitHub บล็อกการ push ที่มี token หรือ key |
| Dependabot (Gradle และ GitHub Actions) | แจ้งเตือนและเปิด PR เมื่อมีเวอร์ชันใหม่หรือมีช่องโหว่ |
| Ruleset ของ `main` | ต้องผ่าน pull request และ CI ห้าม force push และห้ามลบ branch |
| CI ใช้สิทธิ์แค่อ่าน ไม่มี secret ไม่ deploy และล็อก action ด้วย commit SHA | action ที่ถูกแก้ไขหรือถูกยึด tag จะไม่ถูกนำมารัน |

---

<a id="english"></a>

## 🇬🇧 English

### Reporting a vulnerability

**Do not open a public issue.** Report it privately at
[Security → Report a vulnerability](https://github.com/Joeboontoub/MhorPorn-Queue-App/security/advisories/new).
The maintainer replies within 7 days and discloses details only after a fix is released.

### Scope

- The Android app in this repository (latest `main` only). The server and its API live in [MhorPorn-Queue-System](https://github.com/Joeboontoub/MhorPorn-Queue-System).
- The app sends **patient data** (names, ID card numbers, phone numbers, symptoms) to the server and keeps the queue token (UUID) on the phone.

### Files kept out of git

| File | Why |
| --- | --- |
| `app/google-services.json` | Each developer's Firebase config. Not a critical secret, but it should not be published; CI uses a fake one. |
| `server.properties`, `local.properties` | Each machine's server URL and SDK path |
| Signing keystores (`*.jks`, `*.keystore`) | Anyone holding one could ship fake updates under our name |

### Known limitations (demo version)

- Debug builds allow plain HTTP for testing on a local network; release builds require HTTPS.
- The server is still a demo; see the [server's SECURITY.md](https://github.com/Joeboontoub/MhorPorn-Queue-System/blob/main/SECURITY.md).

### What this repository already does

| Measure | Protects against |
| --- | --- |
| A UUID queue token instead of a login; no personal data stored on the phone | A lost phone only shows a queue status |
| CI checks `gradle-wrapper.jar` against Gradle's official checksum before building | A pull request that swaps the jar for a malicious one is never run |
| Secret scanning + push protection | GitHub blocks pushes that contain tokens or keys |
| Dependabot (Gradle and GitHub Actions) | Alerts and opens PRs for new or vulnerable versions |
| Ruleset on `main` | Changes need a pull request and passing CI; no force pushes or deletion |
| CI with read-only permissions, no secrets, no deploys, actions pinned to commit SHAs | A modified or hijacked action tag cannot run |
