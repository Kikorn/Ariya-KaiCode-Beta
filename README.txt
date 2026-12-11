Ariya KaiCode (หน้าลงโค้ด) - Kotlin + Jetpack Compose
=======================================================

เปิดโปรเจกต์
  1) แตกซิป แล้วเปิดโฟลเดอร์ AriyaKaiCode ด้วย Android Studio (ต้องใช้ JDK 17 ขึ้นไป ซึ่งมากับตัว IDE อยู่แล้ว)
  2) รอ Gradle sync แล้วกด Run
  3) ทดสอบ: พิมพ์ ARIYA-OK = ลงโค้ดสำเร็จ / พิมพ์อย่างอื่น = ลงโค้ดไม่สำเร็จ

ไฟล์สำคัญ
  app/src/main/java/com/example/ariya/RedeemScreen.kt   หน้าจอทั้ง 3 สถานะ (กรอกโค้ด / สำเร็จ / ไม่สำเร็จ)
  app/src/main/java/com/example/ariya/MainActivity.kt   จุดเรียกใช้ + ตัวอย่างต่อ API (onRedeem)
  app/src/main/res/drawable/ariya_logo.png              โลโก้ภาพนิ่ง (ตอนนี้ใช้เป็นไอคอนแอปอย่างเดียว)
  app/src/main/res/raw/ariya_logo_video.mp4             โลโก้แบบวิดีโอ (ใช้ในแอป)
  app/src/main/java/com/example/ariya/AriyaLogoVideo.kt เล่นวิดีโอโลโก้ + เอฟเฟกต์ลอยไปมา
  app/src/main/java/com/example/ariya/AriyaSplash.kt    หน้าโหลดตอนเปิดแอป (พื้นดำ + โลโก้วิดีโอกลางจอ)

ต่อ API จริง
  แก้ onRedeem ใน MainActivity.kt ให้เรียกเซิร์ฟเวอร์ของคุณ แล้วคืนค่า true (สำเร็จ) หรือ false (ไม่สำเร็จ)
  แก้ onEnterGame / onOpenShop ให้ไปหน้าที่ต้องการ

โลโก้วิดีโอ + หน้าโหลด
  - โลโก้ในหน้าแอปเป็นวิดีโอวนซ้ำ ไม่มีเสียง และลอยไปมาเบา ๆ (Modifier.ariyaFloating() ใน AriyaLogoVideo.kt)
      ปรับความแรงของการลอย: ariyaFloating(amplitude = 8.dp)   ปรับขนาดโลโก้: logoSize ใน AriyaHeader (RedeemScreen.kt)
  - หน้าโหลดตอนเปิดแอป: AriyaSplashHost ครอบอยู่ใน MainActivity.kt
      minShowMillis = ให้โลโก้ค้างกี่ ms (ค่าเริ่มต้น 2800)
      ready = ถ้ามีงานโหลดจริง ให้ส่ง false ไว้ก่อน แล้วเปลี่ยนเป็น true เมื่อเสร็จ หน้าโหลดจะหายไปเอง
  - เปลี่ยนวิดีโอ: เอาไฟล์ใหม่ (สี่เหลี่ยมจัตุรัส 1:1) ไปทับ res/raw/ariya_logo_video.mp4 ชื่อเดิม
  - ต้องมี dependency androidx.media3:media3-exoplayer (ใส่ไว้ใน app/build.gradle.kts แล้ว)
  - ไอคอนแอปบนหน้าจอโทรศัพท์ยังเป็นรูปนิ่ง (ariya_logo.png) เพราะไอคอนแอปใช้วิดีโอไม่ได้

เอฟเฟกต์แตะน้ำ (วงกลมกระจายออกเวลาแตะหน้าจอ)
  ไฟล์ WaterRipple.kt ครอบหน้าจอใน MainActivity ด้วย WaterRippleLayer { ... }
  ปรับได้: color (สี), maxRadius (ระยะที่กระจาย), durationMillis (ยิ่งมากยิ่งช้า)
  ถ้าจะเอาไปใช้ในโปรเจกต์อื่น ให้คัดลอก WaterRipple.kt ไปด้วย แล้วครอบ root ของหน้าจอ

ใช้กับโปรเจกต์ที่มีอยู่แล้ว
  - คัดลอก RedeemScreen.kt กับ ariya_logo.png ไปใส่ในโปรเจกต์ (แก้บรรทัด package ให้ตรง)
  - เพิ่ม dependency: androidx.compose.material:material-icons-extended
  - เรียก RedeemRoute(...) ครอบด้วย MaterialTheme

ปุ่มร้านค้า
  ปุ่ม "ร้านค้า" มีครบทั้ง 3 หน้า (กรอกโค้ด / สำเร็จ / ไม่สำเร็จ) กดแล้วเปิด https://ariyax.shop ในเบราว์เซอร์
  เปลี่ยนลิงก์ได้ที่ SHOP_URL ใน GuestFileManager.kt

GitHub Actions (บิลด์ APK อัตโนมัติ)
  ไฟล์: .github/workflows/build-apk.yml
  - ทำงานเมื่อ push เข้า main/master, เปิด Pull Request หรือกด Run workflow เองในแท็บ Actions
  - บิลด์ debug APK แล้วอัปโหลดเป็น artifact ชื่อ AriyaShop-debug-apk (เก็บไว้ 30 วัน)
  - ดาวน์โหลด: GitHub > แท็บ Actions > เลือกรอบที่รัน > หัวข้อ Artifacts ด้านล่าง
  - สำคัญ: โฟลเดอร์ .github ต้องอยู่ที่ "ราก" ของ repo (ระดับเดียวกับ app/ และ build.gradle.kts)
    ถ้าอัปโหลดทั้งโฟลเดอร์ AriyaKaiCode ซ้อนอีกชั้น GitHub จะไม่เห็น workflow
  - ถ้าชื่อ branch หลักไม่ใช่ main/master ให้แก้ branches: ในไฟล์ yml

หมายเหตุ
  เวอร์ชัน Gradle/Compose ในโปรเจกต์นี้เลือกชุดที่เข้ากันได้แน่นอน ถ้า Android Studio เสนออัปเกรดก็อัปได้ตามสะดวก
