package com.example.todowithspirits.util

import android.content.Context
import coil.imageLoader
import coil.request.ImageRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

// 정령 이미지를 화면에 그리기 전에 미리 받아 둔다. (AsyncImage가 같은 ImageLoader 캐시에서 바로 꺼내 쓴다)
interface SpiritImagePrefetcher {
    suspend fun prefetch(imageUrl: String)
}

class CoilSpiritImagePrefetcher @Inject constructor(
    @ApplicationContext private val context: Context
) : SpiritImagePrefetcher {
    // 실패해도 홈에서 다시 불러오므로 결과는 보지 않는다.
    override suspend fun prefetch(imageUrl: String) {
        context.imageLoader.execute(ImageRequest.Builder(context).data(imageUrl).build())
    }
}
