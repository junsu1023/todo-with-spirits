package com.example.data.api

import com.example.data.constant.URLConstant
import com.example.data.request.ChangeCurrentSpiritRequest
import com.example.data.request.RenameSpiritRequest
import com.example.data.request.SpiritImportantRequest
import com.example.data.request.SpiritMeetSelectRequest
import com.example.data.request.WardrobeEquipmentRequest
import com.example.data.request.WardrobeFavoriteRequest
import com.example.data.response.ApiResponse
import com.example.data.response.CurrencyResponse
import com.example.data.response.MeetSpiritResponse
import com.example.data.response.SelectSpiritCandidateResponse
import com.example.data.response.ShopItemResponse
import com.example.data.response.ShopPurchaseResponse
import com.example.data.response.SpiritCollectionResponse
import com.example.data.response.SpiritResponse
import com.example.data.response.WardrobeResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// API 문서의 Spirit 구분(정령, 상점·옷장, 재화)을 한 인터페이스로 묶는다.
interface SpiritApi {
    @GET(URLConstant.SPIRIT.SPIRIT)
    suspend fun getSpiritCollection(): Response<ApiResponse<List<SpiritCollectionResponse>>>

    @GET(URLConstant.SPIRIT.SPIRIT_CURRENT)
    suspend fun getCurrentSpirit(): Response<ApiResponse<SpiritResponse>>

    @PATCH(URLConstant.SPIRIT.SPIRIT_CURRENT)
    suspend fun changeCurrentSpirit(@Body request: ChangeCurrentSpiritRequest): Response<ApiResponse<Unit?>>

    @PATCH(URLConstant.SPIRIT.SPIRIT_NAME)
    suspend fun renameSpirit(
        @Path("spiritId") spiritId: Long,
        @Body request: RenameSpiritRequest
    ): Response<ApiResponse<Unit?>>

    @PATCH(URLConstant.SPIRIT.SPIRIT_IMPORTANT)
    suspend fun setSpiritImportant(
        @Path("spiritId") spiritId: Long,
        @Body request: SpiritImportantRequest
    ): Response<ApiResponse<Unit?>>

    @POST(URLConstant.SPIRIT.SPIRIT_MEET)
    suspend fun meetSpirit(): Response<ApiResponse<MeetSpiritResponse>>

    // 선택 대기 중인 후보가 없으면 detail이 null이다.
    @GET(URLConstant.SPIRIT.SPIRIT_MEET)
    suspend fun getPendingMeet(): Response<ApiResponse<MeetSpiritResponse?>>

    @POST(URLConstant.SPIRIT.SPIRIT_MEET_SELECT)
    suspend fun selectMeetCandidate(
        @Path("meetId") meetId: Long,
        @Body request: SpiritMeetSelectRequest
    ): Response<ApiResponse<SelectSpiritCandidateResponse>>

    // category(CLOTHES | ACCESSORY | COLOR)가 null이면 전체
    @GET(URLConstant.SHOP.SHOP_ITEMS)
    suspend fun getShopItems(@Query("category") category: String?): Response<ApiResponse<List<ShopItemResponse>>>

    @POST(URLConstant.SHOP.SHOP_PURCHASE)
    suspend fun purchaseShopItem(@Path("itemId") itemId: Long): Response<ApiResponse<ShopPurchaseResponse>>

    @GET(URLConstant.WARDROBE.WARDROBE)
    suspend fun getRepresentativeWardrobe(): Response<ApiResponse<WardrobeResponse>>

    @GET(URLConstant.WARDROBE.WARDROBE_SPIRIT)
    suspend fun getWardrobe(@Path("spiritId") spiritId: Long): Response<ApiResponse<WardrobeResponse>>

    @PUT(URLConstant.WARDROBE.WARDROBE_SPIRIT)
    suspend fun saveWardrobeEquipment(
        @Path("spiritId") spiritId: Long,
        @Body request: WardrobeEquipmentRequest
    ): Response<ApiResponse<WardrobeResponse>>

    @PUT(URLConstant.WARDROBE.WARDROBE_FAVORITE)
    suspend fun setWardrobeFavorite(
        @Path("itemId") itemId: Long,
        @Body request: WardrobeFavoriteRequest
    ): Response<ApiResponse<Unit?>>

    @GET(URLConstant.CURRENCY.CURRENCY)
    suspend fun getCurrencyHistory(): Response<ApiResponse<CurrencyResponse>>
}
