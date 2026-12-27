package com.example.todowithspirits.util

import com.example.domain.usecase.GetCurrentSpiritUseCase
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/*
홈에 들어가자마자 정령이 보이도록 대표 정령과 그 이미지를 미리 받아 둔다.
홈으로 가기 직전 화면(스플래시, 첫 정령 선택)이 로딩 중에 호출한다.
네트워크가 느려도 이전 화면에 묶여 있지 않게 시간을 제한하고, 못 받으면 홈에서 다시 받는다.
*/
class RepresentativeSpiritPreloader @Inject constructor(
    private val getCurrentSpiritUseCase: GetCurrentSpiritUseCase,
    private val representativeSpiritCache: RepresentativeSpiritCache,
    private val spiritImagePrefetcher: SpiritImagePrefetcher
) {
    suspend fun preload() {
        withTimeoutOrNull(PreloadTimeout) {
            val spirit = getCurrentSpiritUseCase().getOrNull() ?: return@withTimeoutOrNull
            representativeSpiritCache.put(spirit)
            spirit.imageUrl?.let { spiritImagePrefetcher.prefetch(it) }
        }
    }

    private companion object {
        val PreloadTimeout = 5.seconds
    }
}
