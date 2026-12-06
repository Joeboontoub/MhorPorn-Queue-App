<!--
ชื่อ PR / PR title: "English / ไทย" เช่น "Add queue reminder / เพิ่มเตือนคิว" (ไม่เกินประมาณ 72 ตัวอักษร)
เขียนภาษาไทยก่อน แล้วเขียนเนื้อหาเดียวกันเป็นภาษาอังกฤษใต้เส้น ---
Write Thai first, then the same content in English below the --- line.
-->

## ทำอะไร

<!-- เปลี่ยนอะไร 1–2 ประโยค -->

## ทำไม

<!-- ปัญหาหรือเป้าหมาย  Closes #<เลข issue> -->

## ฝากผู้ตรวจ

<!-- จุดที่ไม่แน่ใจ, trade-off, งานที่จะทำต่อ -->

---

## What

<!-- What changes, in 1–2 sentences. -->

## Why

<!-- The problem or goal. Closes #<issue> -->

## Notes for the reviewer

<!-- Anything uncertain, trade-offs, follow-ups. -->

---

## ทดสอบอย่างไร / How I tested it

- [ ] `./gradlew assembleDebug testDebugUnitTest lintDebug` ผ่าน / passes
- [ ] `node scripts/check-bilingual.mjs` (เอกสารสองภาษา / bilingual docs)
- [ ] ลองบนมือถือจริงหรือ emulator กับเซิร์ฟเวอร์ในเครื่อง / Tried it on a phone or emulator against a local server
- [ ] แก้การเรียก API แล้วตรวจว่าเซิร์ฟเวอร์รองรับ / Changed API calls and checked the server supports them
- [ ] ไม่มีข้อมูลผู้ป่วยจริง, `google-services.json` หรือ `server.properties` ใน PR / No real patient data, `google-services.json` or `server.properties` in this PR

<!-- ภาพหน้าจอเมื่อแก้ UI (ใช้ข้อมูลทดสอบ) / Screenshots for UI changes (test data only) -->
