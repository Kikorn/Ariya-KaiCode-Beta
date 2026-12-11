package com.example.ariya

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object GuestFileManager {

    private const val TARGET_RELATIVE_PATH = "com.garena.msdk/guest100067.dat"
    private const val BACKUP_FILE_NAME = "guest_backup.dat"
    private const val GAME_PACKAGE_NAME = "com.dts.freefireth"
    private const val SHOP_URL = "https://ariyax.shop"

    /**
     * ตรวจสอบรูปแบบข้อมูล Guest ID ของ Free Fire
     * - ต้องเป็นตัวเลขล้วน ความยาว 8 - 12 หลัก (รองรับการตัดช่องว่างหัว-ท้าย)
     *   หรือรูปแบบ JSON / key-value ที่มีข้อมูล guest id ถูกต้อง
     */
    fun isValidGuestData(rawInput: String): Boolean {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return false

        // กรณีใส่เป็นเลข Guest ID ล้วน (เช่น 1234567890)
        if (trimmed.matches(Regex("^\\d{8,12}$"))) {
            return true
        }

        // กรณีใส่เป็นข้อมูลไฟล์ guest100067.dat (เช่น JSON หรือข้อความที่มี guest_account_info / uid / open_id)
        val hasGuestKey = trimmed.contains("guest", ignoreCase = true) ||
            trimmed.contains("uid", ignoreCase = true) ||
            trimmed.contains("open_id", ignoreCase = true) ||
            trimmed.contains("account", ignoreCase = true)
        val hasDigits = Regex("\\d{8,12}").containsMatchIn(trimmed)
        if (hasGuestKey && hasDigits) {
            return true
        }

        return false
    }

    fun hasStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            true
        }
    }

    fun openStoragePermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    /**
     * ตรวจสอบรูปแบบ Guest ID และเขียนลงไฟล์ guest100067.dat
     * @return true เมื่อรูปแบบถูกต้องและเขียนไฟล์สำเร็จ, false เมื่อไม่ถูกต้องหรือไม่สำเร็จ
     */
    suspend fun applyGuestCode(context: Context, rawInput: String): Boolean {
        val cleaned = rawInput.trim()
        if (!isValidGuestData(cleaned)) {
            return false
        }

        if (!hasStoragePermission()) {
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    "กรุณาเปิดสิทธิ์ All Files Access ก่อนลงโค้ด",
                    Toast.LENGTH_LONG
                ).show()
                openStoragePermissionSettings(context)
            }
            return false
        }

        val appContext = context.applicationContext
        return withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                val baseDir = Environment.getExternalStorageDirectory()
                val targetFile = File(baseDir, TARGET_RELATIVE_PATH)

                // สำรองไฟล์เดิมก่อนเขียนทับ
                if (targetFile.exists() && targetFile.isFile) {
                    val backupFile = File(appContext.filesDir, BACKUP_FILE_NAME)
                    targetFile.copyTo(backupFile, overwrite = true)
                }

                targetFile.parentFile?.let { parent ->
                    if (!parent.exists() && !parent.mkdirs()) {
                        return@withContext false
                    }
                }

                targetFile.writeText(cleaned, Charsets.UTF_8)
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    fun openGame(context: Context) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(GAME_PACKAGE_NAME)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } else {
            Toast.makeText(context, "ไม่พบตัวเกม Free Fire ในเครื่อง", Toast.LENGTH_SHORT).show()
        }
    }

    fun openShop(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SHOP_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "ไม่สามารถเปิดเบราว์เซอร์ได้", Toast.LENGTH_SHORT).show()
        }
    }
}
