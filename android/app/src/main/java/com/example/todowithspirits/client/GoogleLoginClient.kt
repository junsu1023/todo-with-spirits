package com.example.todowithspirits.client

import android.accounts.Account
import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class GoogleUserInfo(
    val googleUserId: String,
    val email: String?,
    val accessToken: String
)

// 서버는 구글 access token을 받아 tokeninfo/userinfo API로 검증한다.
// 1. Credential Manager로 계정을 고르고 idToken에서 사용자 ID(sub)와 이메일을 읽는다.
// 2. 고른 계정으로 AuthorizationClient에 email/profile 권한을 요청해 access token을 받는다.
//    처음에는 동의 화면이 뜨고, 이후에는 화면 없이 바로 발급된다.
object GoogleLoginClient {
    private val scopes = listOf(Scope("openid"), Scope("email"), Scope("profile"))

    suspend fun login(context: Context, webClientId: String): GoogleUserInfo {
        val activity = context.findComponentActivity()
            ?: throw IllegalStateException("구글 로그인은 Activity에서만 할 수 있습니다")

        val idToken = requestIdToken(activity, webClientId)

        // Google 계정의 email은 GoogleIdTokenCredential에 별도로 노출되지 않아서, idToken(JWT)의 payload를 직접 디코딩해 sub/email 클레임을 읽는다.
        val payload = decodeIdTokenPayload(idToken)
        val email = payload.optString("email").takeIf { it.isNotBlank() }

        return GoogleUserInfo(
            googleUserId = payload.getString("sub"),
            email = email,
            accessToken = requestAccessToken(activity, email)
        )
    }

    private suspend fun requestIdToken(activity: ComponentActivity, webClientId: String): String {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val credential = try {
            CredentialManager.create(activity).getCredential(activity, request).credential
        } catch (e: GetCredentialCancellationException) {
            throw CancellationException("사용자가 구글 로그인을 취소했습니다", e)
        }

        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw IllegalStateException("구글 로그인 정보를 가져오지 못했습니다")
        }

        return GoogleIdTokenCredential.createFrom(credential.data).idToken
    }

    // 계정을 지정하지 않으면 계정 선택 화면이 다시 뜨므로 Credential Manager에서 고른 계정으로 요청한다.
    private suspend fun requestAccessToken(activity: ComponentActivity, email: String?): String {
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(scopes)
            .apply { email?.let { setAccount(Account(it, "com.google")) } }
            .build()

        val authorizationClient = Identity.getAuthorizationClient(activity)
        val result = authorizationClient.authorize(request).await()

        val authorized = result.pendingIntent
            ?.takeIf { result.hasResolution() }
            ?.let { pendingIntent ->
                val data = launchForResult(activity, pendingIntent)
                    ?: throw CancellationException("사용자가 구글 권한 동의를 취소했습니다")
                authorizationClient.getAuthorizationResultFromIntent(data)
            }
            ?: result

        return authorized.accessToken ?: throw IllegalStateException("구글 access token을 받지 못했습니다")
    }

    // 동의 화면을 띄우고 결과 Intent를 돌려준다. 사용자가 취소하면 null.
    private suspend fun launchForResult(activity: ComponentActivity, pendingIntent: PendingIntent): Intent? =
        suspendCancellableCoroutine { continuation ->
            lateinit var launcher: ActivityResultLauncher<IntentSenderRequest>
            launcher = activity.activityResultRegistry.register(
                "google_authorization_${UUID.randomUUID()}",
                ActivityResultContracts.StartIntentSenderForResult()
            ) { result ->
                launcher.unregister()
                continuation.resume(result.data.takeIf { result.resultCode == Activity.RESULT_OK })
            }
            continuation.invokeOnCancellation { launcher.unregister() }
            launcher.launch(IntentSenderRequest.Builder(pendingIntent).build())
        }

    private suspend fun Task<AuthorizationResult>.await(): AuthorizationResult =
        suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { continuation.resume(it) }
            addOnFailureListener { continuation.resumeWithException(it) }
        }

    private fun Context.findComponentActivity(): ComponentActivity? = when (this) {
        is ComponentActivity -> this
        is ContextWrapper -> baseContext.findComponentActivity()
        else -> null
    }

    private fun decodeIdTokenPayload(idToken: String): JSONObject {
        val payloadSegment = idToken.split(".").getOrNull(1)
            ?: throw IllegalStateException("잘못된 구글 idToken 형식입니다")
        val decoded = Base64.decode(payloadSegment, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        return JSONObject(String(decoded, Charsets.UTF_8))
    }
}
