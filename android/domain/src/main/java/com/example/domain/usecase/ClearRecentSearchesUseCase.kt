package com.example.domain.usecase

import com.example.domain.repository.RecentSearchRepository
import javax.inject.Inject

class ClearRecentSearchesUseCase @Inject constructor(
    private val recentSearchRepository: RecentSearchRepository
) {
    operator fun invoke() {
        recentSearchRepository.save(emptyList())
    }
}
