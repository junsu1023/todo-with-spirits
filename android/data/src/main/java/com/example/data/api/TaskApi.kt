package com.example.data.api

import com.example.data.constant.URLConstant
import com.example.data.request.CreateTodoRequest
import com.example.data.request.DeleteTaskRequest
import com.example.data.request.PostponeTaskRequest
import com.example.data.response.ApiResponse
import com.example.data.response.DeleteTaskResponse
import com.example.data.response.TaskCalendarResponse
import com.example.data.response.TaskCompletionResponse
import com.example.data.response.TaskDetailResponse
import com.example.data.response.TaskSearchHistoryResponse
import com.example.data.response.TaskSearchResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TaskApi {
    @GET(URLConstant.TASK.TASK_DETAIL)
    suspend fun getTask(@Path("taskId") taskId: Long): Response<ApiResponse<TaskDetailResponse>>

    @GET(URLConstant.TASK.TASK_LIST)
    suspend fun getTaskCalendar(
        @Query("from") from: String?,
        @Query("to") to: String?
    ): Response<ApiResponse<TaskCalendarResponse>>

    @POST(URLConstant.TASK.TASK_LIST)
    suspend fun createTodo(@Body request: CreateTodoRequest): Response<ApiResponse<TaskDetailResponse>>

    @POST(URLConstant.TASK.TASK_COMPLETE)
    suspend fun completeTask(
        @Path("taskId") taskId: Long,
        @Query("date") date: String
    ): Response<ApiResponse<TaskCompletionResponse>>

    @HTTP(method = "DELETE", path = URLConstant.TASK.TASK_COMPLETE)
    suspend fun cancelTaskCompletion(
        @Path("taskId") taskId: Long,
        @Query("date") date: String
    ): Response<ApiResponse<Unit?>>

    @HTTP(method = "DELETE", path = URLConstant.TASK.TASK_DELETE, hasBody = true)
    suspend fun deleteTasks(@Body request: DeleteTaskRequest): Response<ApiResponse<DeleteTaskResponse>>

    @PATCH(URLConstant.TASK.TASK_DETAIL)
    suspend fun updateTodo(
        @Path("taskId") taskId: Long,
        @Body request: CreateTodoRequest
    ): Response<ApiResponse<TaskDetailResponse>>

    @PATCH(URLConstant.TASK.TASK_POSTPONE)
    suspend fun postponeTask(
        @Path("taskId") taskId: Long,
        @Body request: PostponeTaskRequest
    ): Response<ApiResponse<Unit?>>

    @GET(URLConstant.TASK.TASK_SEARCH)
    suspend fun searchTasks(
        @Query("keyword") keyword: String,
        @Query("direction") direction: String?,
        @Query("from") from: String?,
        @Query("cursor") cursor: String?,
        @Query("size") size: Int?
    ): Response<ApiResponse<TaskSearchResponse>>

    @GET(URLConstant.TASK.TASK_SEARCH_HISTORIES)
    suspend fun getSearchHistories(): Response<ApiResponse<List<TaskSearchHistoryResponse>>>

    // 삭제 후 남은 최근 검색어 목록을 돌려준다. (historyIds=1&historyIds=2 형식)
    @DELETE(URLConstant.TASK.TASK_SEARCH_HISTORIES)
    suspend fun deleteSearchHistories(
        @Query("historyIds") historyIds: List<Long>
    ): Response<ApiResponse<List<TaskSearchHistoryResponse>>>
}
