package com.example.data.datasource

import com.example.data.api.TaskApi
import com.example.data.network.apiCall
import com.example.data.network.apiCallUnit
import com.example.data.request.CreateTodoRequest
import com.example.data.request.DeleteTaskRequest
import com.example.data.request.PostponeTaskRequest
import com.example.data.response.DeleteTaskResponse
import com.example.data.response.TaskCalendarResponse
import com.example.data.response.TaskCompletionResponse
import com.example.data.response.TaskDetailResponse
import com.example.data.response.TaskSearchHistoryResponse
import com.example.data.response.TaskSearchResponse
import javax.inject.Inject

class TaskRemoteDataSource @Inject constructor(
    private val taskApi: TaskApi
) {
    suspend fun getTask(taskId: Long): Result<TaskDetailResponse> = apiCall { taskApi.getTask(taskId) }

    suspend fun getTaskCalendar(from: String?, to: String?): Result<TaskCalendarResponse> =
        apiCall { taskApi.getTaskCalendar(from, to) }

    suspend fun createTodo(request: CreateTodoRequest): Result<TaskDetailResponse> =
        apiCall { taskApi.createTodo(request) }

    suspend fun completeTask(taskId: Long, date: String): Result<TaskCompletionResponse> =
        apiCall { taskApi.completeTask(taskId, date) }

    suspend fun cancelTaskCompletion(taskId: Long, date: String): Result<Unit> =
        apiCallUnit { taskApi.cancelTaskCompletion(taskId, date) }

    suspend fun deleteTasks(request: DeleteTaskRequest): Result<DeleteTaskResponse> =
        apiCall { taskApi.deleteTasks(request) }

    suspend fun updateTodo(taskId: Long, request: CreateTodoRequest): Result<TaskDetailResponse> =
        apiCall { taskApi.updateTodo(taskId, request) }

    suspend fun postponeTask(taskId: Long, request: PostponeTaskRequest): Result<Unit> =
        apiCallUnit { taskApi.postponeTask(taskId, request) }

    suspend fun searchTasks(
        keyword: String,
        direction: String?,
        from: String?,
        cursor: String?,
        size: Int?
    ): Result<TaskSearchResponse> =
        apiCall { taskApi.searchTasks(keyword, direction, from, cursor, size) }

    suspend fun getSearchHistories(): Result<List<TaskSearchHistoryResponse>> = apiCall { taskApi.getSearchHistories() }

    suspend fun deleteSearchHistories(historyIds: List<Long>): Result<List<TaskSearchHistoryResponse>> =
        apiCall { taskApi.deleteSearchHistories(historyIds) }
}
