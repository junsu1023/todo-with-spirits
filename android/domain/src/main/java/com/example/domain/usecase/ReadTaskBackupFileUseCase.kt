package com.example.domain.usecase

import com.example.domain.model.BackupTask
import com.example.domain.repository.TaskFileRepository
import javax.inject.Inject

class ReadTaskBackupFileUseCase @Inject constructor(
    private val taskFileRepository: TaskFileRepository
) {
    suspend operator fun invoke(uri: String): Result<List<BackupTask>> = taskFileRepository.readBackup(uri)
}
