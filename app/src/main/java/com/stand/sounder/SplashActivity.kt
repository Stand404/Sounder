package com.stand.sounder

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val file = BeepManager.getPublicBeepFile(this)
        if (!file.exists()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        else{
            // 启动前台服务播放音频
            val serviceIntent = Intent(this, BeepService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
            finish() // 关闭当前 Activity
        }
    }
}