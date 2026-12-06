package com.example.domain.usecase

import com.example.domain.repository.RecentSearchRepository
import javax.inject.Inject

class RemoveRecentSearchUseCase @Inject constructor(
    private val recentSearchRepository: RecentSearchRepository
) {
    operator fun invoke(query: String) {
        recentSearchRepository.save(recentSearchRepository.recentSearches.value - query)
    }
}
