package com.example.domain.usecase

import com.example.domain.model.TaskSearchDirection
import com.example.domain.model.TaskSearchPage
import com.example.domain.repository.TaskSearchRepository
import java.time.LocalDate
import javax.inject.Inject

class SearchTasksUseCase @Inject constructor(
    private val taskSearchRepository: TaskSearchRepository
) {
    suspend operator fun invoke(
        keyword: String,
        direction: TaskSearchDirection? = null,
        from: LocalDate? = null,
        cursor: String? = null,
        size: Int? = null
    ): Result<TaskSearchPage> = taskSearchRepository.searchTasks(keyword.trim(), direction, from, cursor, size)
}
