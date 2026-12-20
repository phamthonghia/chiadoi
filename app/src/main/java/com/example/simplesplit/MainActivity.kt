package com.example.simplesplit

import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var selectedPackage: String = "com.termux"
    private lateinit var tvSelectedApp: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSelectedApp = findViewById(R.id.tvSelectedApp)
        val btnAccessibility = findViewById<Button>(R.id.btnAccessibility)
        val btnSplitSettingsTermux = findViewById<Button>(R.id.btnSplitSettingsTermux)
        val btnPickApp = findViewById<Button>(R.id.btnPickApp)
        val btnSplitCustom = findViewById<Button>(R.id.btnSplitCustom)

        btnAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnSplitSettingsTermux.setOnClickListener {
            launchSplitWithSettings("com.termux")
        }

        btnPickApp.setOnClickListener {
            showAppPickerDialog()
        }

        btnSplitCustom.setOnClickListener {
            launchSplitWithSettings(selectedPackage)
        }
    }

    private fun launchSplitWithSettings(secondPkg: String) {
        val service = SplitScreenService.instance
        if (service == null) {
            Toast.makeText(this, "Vui lòng bật quyền Trợ năng trước!", Toast.LENGTH_SHORT).show()
            return
        }

        val settingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(settingsIntent)

        // Đợi Cài đặt hiển thị hẳn lên màn hình (1000ms) rồi mới bật chia đôi
        Handler(Looper.getMainLooper()).postDelayed({
            service.toggleSplitScreen()

            // Đợi khung chia đôi ổn định (900ms) rồi mới mở Termux / App thứ 2
            Handler(Looper.getMainLooper()).postDelayed({
                val secondIntent = packageManager.getLaunchIntentForPackage(secondPkg)?.apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or
                        Intent.FLAG_ACTIVITY_NEW_TASK
                    )
                }
                if (secondIntent != null) {
                    startActivity(secondIntent)
                } else {
                    Toast.makeText(this, "Không tìm thấy ứng dụng: $secondPkg", Toast.LENGTH_SHORT).show()
                }
            }, 900)
        }, 1000)
    }

    private fun showAppPickerDialog() {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .sortedBy { it.loadLabel(pm).toString() }

        val appNames = apps.map { it.loadLabel(pm).toString() }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Chọn ứng dụng thứ 2")
            .setItems(appNames) { _, which ->
                val chosen = apps[which]
                selectedPackage = chosen.activityInfo.packageName
                tvSelectedApp.text = "App thứ 2: ${appNames[which]}"
            }
            .show()
    }
}
