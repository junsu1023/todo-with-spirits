package com.example.todowithspirits.testutil

import com.example.domain.model.TaskSearchDirection
import com.example.domain.model.TaskSearchHistory
import com.example.domain.model.TaskSearchPage
import com.example.domain.repository.TaskSearchRepository
import java.time.LocalDate

// 일정 검색 저장소 더블. cursor별로 돌려줄 페이지를 미리 넣어 두고, 받은 요청을 기록한다.
// 최근 검색어는 서버처럼 메모리 목록에서 지우고 남은 목록을 돌려준다.
class FakeTaskSearchRepository(
    private val pages: Map<String?, TaskSearchPage> = emptyMap(),
    private val error: Throwable? = null,
    histories: List<TaskSearchHistory> = emptyList()
) : TaskSearchRepository {
    val requests = mutableListOf<Pair<String, String?>>()
    var histories: List<TaskSearchHistory> = histories
        private set
    val deletedIds = mutableListOf<List<Long>>()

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

    override suspend fun getSearchHistories(): Result<List<TaskSearchHistory>> = Result.success(histories)

    override suspend fun deleteSearchHistories(historyIds: List<Long>): Result<List<TaskSearchHistory>> {
        deletedIds += historyIds
        histories = histories.filterNot { it.historyId in historyIds }
        return Result.success(histories)
    }
}
