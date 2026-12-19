
package com.example.data.constant

object URLConstant {
    const val API = "api"

    object HEALTH {
        private const val ACTUATOR = "actuator"
        const val HEALTH = "$ACTUATOR/health"
    }

    object TASK {
        private const val TASK = "$API/task"
        // 일정 목록 조회(GET, from/to 필수)·생성(POST)·삭제(DELETE)가 같은 경로를 쓴다.
        const val TASK_LIST = TASK
        const val TASK_DETAIL = "$TASK/{taskId}"
        const val TASK_COMPLETE = "$TASK/{taskId}/complete"
        const val TASK_DELETE = TASK
        const val TASK_POSTPONE = "$TASK/{taskId}/postpone"
        const val TASK_SEARCH = "$TASK/search"
        // 최근 검색어 조회(GET)·삭제(DELETE)가 같은 경로를 쓴다.
        const val TASK_SEARCH_HISTORIES = "$TASK_SEARCH/histories"
    }

    object LOGIN {
        private const val AUTH = "$API/auth"
        const val LOGIN = "$AUTH/login"
        const val LOGOUT = "$AUTH/logout"
        const val SIGNUP = "$AUTH/signup"
        const val REISSUE = "$AUTH/reissue"
        const val SOCIAL_LOGIN = "$AUTH/social/login"
        const val CHECK_EMAIL = "$AUTH/check-email"
        const val PASSWORD_RESET = "$AUTH/password-reset"
        const val PASSWORD_RESET_SEND = "$PASSWORD_RESET/send"
        const val PASSWORD_RESET_VERIFY = "$PASSWORD_RESET/verify"
    }

    object USER {
        private const val USER = "$API/user"
        const val USER_ME = "$USER/me"
        const val USER_SUBSCRIPTION = "$USER_ME/subscription"
        const val EMAIL_VERIFY_RESEND = "$USER_ME/email/verify/send" // 로그인 상태에서 재발송
        const val EMAIL_VERIFY_SEND = "$USER/email/verify/send" // 비로그인 상태(회원가입 전)에서 발송
        const val EMAIL_VERIFY = "$USER/email/verify" // 이메일 인증코드 검증 (미인증유저 -> 인증유저)
        const val PASSWORD = "$USER_ME/password"
        const val WITHDRAWAL = "$USER_ME/withdrawal"
    }

    object NOTIFICATION {
        const val NOTIFICATION = "$API/notification"
        const val NOTIFICATION_READ = "$NOTIFICATION/{alarmId}/read"
        const val NOTIFICATION_READ_ALL = "$NOTIFICATION/read"
    }

    object SETTING {
        private const val SETTING = "$API/setting"
        const val SETTING_DISPLAY = "$SETTING/display"
        const val SETTING_NOTIFICATION = "$SETTING/notification"
    }

    object SPIRIT {
        const val SPIRIT = "$API/spirits"
        const val SPIRIT_CURRENT = "$SPIRIT/current"
        const val SPIRIT_NAME = "$SPIRIT/{spiritId}/name"
        const val SPIRIT_IMPORTANT = "$SPIRIT/{spiritId}/important"
        // 새 정령 후보 받기(POST)·조회(GET)가 같은 경로를 쓴다.
        const val SPIRIT_MEET = "$SPIRIT/meet"
        const val SPIRIT_MEET_SELECT = "$SPIRIT_MEET/{meetId}/select"
    }

    object SHOP {
        private const val SHOP = "$API/shop"
        const val SHOP_ITEMS = "$SHOP/items"
        const val SHOP_PURCHASE = "$SHOP_ITEMS/{itemId}/purchase"
    }

    object WARDROBE {
        // 대표 정령의 옷장 조회(GET)
        const val WARDROBE = "$API/wardrobe"
        // 옷장 조회(GET)·착용 상태 저장(PUT)이 같은 경로를 쓴다.
        const val WARDROBE_SPIRIT = "$WARDROBE/{spiritId}"
        const val WARDROBE_FAVORITE = "$WARDROBE/items/{itemId}/favorite"
    }

    object CURRENCY {
        const val CURRENCY = "$API/currency"
    }

    object SUPPORT {
        private const val SUPPORT = "$API/support"
        const val NOTICES = "$SUPPORT/notices"
        const val NOTICE_DETAIL = "$NOTICES/{noticeId}"
        const val GUIDES = "$SUPPORT/guides"
        const val GUIDE_DETAIL = "$GUIDES/{guideId}"
        const val FAQS = "$SUPPORT/faqs"
        const val POLICIES = "$SUPPORT/policies"
        const val POLICY_DETAIL = "$POLICIES/{type}"
    }
}