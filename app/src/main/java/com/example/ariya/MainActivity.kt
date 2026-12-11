package com.example.ariya

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                // หน้าโหลดตอนเปิดแอป: พื้นดำ + วิดีโอโลโก้กลางจอ (ดู AriyaSplash.kt)
                AriyaSplashHost {
                    // เฟดจอดำสนิทตอนกดปุ่ม "เข้าเกม" และ "ร้านค้า" (คลุมเหนือเอฟเฟกต์แตะน้ำ)
                    AriyaBlackFadeHost {
                        // แตะตรงไหนก็มีวงน้ำกระจายออก (ดู WaterRipple.kt)
                        WaterRippleLayer {
                            RedeemRoute(
                                // ตรวจสอบรูปแบบ Guest ID และเขียนทับไฟล์ guest100067.dat
                                onRedeem = { guestInput ->
                                    GuestFileManager.applyGuestCode(this, guestInput)
                                },
                                // กดปุ่ม "เข้าเกม" -> เปิดเกม Free Fire
                                onEnterGame = {
                                    GuestFileManager.openGame(this)
                                },
                                // กดปุ่ม "ร้านค้า" -> เปิด https://ariyax.shop
                                onOpenShop = {
                                    GuestFileManager.openShop(this)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
