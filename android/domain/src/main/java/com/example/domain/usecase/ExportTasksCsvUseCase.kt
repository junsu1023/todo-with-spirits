package com.example.domain.usecase

import com.example.domain.model.BackupTask
import com.example.domain.repository.TaskFileRepository
import javax.inject.Inject

class ExportTasksCsvUseCase @Inject constructor(
    private val taskFileRepository: TaskFileRepository
) {
    suspend operator fun invoke(uri: String, tasks: List<BackupTask>): Result<Unit> =
        taskFileRepository.writeCsv(uri, tasks)
}
