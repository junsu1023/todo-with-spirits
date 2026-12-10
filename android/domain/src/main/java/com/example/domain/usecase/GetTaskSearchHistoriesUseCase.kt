package com.example.domain.usecase

import com.example.domain.model.TaskSearchHistory
import com.example.domain.repository.TaskSearchRepository
import javax.inject.Inject

class GetTaskSearchHistoriesUseCase @Inject constructor(
    private val taskSearchRepository: TaskSearchRepository
) {
    suspend operator fun invoke(): Result<List<TaskSearchHistory>> = taskSearchRepository.getSearchHistories()
}
