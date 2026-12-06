package com.example.domain.usecase

import com.example.domain.repository.RecentSearchRepository
import javax.inject.Inject

// 맨 앞에 추가하고, 같은 검색어는 한 번만, 최대 MAX_RECENT_SEARCHES개까지 남긴다.
class AddRecentSearchUseCase @Inject constructor(
    private val recentSearchRepository: RecentSearchRepository
) {
    operator fun invoke(query: String) {
        val current = recentSearchRepository.recentSearches.value
        recentSearchRepository.save((listOf(query) + current.filterNot { it == query }).take(MAX_RECENT_SEARCHES))
    }
}

private const val MAX_RECENT_SEARCHES = 10
