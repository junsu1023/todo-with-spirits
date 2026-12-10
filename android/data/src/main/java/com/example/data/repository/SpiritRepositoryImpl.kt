package com.example.data.repository

import com.example.data.datasource.SpiritRemoteDataSource
import com.example.data.mapper.toDomain
import com.example.domain.model.MetSpirit
import com.example.domain.model.Spirit
import com.example.domain.model.SpiritCollectionItem
import com.example.domain.model.SpiritMeet
import com.example.domain.repository.SpiritRepository
import javax.inject.Inject

class SpiritRepositoryImpl @Inject constructor(
    private val spiritRemoteDataSource: SpiritRemoteDataSource
) : SpiritRepository {
    override suspend fun getSpiritCollection(): Result<List<SpiritCollectionItem>> =
        spiritRemoteDataSource.getSpiritCollection().mapCatching { items -> items.map { it.toDomain() } }

    override suspend fun getCurrentSpirit(): Result<Spirit> =
        spiritRemoteDataSource.getCurrentSpirit().mapCatching { it.toDomain() }

    override suspend fun changeCurrentSpirit(spiritId: Long): Result<Unit> =
        spiritRemoteDataSource.changeCurrentSpirit(spiritId)

    override suspend fun renameSpirit(spiritId: Long, spiritName: String): Result<Unit> =
        spiritRemoteDataSource.renameSpirit(spiritId, spiritName)

    override suspend fun setSpiritImportant(spiritId: Long, isImportant: Boolean): Result<Unit> =
        spiritRemoteDataSource.setSpiritImportant(spiritId, isImportant)

    override suspend fun meetSpirit(): Result<SpiritMeet> =
        spiritRemoteDataSource.meetSpirit().mapCatching { it.toDomain() }

    override suspend fun getPendingMeet(): Result<SpiritMeet?> =
        spiritRemoteDataSource.getPendingMeet().mapCatching { it?.toDomain() }

    override suspend fun selectMeetCandidate(meetId: Long, slot: Int): Result<MetSpirit> =
        spiritRemoteDataSource.selectMeetCandidate(meetId, slot).mapCatching { it.toDomain() }
}
