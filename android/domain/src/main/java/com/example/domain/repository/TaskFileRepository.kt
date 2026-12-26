package com.example.domain.repository

import com.example.domain.model.BackupTask

// 기기 파일(저장소 접근 프레임워크 Uri 문자열)에 일정을 쓰고 읽는다.
interface TaskFileRepository {
    // 동기화로 다시 불러올 수 있는 백업 파일(JSON)
    suspend fun writeBackup(uri: String, tasks: List<BackupTask>): Result<Unit>

    suspend fun readBackup(uri: String): Result<List<BackupTask>>

    // 표 계산 프로그램에서 열어 보는 내보내기 파일(CSV)
    suspend fun writeCsv(uri: String, tasks: List<BackupTask>): Result<Unit>
}
