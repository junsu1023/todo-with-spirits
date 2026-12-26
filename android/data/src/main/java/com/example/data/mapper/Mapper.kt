package com.example.data.mapper

import com.example.data.request.CreateTodoRequest
import com.example.data.response.CurrencyResponse
import com.example.data.response.CurrencyTransactionResponse
import com.example.data.request.WardrobeEquipmentRequest
import com.example.data.response.DisplaySettingResponse
import com.example.data.response.EmailAvailabilityResponse
import com.example.data.response.EquippedItemResponse
import com.example.data.response.EquippedItemsResponse
import com.example.data.response.FaqResponse
import com.example.data.response.GuideResponse
import com.example.data.response.GuideSummaryResponse
import com.example.data.response.LoginResponse
import com.example.data.response.MeetSpiritResponse
import com.example.data.response.NoticePageResponse
import com.example.data.response.NoticeResponse
import com.example.data.response.NoticeSummaryResponse
import com.example.data.response.NotificationItemResponse
import com.example.data.response.NotificationPageResponse
import com.example.data.response.NotificationSettingResponse
import com.example.data.response.PolicyResponse
import com.example.data.response.PolicySummaryResponse
import com.example.data.response.PolicyVersionResponse
import com.example.data.response.SelectSpiritCandidateResponse
import com.example.data.response.ShopItemResponse
import com.example.data.response.ShopPurchaseResponse
import com.example.data.response.SignUpResponse
import com.example.data.response.SocialLoginResponse
import com.example.data.response.SpiritCollectionResponse
import com.example.data.response.SpiritEggResponse
import com.example.data.response.SpiritEggSpeciesResponse
import com.example.data.response.SpiritResponse
import com.example.data.response.SubscriptionResponse
import com.example.data.response.TaskCalendarResponse
import com.example.data.response.TaskCompletionResponse
import com.example.data.response.TaskDetailResponse
import com.example.data.response.TaskListItemResponse
import com.example.data.response.TaskSearchHistoryResponse
import com.example.data.response.TaskSearchItemResponse
import com.example.data.response.TaskSearchResponse
import com.example.data.response.UserProfileResponse
import com.example.data.response.WardrobeEquipmentResponse
import com.example.data.response.WardrobeItemResponse
import com.example.data.response.WardrobeResponse
import com.example.data.response.WithdrawalInfoResponse
import com.example.domain.model.AlarmOption
import com.example.domain.model.AppLanguage
import com.example.domain.model.CurrencyHistory
import com.example.domain.model.CurrencyReason
import com.example.domain.model.CurrencyTransaction
import com.example.domain.model.DecorationCategory
import com.example.domain.model.EquippedItem
import com.example.domain.model.EquippedItems
import com.example.domain.model.DisplaySetting
import com.example.domain.model.EmailAvailability
import com.example.domain.model.Faq
import com.example.domain.model.Guide
import com.example.domain.model.GuideSummary
import com.example.domain.model.LoginSession
import com.example.domain.model.LoginType
import com.example.domain.model.MetSpirit
import com.example.domain.model.NewTodo
import com.example.domain.model.RepeatOption
import com.example.domain.model.Notice
import com.example.domain.model.NoticePage
import com.example.domain.model.NoticeSummary
import com.example.domain.model.NotificationCategory
import com.example.domain.model.NotificationItem
import com.example.domain.model.NotificationPage
import com.example.domain.model.NotificationSetting
import com.example.domain.model.PlanType
import com.example.domain.model.Policy
import com.example.domain.model.PolicySummary
import com.example.domain.model.PolicyVersion
import com.example.domain.model.PolicyVersionStatus
import com.example.domain.model.ShopItem
import com.example.domain.model.ShopPurchase
import com.example.domain.model.SignUpResult
import com.example.domain.model.SocialLoginSession
import com.example.domain.model.SocialProvider
import com.example.domain.model.Spirit
import com.example.domain.model.SpiritCollectionItem
import com.example.domain.model.SpiritEgg
import com.example.domain.model.SpiritEggSpecies
import com.example.domain.model.SpiritMeet
import com.example.domain.model.SpiritTrait
import com.example.domain.model.Subscription
import com.example.domain.model.Task
import com.example.domain.model.TaskCalendar
import com.example.domain.model.TaskCompletionReward
import com.example.domain.model.TaskSearchHistory
import com.example.domain.model.TaskSearchItem
import com.example.domain.model.TaskSearchPage
import com.example.domain.model.TaskSummary
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import com.example.domain.model.Wardrobe
import com.example.domain.model.WardrobeEquipment
import com.example.domain.model.WardrobeItem
import com.example.domain.model.WithdrawalInfo
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime

