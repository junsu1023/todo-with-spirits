package com.example.data.repository

import com.example.data.datasource.TaskFileLocalDataSource
import com.example.data.file.TaskBackupJson
import com.example.data.file.TaskCsv
import com.example.domain.model.BackupTask
import com.example.domain.repository.TaskFileRepository

class TaskFileRepositoryImpl(
    private val taskFileLocalDataSource: TaskFileLocalDataSource
) : TaskFileRepository {
    override suspend fun writeBackup(uri: String, tasks: List<BackupTask>): Result<Unit> =
        taskFileLocalDataSource.writeText(uri, TaskBackupJson.encode(tasks))

    override suspend fun readBackup(uri: String): Result<List<BackupTask>> =
        taskFileLocalDataSource.readText(uri).mapCatching { TaskBackupJson.decode(it) }

    override suspend fun writeCsv(uri: String, tasks: List<BackupTask>): Result<Unit> =
        taskFileLocalDataSource.writeText(uri, TaskCsv.encode(tasks))
}
