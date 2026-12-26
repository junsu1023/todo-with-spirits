package com.example.todowithspirits.testutil

import com.example.domain.model.BackupTask
import com.example.domain.repository.TaskFileRepository

// 파일 대신 Uri별로 메모리에 담아 둔다.
class FakeTaskFileRepository : TaskFileRepository {
    val backups = mutableMapOf<String, List<BackupTask>>()
    val csvFiles = mutableMapOf<String, List<BackupTask>>()
    var readResult: Result<List<BackupTask>>? = null
    var writeResult: Result<Unit> = Result.success(Unit)

    override suspend fun writeBackup(uri: String, tasks: List<BackupTask>): Result<Unit> =
        writeResult.onSuccess { backups[uri] = tasks }

    override suspend fun readBackup(uri: String): Result<List<BackupTask>> =
        readResult ?: backups[uri]?.let { Result.success(it) } ?: Result.failure(IllegalStateException("no file"))

    override suspend fun writeCsv(uri: String, tasks: List<BackupTask>): Result<Unit> =
        writeResult.onSuccess { csvFiles[uri] = tasks }
}
