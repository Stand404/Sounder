package com.stand.sounder

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import java.io.File
import android.os.Environment
import android.provider.MediaStore

object BeepManager {
    private const val FILE_NAME = "beep.mp3"
    private const val APP_NAME = "发声APP" // 替换为你的应用名称

    /**
     * 获取公共音乐目录下的文件路径（/Music/Sounder/beep.mp3）
     */
    fun getPublicBeepFile(context: Context): File {
        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        val appDir = File(musicDir, APP_NAME) // /Music/Sounder/
        if (!appDir.exists()) {
            appDir.mkdirs() // 如果目录不存在，则创建
        }
        return File(appDir, FILE_NAME) // /Music/Sounder/beep.mp3
    }

    /**
     * 将用户选择的音频文件（Uri）复制到公共音乐目录
     */
    fun replaceBeep(context: Context, uri: Uri) {
        context.contentResolver.openInputStream(uri)?.use { ins ->
            getPublicBeepFile(context).outputStream().use { outs ->
                ins.copyTo(outs)
            }
        }
    }

    fun saveAudioWithMediaStore(context: Context, uri: Uri) {
        val contentValues = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, "beep.mp3")
            put(MediaStore.Audio.Media.MIME_TYPE, "audio/mp3")
            put(MediaStore.Audio.Media.RELATIVE_PATH, "Music/$APP_NAME")
        }

        val resolver = context.contentResolver
        val audioUri = resolver.insert(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )

        audioUri?.let { destUri ->
            resolver.openOutputStream(destUri)?.use { outs ->
                resolver.openInputStream(uri)?.use { ins ->
                    ins.copyTo(outs)
                }
            }
        }
    }
}