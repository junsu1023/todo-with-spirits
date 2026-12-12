package com.example.todowithspirits.testutil

import com.example.domain.model.MetSpirit
import com.example.domain.model.Spirit
import com.example.domain.model.SpiritCollectionItem
import com.example.domain.model.SpiritMeet
import com.example.domain.repository.SpiritRepository

class FakeSpiritRepository(
    private val collection: List<SpiritCollectionItem> = emptyList()
) : SpiritRepository {
    // 정령 만나기 응답은 테스트마다 정한다. 호출 순서대로 하나씩 꺼내 쓴다.
    val meetResponses = ArrayDeque<Result<SpiritMeet>>()
    var selectResponse: Result<MetSpirit> = Result.failure(UnsupportedOperationException())
    val selectRequests = mutableListOf<Pair<Long, Int>>()
    var currentSpiritResponse: Result<Spirit> = Result.failure(UnsupportedOperationException())

    override suspend fun getSpiritCollection(): Result<List<SpiritCollectionItem>> = Result.success(collection)

    override suspend fun getCurrentSpirit(): Result<Spirit> = currentSpiritResponse

    override suspend fun changeCurrentSpirit(spiritId: Long): Result<Unit> = Result.success(Unit)

    override suspend fun renameSpirit(spiritId: Long, spiritName: String): Result<Unit> = Result.success(Unit)

    override suspend fun setSpiritImportant(spiritId: Long, isImportant: Boolean): Result<Unit> = Result.success(Unit)

    override suspend fun meetSpirit(): Result<SpiritMeet> =
        meetResponses.removeFirstOrNull() ?: Result.failure(UnsupportedOperationException())

    override suspend fun getPendingMeet(): Result<SpiritMeet?> = Result.success(null)

    override suspend fun selectMeetCandidate(meetId: Long, slot: Int): Result<MetSpirit> {
        selectRequests += meetId to slot
        return selectResponse
    }
}
