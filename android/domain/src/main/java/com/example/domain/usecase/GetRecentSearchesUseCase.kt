package com.example.domain.usecase

import com.example.domain.repository.RecentSearchRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class GetRecentSearchesUseCase @Inject constructor(
    private val recentSearchRepository: RecentSearchRepository
) {
    operator fun invoke(): StateFlow<List<String>> = recentSearchRepository.recentSearches
}
