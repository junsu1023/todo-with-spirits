# API 구현 / 연동 작업 목록

Confluence API database(`7340080`)의 [Archive] 제외 항목 중 코드에 없거나 문서와 다른 API.
번호 순서대로 진행한다.

- **1단계**: `:data`(API·DTO·DataSource·Repository 구현·Hilt), `:domain`(모델·Repository 인터페이스·UseCase)만 작업한다.
- **2단계**: 사용자가 각 API를 연동할 화면을 알려주면 `:app`에 연결한다. 연동이 끝나면 "2단계" 칸에 화면을 적는다.

상태: ✅ 완료 / ⏸ 보류(사유 참고) / ⬜ 미착수

경로·필드는 Confluence 문서가 아니라 백엔드 코드(`origin/develop`의 `back/`) 기준으로 맞춘다. 문서와 다르면 백엔드를 따른다.

## 목록

| # | API | Method / Endpoint | UseCase | 1단계 | 2단계 (연동 화면) |
|---|-----|-------------------|---------|------|------------------|
| 1 | 비밀번호 찾기 메일 발송 | `POST /api/auth/password-reset/send` | `SendPasswordResetMailUseCase` | ✅ | 보류 (GUI 미완) |
| 2 | 비밀번호 찾기 인증번호 확인 | `POST /api/auth/password-reset/verify` | `VerifyPasswordResetCodeUseCase` | ✅ | 보류 (GUI 미완) |
| 3 | 비밀번호 재설정 | `POST /api/auth/password-reset` | `ResetPasswordUseCase` | ✅ | 보류 (GUI 미완) |
| 4 | 비밀번호 변경 | `PATCH /api/user/me/password` | `ChangePasswordUseCase` | ✅ | 보류 (GUI 미완) |
| 5 | 회원탈퇴 전 조회 | `GET /api/user/me/withdrawal` | `GetWithdrawalInfoUseCase` | ✅ | 탈퇴 화면 - 탈퇴 확인 시 먼저 호출, 성공하면 탈퇴(`DELETE /api/user/me`) 요청 |
| 6 | 일정 검색 | `GET /api/task/search` | `SearchTasksUseCase` | ✅ | 일정 검색 화면 (캘린더 검색 패널에서 검색하면 이 화면으로 넘어와 호출) |
| 7 | 일정 최근 검색어 조회 | `GET /api/task/search/histories` | `GetTaskSearchHistoriesUseCase` | ✅ | 캘린더 검색 패널 (열 때마다 조회) |
| 8 | 일정 최근 검색어 삭제 | `DELETE /api/task/search/histories` | `DeleteTaskSearchHistoriesUseCase` | ✅ | 캘린더 검색 패널 (개별 삭제 / 전체 삭제는 모든 id) |
| 9 | 새 정령 후보 받기 (수정) | `POST /api/spirits/meet` | `MeetSpiritUseCase` | ✅ | 보류 |
| 10 | 새 정령 후보 조회 | `GET /api/spirits/meet` | `GetPendingSpiritMeetUseCase` | ✅ | 보류 |
| 11 | 새 정령 후보 선택 | `POST /api/spirits/meet/{meetId}/select` | `SelectSpiritCandidateUseCase` | ✅ | 보류 |
| 12 | 정령 중요 설정/해제 | `PATCH /api/spirits/{spiritId}/important` | `SetSpiritImportantUseCase` | ✅ | 보류 |
| 13 | 고객지원 - 공지사항 목록 | `GET /api/support/notices` | `GetNoticesUseCase` | ✅ | 보류 |
| 14 | 고객지원 - 공지사항 상세 | `GET /api/support/notices/{noticeId}` | `GetNoticeUseCase` | ✅ | 보류 |
| 15 | 고객지원 - 이용안내 목록 | `GET /api/support/guides` | `GetGuidesUseCase` | ✅ | 보류 |
| 16 | 고객지원 - 이용안내 상세 | `GET /api/support/guides/{guideId}` | `GetGuideUseCase` | ✅ | 보류 |
| 17 | 고객지원 - QnA 조회 | `GET /api/support/faqs` | `GetFaqsUseCase` | ✅ | 보류 |
| 18 | 고객지원 - 약관 및 정책 목록 | `GET /api/support/policies` | `GetPoliciesUseCase` | ✅ | 보류 |
| 19 | 고객지원 - 약관 및 정책 상세 | `GET /api/support/policies/{type}` | `GetPolicyUseCase` | ✅ | 보류 |
| 20 | 대표 정령 변경 (경로 확인) | `PATCH /api/spirits/current` | `ChangeCurrentSpiritUseCase` (기존) | ✅ | 도감 정령 상세 카드 - `RepresentativeButton` 클릭 |
| ~~21~~ | (추가기능) 정령 상호작용 | `POST /api/spirits/current/interactions` | - | ⏸ | |
| ~~22~~ | 내 업적 목록 조회 | `GET /api/achievements` | - | ⏸ | |
| ~~23~~ | 업적 별 진행률 조회 | `GET /api/achievements/progress` | - | ⏸ | |
| ~~24~~ | 공유 카드 생성 | `POST /api/share-cards` | - | ⏸ | |
| ~~25~~ | 공유 카드 다운로드 URL 생성 | `GET /api/share-cards/download` | - | ⏸ | |
| 26 | 상점 목록 조회 | `GET /api/shop/items` | `GetShopItemsUseCase` | ✅ | 보류 (상점 화면 없음) |
| 27 | 상점 아이템 구매 | `POST /api/shop/items/{itemId}/purchase` | `PurchaseShopItemUseCase` | ✅ | 보류 (상점 화면 없음) |
| 28 | 옷장 조회 | `GET /api/wardrobe`, `GET /api/wardrobe/{spiritId}` | `GetWardrobeUseCase` | ✅ | 옷장 화면 - 진입 시 대표 정령 옷장 조회 |
| 29 | 착용 상태 저장 | `PUT /api/wardrobe/{spiritId}` | `SaveWardrobeEquipmentUseCase` | ✅ | 옷장 화면 - 확인(✓) 버튼 |
| 30 | 즐겨찾기 설정/해제 | `PUT /api/wardrobe/items/{itemId}/favorite` | `SetWardrobeFavoriteUseCase` | ✅ | 옷장 화면 - 아이템 별 |
| 31 | 대표 정령 착용 아이템 | `GET /api/spirits/current`의 `equipped` | `GetCurrentSpiritUseCase` (기존) | ✅ | 보류 (홈·옷장 미리보기에 겹쳐 그리는 방식 미정) |

