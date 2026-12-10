package com.example.domain.repository

import com.example.domain.model.MetSpirit
import com.example.domain.model.Spirit
import com.example.domain.model.SpiritCollectionItem
import com.example.domain.model.SpiritMeet

interface SpiritRepository {
    suspend fun getSpiritCollection(): Result<List<SpiritCollectionItem>>

    suspend fun getCurrentSpirit(): Result<Spirit>

    suspend fun changeCurrentSpirit(spiritId: Long): Result<Unit>

    suspend fun renameSpirit(spiritId: Long, spiritName: String): Result<Unit>

    suspend fun setSpiritImportant(spiritId: Long, isImportant: Boolean): Result<Unit>

    // 재화를 소비해 새 정령 후보(알)를 받는다. 이미 선택 대기 중인 후보가 있으면 재화 소비 없이 그 후보를 돌려준다.
    suspend fun meetSpirit(): Result<SpiritMeet>

    // 선택 대기 중인 후보. 없으면 null이다.
    suspend fun getPendingMeet(): Result<SpiritMeet?>

    suspend fun selectMeetCandidate(meetId: Long, slot: Int): Result<MetSpirit>
}
