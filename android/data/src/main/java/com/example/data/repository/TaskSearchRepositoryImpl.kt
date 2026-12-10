package com.example.data.repository

import com.example.data.datasource.TaskRemoteDataSource
import com.example.data.mapper.toDomain
import com.example.domain.model.TaskSearchDirection
import com.example.domain.model.TaskSearchHistory
import com.example.domain.model.TaskSearchPage
import com.example.domain.repository.TaskSearchRepository
import java.time.LocalDate
import javax.inject.Inject

class TaskSearchRepositoryImpl @Inject constructor(
    private val taskRemoteDataSource: TaskRemoteDataSource
) : TaskSearchRepository {
    override suspend fun searchTasks(
        keyword: String,
        direction: TaskSearchDirection?,
        from: LocalDate?,
        cursor: String?,
        size: Int?
    ): Result<TaskSearchPage> =
        taskRemoteDataSource.searchTasks(keyword, direction?.name, from?.toString(), cursor, size)
            .mapCatching { it.toDomain() }

    override suspend fun getSearchHistories(): Result<List<TaskSearchHistory>> =
        taskRemoteDataSource.getSearchHistories().mapCatching { items -> items.map { it.toDomain() } }

    override suspend fun deleteSearchHistories(historyIds: List<Long>): Result<List<TaskSearchHistory>> =
        taskRemoteDataSource.deleteSearchHistories(historyIds).mapCatching { items -> items.map { it.toDomain() } }
}
