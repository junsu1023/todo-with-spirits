package com.example.domain.repository

import com.example.domain.model.TaskSearchDirection
import com.example.domain.model.TaskSearchHistory
import com.example.domain.model.TaskSearchPage
import java.time.LocalDate

interface TaskSearchRepository {
    // 검색하면 서버가 최근 검색어에 자동 저장한다. cursor가 있으면 direction, from은 무시된다.
    suspend fun searchTasks(
        keyword: String,
        direction: TaskSearchDirection? = null,
        from: LocalDate? = null,
        cursor: String? = null,
        size: Int? = null
    ): Result<TaskSearchPage>

    suspend fun getSearchHistories(): Result<List<TaskSearchHistory>>

    // 삭제 후 남은 최근 검색어 목록을 돌려준다.
    suspend fun deleteSearchHistories(historyIds: List<Long>): Result<List<TaskSearchHistory>>
}
