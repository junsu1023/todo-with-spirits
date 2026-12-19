package com.example.data.datasource

import com.example.data.api.SpiritApi
import com.example.data.network.apiCall
import com.example.data.network.apiCallOptional
import com.example.data.network.apiCallUnit
import com.example.data.request.ChangeCurrentSpiritRequest
import com.example.data.request.RenameSpiritRequest
import com.example.data.request.SpiritImportantRequest
import com.example.data.request.SpiritMeetSelectRequest
import com.example.data.request.WardrobeEquipmentRequest
import com.example.data.request.WardrobeFavoriteRequest
import com.example.data.response.CurrencyResponse
import com.example.data.response.MeetSpiritResponse
import com.example.data.response.SelectSpiritCandidateResponse
import com.example.data.response.ShopItemResponse
import com.example.data.response.ShopPurchaseResponse
import com.example.data.response.SpiritCollectionResponse
import com.example.data.response.SpiritResponse
import com.example.data.response.WardrobeResponse
import javax.inject.Inject

class SpiritRemoteDataSource @Inject constructor(
    private val spiritApi: SpiritApi
) {
    suspend fun getSpiritCollection(): Result<List<SpiritCollectionResponse>> =
        apiCall { spiritApi.getSpiritCollection() }

    suspend fun getCurrentSpirit(): Result<SpiritResponse> = apiCall { spiritApi.getCurrentSpirit() }

    suspend fun changeCurrentSpirit(spiritId: Long): Result<Unit> =
        apiCallUnit { spiritApi.changeCurrentSpirit(ChangeCurrentSpiritRequest(spiritId)) }

    suspend fun renameSpirit(spiritId: Long, spiritName: String): Result<Unit> =
        apiCallUnit { spiritApi.renameSpirit(spiritId, RenameSpiritRequest(spiritName)) }

    suspend fun setSpiritImportant(spiritId: Long, isImportant: Boolean): Result<Unit> =
        apiCallUnit { spiritApi.setSpiritImportant(spiritId, SpiritImportantRequest(isImportant)) }

    suspend fun meetSpirit(): Result<MeetSpiritResponse> = apiCall { spiritApi.meetSpirit() }

    suspend fun getPendingMeet(): Result<MeetSpiritResponse?> = apiCallOptional { spiritApi.getPendingMeet() }

    suspend fun selectMeetCandidate(meetId: Long, slot: Int): Result<SelectSpiritCandidateResponse> =
        apiCall { spiritApi.selectMeetCandidate(meetId, SpiritMeetSelectRequest(slot)) }

    suspend fun getShopItems(category: String?): Result<List<ShopItemResponse>> =
        apiCall { spiritApi.getShopItems(category) }

    suspend fun purchaseShopItem(itemId: Long): Result<ShopPurchaseResponse> =
        apiCall { spiritApi.purchaseShopItem(itemId) }

    // spiritId가 null이면 대표 정령의 옷장
    suspend fun getWardrobe(spiritId: Long?): Result<WardrobeResponse> =
        apiCall { if (spiritId == null) spiritApi.getRepresentativeWardrobe() else spiritApi.getWardrobe(spiritId) }

    suspend fun saveWardrobeEquipment(spiritId: Long, request: WardrobeEquipmentRequest): Result<WardrobeResponse> =
        apiCall { spiritApi.saveWardrobeEquipment(spiritId, request) }

    suspend fun setWardrobeFavorite(itemId: Long, isFavorite: Boolean): Result<Unit> =
        apiCallUnit { spiritApi.setWardrobeFavorite(itemId, WardrobeFavoriteRequest(isFavorite)) }

    suspend fun getCurrencyHistory(): Result<CurrencyResponse> = apiCall { spiritApi.getCurrencyHistory() }
}