fun LoginResponse.toDomain(): LoginSession = LoginSession(
    userId = userId,
    email = email,
    nickname = nickname,
    accessToken = accessToken,
    refreshToken = refreshToken,
    tokenType = tokenType
)

fun SignUpResponse.toDomain(): SignUpResult = SignUpResult(
    email = email,
    nickname = nickname,
    userId = userId
)

fun SocialLoginResponse.toDomain(): SocialLoginSession = SocialLoginSession(
    userId = userId,
    email = email,
    nickname = nickname,
    accessToken = accessToken,
    refreshToken = refreshToken,
    tokenType = tokenType
)

fun TaskDetailResponse.toDomain(): Task = Task(
    completedAt = completedAt?.let { LocalDateTime.parse(it) },
    createdAt = createdAt?.let { LocalDateTime.parse(it) },
    endTime = endTime?.let { LocalTime.parse(it) },
    excludeHoliday = excludeHoliday ?: false,
    growthType = growthType,
    growthValue = growthValue ?: 0,
    isAllDay = isAllDay ?: false,
    isCompleted = isCompleted,
    isImportant = isImportant ?: false,
    notificationAt = notificationAt?.let { LocalDateTime.parse(it) },
    notificationMinutes = notificationMinutes,
    occurrenceDate = occurrenceDate?.let { LocalDate.parse(it) },
    repeatDaysOfMonth = repeatDaysOfMonth.orEmpty(),
    repeatDaysOfWeek = repeatDaysOfWeek.orEmpty().map { DayOfWeek.valueOf(it) },
    repeatEndDate = repeatEndDate?.let { LocalDate.parse(it) },
    repeatType = repeatType,
    startDate = startDate?.let { LocalDate.parse(it) },
    taskId = taskId,
    title = title,
    updatedAt = LocalDateTime.parse(updatedAt)
)

fun TaskCompletionResponse.toDomain(): TaskCompletionReward = TaskCompletionReward(
    currencyEarned = currencyEarned,
    balance = balance
)

fun TaskCalendarResponse.toDomain(): TaskCalendar = TaskCalendar(
    completedCount = completedCount,
    inCompleteCount = inCompleteCount,
    totalCount = totalCount,
    items = items.map { it.toDomain() }
)

fun TaskListItemResponse.toDomain(): TaskSummary = TaskSummary(
    completedAt = completedAt?.let { LocalDateTime.parse(it) },
    createdAt = LocalDateTime.parse(createdAt),
    endTime = endTime?.let { LocalTime.parse(it) },
    excludeHoliday = excludeHoliday ?: false,
    growthType = growthType,
    growthValue = growthValue,
    isAllDay = isAllDay ?: false,
    isCompleted = isCompleted,
    isImportant = isImportant,
    notificationAt = notificationAt?.let { LocalDateTime.parse(it) },
    notificationMinutes = notificationMinutes,
    occurrenceDate = LocalDate.parse(occurrenceDate),
    repeatDaysOfMonth = repeatDaysOfMonth.orEmpty(),
    repeatDaysOfWeek = repeatDaysOfWeek.orEmpty().map { DayOfWeek.valueOf(it) },
    repeatEndDate = repeatEndDate?.let { LocalDate.parse(it) },
    repeatType = repeatType,
    taskId = taskId,
    title = title,
    updatedAt = LocalDateTime.parse(updatedAt)
)

fun NewTodo.toRequest(): CreateTodoRequest {
    val isRepeating = repeatType != RepeatOption.NONE
    return CreateTodoRequest(
        title = title,
        isAllDay = isAllDay,
        endDateTime = endDateTime,
        isImportant = isImportant,
        notificationType = notificationType.toApiValue(),
        repeatType = repeatType.name.takeIf { isRepeating },
        repeatEndDate = repeatEndDate?.toString()?.takeIf { isRepeating },
        repeatDaysOfWeek = repeatDaysOfWeek.map { it.name }.takeIf { isRepeating },
        repeatDaysOfMonth = repeatDaysOfMonth.takeIf { isRepeating },
        excludeHoliday = excludeHoliday.takeIf { isRepeating }
    )
}

fun NotificationPageResponse.toDomain(): NotificationPage = NotificationPage(
    items = content.map { it.toDomain() },
    nextCursor = nextCursor,
    hasNext = hasNext
)

