package com.stand.sounder

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.stand.sounder.ui.theme.SounderTheme
import android.os.Process
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import kotlin.system.exitProcess
import android.content.Intent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {
    private lateinit var pickAudio: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        pickAudio = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
                uri?.let {
                    val name = queryDisplayName(it)
                    BeepManager.saveAudioWithMediaStore(this, uri)
                    Toast.makeText(this, name, Toast.LENGTH_SHORT).show()
                    exitApp()
                }
            }

        pickAudio.launch("audio/*")


        setContent {
            SounderTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 8.dp
                        ) {
                            FooterSection()
                        }
                    }
                ) { innerPadding ->  innerPadding
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding) // 应用 Scaffold 的 padding
                            .wrapContentSize(Alignment.Center) // 让内容居中
                    ) {
                        Button(
                            onClick = { pickAudio.launch("audio/*") }
                        ) {
                            Text(text = "选择音频")
                        }
                    }
                }
            }
        }
    }

    private fun queryDisplayName(uri: Uri): String {
        return contentResolver.query(uri, null, null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    .takeIf { it >= 0 }?.let { c.getString(it) } ?: "未知文件名"
            } else "未知文件名"
        } ?: "未知文件名"
    }

    fun exitApp() {
        // 1. 清除所有 Activity
        finishAffinity() // 关闭所有 Activity
        // 2. 杀掉进程（更彻底的方式）
        Process.killProcess(android.os.Process.myPid())
        // 3. 强制退出 JVM（保险）
        exitProcess(0)
    }

    @Composable
    fun FooterSection() {
        val context = LocalContext.current
        val colorScheme = MaterialTheme.colorScheme

        // 添加底部内边距（避免被手势导航栏遮挡）
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp), // 关键调整：增加底部间距
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 1. 可点击链接（减少上下间距）
            TextButton(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        "https://space.bilibili.com/382365750".toUri()
                    )
                    context.startActivity(intent)
                },
                interactionSource = remember { MutableInteractionSource() },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "bilibili@Stand",
                    color = colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDecoration = TextDecoration.Underline
                    )
                )
            }

            // 2. 版权信息（缩小字体间距）
            Text(
                text = "挑战给100个人免费开发软件 | 第四期作品\nCopyright © 2025 Stand",
                color = colorScheme.onSurface.copy(alpha = 0.6f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp // 调整行高（避免两行文字间距过大）
            )
        }
    }
}