package com.example.domain.usecase

import com.example.domain.model.TaskSearchHistory
import com.example.domain.repository.TaskSearchRepository
import javax.inject.Inject

class DeleteTaskSearchHistoriesUseCase @Inject constructor(
    private val taskSearchRepository: TaskSearchRepository
) {
    suspend operator fun invoke(historyIds: List<Long>): Result<List<TaskSearchHistory>> = taskSearchRepository.deleteSearchHistories(historyIds)
}