fun NotificationItemResponse.toDomain(): NotificationItem = NotificationItem(
    id = id,
    category = NotificationCategory.fromApiValue(category),
    content = content,
    createdAt = LocalDateTime.parse(createdAt),
    read = read
)

fun DisplaySettingResponse.toDomain(): DisplaySetting = DisplaySetting(
    darkMode = darkMode,
    ddayDisplayEnabled = ddayDisplayEnabled,
    language = AppLanguage.fromApiValue(language)
)

fun EmailAvailabilityResponse.toDomain(): EmailAvailability = EmailAvailability(
    provider = provider?.let { value -> SocialProvider.entries.find { it.name == value } },
    registered = registered
)

fun UserProfileResponse.toDomain(): UserProfile = UserProfile(
    userId = userId,
    email = email,
    emailVerificationStatus = emailVerificationStatus,
    loginType = LoginType.entries.find { it.name == loginType } ?: LoginType.LOCAL,
    nickname = nickname,
    premium = premium,
    provider = provider?.let { value -> SocialProvider.entries.find { it.name == value } },
    representativeSpiritId = representativeSpiritId,
    role = UserRole.entries.find { it.name == role } ?: UserRole.USER,
    createdAt = LocalDateTime.parse(createdAt)
)

fun SubscriptionResponse.toDomain(): Subscription = Subscription(
    planType = PlanType.fromApiValue(planType),
    startedAt = startedAt?.let { OffsetDateTime.parse(it) },
    expiresAt = expiresAt?.let { OffsetDateTime.parse(it) },
    autoRenew = autoRenew,
    premium = premium
)

fun NotificationSettingResponse.toDomain(): NotificationSetting = NotificationSetting(
    reminderEnabled = reminderEnabled,
    postponedTaskEnabled = postponedTaskEnabled,
    routineReminderEnabled = routineReminderEnabled,
    streakSaveEnabled = streakSaveEnabled,
    nightPushEnabled = nightPushEnabled
)

fun SpiritResponse.toDomain(): Spirit = Spirit(
    id = id,
    spiritName = spiritName,
    exp = exp,
    imageKey = image?.key,
    imageUrl = image?.url,
    traits = trait.orEmpty().map(SpiritTrait::fromApiValue),
    equipped = equipped?.toDomain() ?: EquippedItems()
)

fun EquippedItemsResponse.toDomain(): EquippedItems = EquippedItems(
    clothes = clothes?.toDomain(),
    accessory = accessory?.toDomain(),
    color = color?.toDomain()
)

fun EquippedItemResponse.toDomain(): EquippedItem = EquippedItem(
    id = itemId,
    name = name,
    imageKey = image?.key,
    imageUrl = image?.url
)

fun SpiritCollectionResponse.toDomain(): SpiritCollectionItem = SpiritCollectionItem(
    speciesId = speciesId,
    speciesName = speciesName,
    imageUrl = image?.url,
    isOwned = isOwned,
    spiritId = spiritId,
    spiritName = spiritName,
    affectionLevel = affectionLevel ?: 0,
    isRepresentative = isRepresentative ?: false
)

fun MeetSpiritResponse.toDomain(): SpiritMeet = SpiritMeet(
    meetId = meetId,
    candidates = candidates.map { it.toDomain() },
    balance = balance
)

fun SpiritEggResponse.toDomain(): SpiritEgg = SpiritEgg(
    slot = slot,
    eggName = eggName,
    imageUrl = image?.url,
    species = species?.toDomain()
)

fun SpiritEggSpeciesResponse.toDomain(): SpiritEggSpecies = SpiritEggSpecies(
    speciesId = speciesId,
    speciesName = speciesName,
    imageKey = image?.key,
    imageUrl = image?.url
)

fun SelectSpiritCandidateResponse.toDomain(): MetSpirit = MetSpirit(
    spiritId = spiritId,
    spiritName = spiritName,
    speciesId = speciesId,
    speciesName = speciesName,
    imageUrl = image?.url
)

fun WithdrawalInfoResponse.toDomain(): WithdrawalInfo = WithdrawalInfo(
    nickname = nickname,
    spiritId = spiritId,
    spiritName = spiritName,
    imageKey = image?.key,
    imageUrl = image?.url
)

fun TaskSearchResponse.toDomain(): TaskSearchPage = TaskSearchPage(
    items = items.map { it.toDomain() },
    nextCursor = nextCursor,
    hasNext = hasNext
)