## 메모

- **1** 문서의 Request Body는 `-`이지만 백엔드(`PasswordResetSendRequest`)는 `{ "email" }`을 받는다.
- **2** 문서 경로는 `/api/user/me/password-reset/verify`이지만 백엔드는 `AuthController`의 `/api/auth/password-reset/verify`다.
- **7** 문서는 `detail.items`로 감싸져 있지만 백엔드는 `detail`이 목록 그대로다.
- **8** `historyIds`는 1~50개 필수다(빈 값이면 400). 전체 삭제도 id를 모두 넘겨야 한다.
- **9** 예전 응답(정령 1마리: `id, name, variant, balance`)을 후보 알 목록(`meetId, candidates, balance`)으로 바꿨다. `MetSpirit` 모델은 후보 선택(11) 결과로 옮겼다.
- **10** 대기 중인 후보가 없으면 `detail`이 null이라 `Result.success(null)`로 돌려준다.
- **11** 문서는 `slot`을 Query Parameter로 적었지만 백엔드는 Request Body(`{ "slot" }`)로 받는다.
- **13~19** 로그인 없이 쓰는 API라 토큰 없는 Retrofit(`@NoAuth`)으로 호출한다. 약관 `type`, FAQ `category`는 서버가 문자열로 내려준다.
- **20** 문서는 `/api/spirit/current`(단수)지만 백엔드는 `/api/spirits/current`(복수), Body `{ "id" }`다. 기존 코드가 이미 같아 수정하지 않았다.
- **21~25** 백엔드에 아직 구현되지 않은 API라 제외한다.
- **대표 정령 조회** (`GET /api/spirits/current`) 응답을 백엔드 `RepresentativeSpiritResponse`(`id, spiritName, exp, image, trait`)에 맞췄다. 예전 필드(`stage`, `focusExp` 등 속성별 성장값, `imageUrl`)는 백엔드에 없어 지웠다.
- 최근 검색어는 서버(7, 8)로 바꾸고 로컬 저장(`RecentSearchRepository`, SharedPreferences)은 지웠다. 서버가 계정별로 저장하므로 로그아웃·탈퇴 때 따로 지울 필요가 없다.
- **26~31** 2026-12-18 백엔드 변경(`origin/feature/back`의 `ShopController`, `WardrobeController`)에 맞췄다. 예전 장식 API(`/api/decorations`, 구매·설치·해제)는 백엔드에서 지워져 Android에서도 지웠다. 분류는 `DecorationCategory`(CLOTHES, ACCESSORY, COLOR)이고, 앱이 모르는 값은 `UNKNOWN`으로 받아 옷장에서 뺀다.
- **29** 세 분류를 모두 보내고 null은 착용 해제다. 응답이 저장 후의 옷장이라 그대로 화면에 반영한다.
