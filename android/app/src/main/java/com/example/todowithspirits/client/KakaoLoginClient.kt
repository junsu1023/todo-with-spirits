package com.example.todowithspirits.client

import android.content.Context
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class KakaoUserInfo(
    val kakaoUserId: String,
    val email: String?,
    val accessToken: String
)

object KakaoLoginClient {
    suspend fun login(context: Context): KakaoUserInfo {
        val token = authenticate(context)
        return fetchUserInfo(token.accessToken)
    }

    private suspend fun authenticate(context: Context): OAuthToken = suspendCancellableCoroutine { continuation ->
        val accountCallback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            when {
                token != null -> continuation.resume(token)
                error.isUserCancelled() -> continuation.resumeWithException(
                    CancellationException("사용자가 카카오 로그인을 취소했습니다", error)
                )
                error != null -> continuation.resumeWithException(error)
                else -> continuation.resumeWithException(IllegalStateException("카카오 로그인에 실패했습니다"))
            }
        }

        if (UserApiClient.instance.isKakaoTalkLoginAvailable(context)) {
            UserApiClient.instance.loginWithKakaoTalk(context) { token, error ->
                // 사용자가 카카오톡 로그인 화면에서 직접 취소한 경우 카카오계정 로그인으로 넘어가지 않는다.
                if (error != null && !error.isUserCancelled()) {
                    UserApiClient.instance.loginWithKakaoAccount(context, callback = accountCallback)
                } else {
                    accountCallback(token, error)
                }
            }
        } else {
            UserApiClient.instance.loginWithKakaoAccount(context, callback = accountCallback)
        }
    }

    // 카카오 계정과 우리 앱의 연결을 끊는다. 다음 로그인 때 카카오 동의 화면이 처음처럼 다시 뜬다.
    // SDK에 저장된 카카오 토큰을 쓰므로 화면(Context)이 필요 없다.
    suspend fun unlink() = suspendCancellableCoroutine { continuation ->
        UserApiClient.instance.unlink { error ->
            if (error != null) continuation.resumeWithException(error) else continuation.resume(Unit)
        }
    }

    private fun Throwable?.isUserCancelled(): Boolean =
        this is ClientError && reason == ClientErrorCause.Cancelled

    private suspend fun fetchUserInfo(accessToken: String): KakaoUserInfo = suspendCancellableCoroutine { continuation ->
        UserApiClient.instance.me { user, error ->
            when {
                user != null -> continuation.resume(
                    KakaoUserInfo(
                        kakaoUserId = user.id.toString(),
                        email = user.kakaoAccount?.email,
                        accessToken = accessToken
                    )
                )
                error != null -> continuation.resumeWithException(error)
                else -> continuation.resumeWithException(IllegalStateException("카카오 사용자 정보를 가져오지 못했습니다"))
            }
        }
    }
}
