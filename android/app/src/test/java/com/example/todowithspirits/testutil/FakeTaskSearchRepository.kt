package com.example.todowithspirits.testutil

import com.example.domain.model.TaskSearchDirection
import com.example.domain.model.TaskSearchHistory
import com.example.domain.model.TaskSearchPage
import com.example.domain.repository.TaskSearchRepository
import java.time.LocalDate

// 일정 검색 저장소 더블. cursor별로 돌려줄 페이지를 미리 넣어 두고, 받은 요청을 기록한다.
class FakeTaskSearchRepository(
    private val pages: Map<String?, TaskSearchPage> = emptyMap(),
    private val error: Throwable? = null
) : TaskSearchRepository {
    val requests = mutableListOf<Pair<String, String?>>()

    override suspend fun searchTasks(
        keyword: String,
        direction: TaskSearchDirection?,
        from: LocalDate?,
        cursor: String?,
        size: Int?
    ): Result<TaskSearchPage> {
        requests += keyword to cursor
        error?.let { return Result.failure(it) }
        return Result.success(pages[cursor] ?: TaskSearchPage(emptyList(), null, false))
    }

    override suspend fun getSearchHistories(): Result<List<TaskSearchHistory>> = Result.success(emptyList())

    override suspend fun deleteSearchHistories(historyIds: List<Long>): Result<List<TaskSearchHistory>> =
        Result.success(emptyList())
}