fun TaskSearchItemResponse.toDomain(): TaskSearchItem = TaskSearchItem(
    date = LocalDate.parse(date),
    taskId = taskId,
    title = title,
    endTime = LocalTime.parse(endTime),
    isAllDay = isAllDay,
    isImportant = isImportant,
    isRepeating = isRepeating,
    isCompleted = isCompleted,
    isHoliday = isHoliday
)

fun TaskSearchHistoryResponse.toDomain(): TaskSearchHistory = TaskSearchHistory(
    historyId = historyId,
    keyword = keyword,
    searchedAt = LocalDateTime.parse(searchedAt)
)

fun NoticePageResponse.toDomain(): NoticePage = NoticePage(
    items = items.map { it.toDomain() },
    nextCursor = nextCursor,
    hasNext = hasNext
)

fun NoticeSummaryResponse.toDomain(): NoticeSummary = NoticeSummary(
    noticeId = noticeId,
    title = title,
    isPinned = isPinned,
    publishedAt = LocalDateTime.parse(publishedAt)
)

fun NoticeResponse.toDomain(): Notice = Notice(
    noticeId = noticeId,
    title = title,
    content = content,
    isPinned = isPinned,
    publishedAt = LocalDateTime.parse(publishedAt),
    updatedAt = LocalDateTime.parse(updatedAt)
)

fun GuideSummaryResponse.toDomain(): GuideSummary = GuideSummary(
    guideId = guideId,
    title = title
)

fun GuideResponse.toDomain(): Guide = Guide(
    guideId = guideId,
    title = title,
    content = content,
    updatedAt = LocalDateTime.parse(updatedAt)
)

fun FaqResponse.toDomain(): Faq = Faq(
    faqId = faqId,
    category = category,
    question = question,
    answer = answer
)

fun PolicySummaryResponse.toDomain(): PolicySummary = PolicySummary(
    type = type,
    title = title,
    version = version,
    effectiveDate = LocalDate.parse(effectiveDate)
)

fun PolicyResponse.toDomain(): Policy = Policy(
    type = type,
    title = title,
    version = version,
    effectiveDate = LocalDate.parse(effectiveDate),
    isCurrent = isCurrent,
    content = content,
    versions = versions.map { it.toDomain() }
)

// 알 수 없는 상태값은 지난 버전으로 본다.
fun PolicyVersionResponse.toDomain(): PolicyVersion = PolicyVersion(
    version = version,
    effectiveDate = LocalDate.parse(effectiveDate),
    status = PolicyVersionStatus.entries.find { it.name == status } ?: PolicyVersionStatus.PAST
)

fun ShopItemResponse.toDomain(): ShopItem = ShopItem(
    id = itemId,
    code = code,
    category = DecorationCategory.fromApiValue(category),
    name = name,
    price = price,
    imageKey = image?.key,
    imageUrl = image?.url,
    isOwned = isOwned
)

fun ShopPurchaseResponse.toDomain(): ShopPurchase = ShopPurchase(
    itemId = itemId,
    balance = balance
)

fun WardrobeResponse.toDomain(): Wardrobe = Wardrobe(
    spiritId = spiritId,
    spiritName = spiritName,
    spiritImageKey = spiritImage?.key,
    spiritImageUrl = spiritImage?.url,
    equipment = equipped?.toDomain() ?: WardrobeEquipment(),
    items = items.orEmpty().map { it.toDomain() }
)

fun WardrobeEquipmentResponse.toDomain(): WardrobeEquipment = WardrobeEquipment(
    clothesId = clothesId,
    accessoryId = accessoryId,
    colorId = colorId
)

fun WardrobeItemResponse.toDomain(): WardrobeItem = WardrobeItem(
    id = itemId,
    category = DecorationCategory.fromApiValue(category),
    name = name,
    imageKey = image?.key,
    imageUrl = image?.url,
    isFavorite = isFavorite,
    isEquipped = isEquipped
)

fun WardrobeEquipment.toRequest(): WardrobeEquipmentRequest = WardrobeEquipmentRequest(
    clothesId = clothesId,
    accessoryId = accessoryId,
    colorId = colorId
)

fun CurrencyResponse.toDomain(): CurrencyHistory = CurrencyHistory(
    balance = balance,
    transactions = transactions.map { it.toDomain() }
)

fun CurrencyTransactionResponse.toDomain(): CurrencyTransaction = CurrencyTransaction(
    id = id,
    amount = amount,
    reason = CurrencyReason.fromApiValue(reason),
    createdAt = OffsetDateTime.parse(createdAt)
)

private fun AlarmOption.toApiValue(): String = this.toString()
