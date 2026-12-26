package com.example.data.datasource

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import javax.inject.Inject
import javax.inject.Singleton

// 사용자가 파일 선택 화면(저장소 접근 프레임워크)에서 고른 파일에 글을 쓰고 읽는다.
@Singleton
class TaskFileLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun writeText(uri: String, text: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // "wt": 같은 파일을 골라 덮어쓸 때 이전 내용이 뒤에 남지 않게 비우고 쓴다.
            val stream = context.contentResolver.openOutputStream(Uri.parse(uri), "wt")
                ?: throw FileNotFoundException(uri)
            stream.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
        }
    }

    suspend fun readText(uri: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val stream = context.contentResolver.openInputStream(Uri.parse(uri))
                ?: throw FileNotFoundException(uri)
            stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
    }
}
