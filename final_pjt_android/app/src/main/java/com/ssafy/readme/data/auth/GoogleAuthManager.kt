package com.ssafy.readme.data.auth

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.activity.result.ActivityResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

private const val TAG = "GoogleAuthManager_DEBUG"

class GoogleAuthManager(
    private val context: Context,
    private val webClientId: String
) {
    private val googleSignInClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()

        GoogleSignIn.getClient(context, gso)
    }

    /**
     * Google 로그인 Intent를 반환합니다.
     */
    fun getSignInIntent(): Intent {
        Log.d(TAG, "Google 로그인 Intent 생성")
        return googleSignInClient.signInIntent
    }

    /**
     * Google 로그인 결과를 처리하고 ID Token을 반환합니다.
     */
    fun handleSignInResult(result: ActivityResult): String? {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = task.getResult(ApiException::class.java)

            Log.d(TAG, "Google 로그인 성공")
            Log.d(TAG, "계정: ${account?.email}")
            Log.d(TAG, "이름: ${account?.displayName}")
            Log.d(TAG, "ID Token 존재: ${account?.idToken != null}")
            Log.d(TAG, "ID Token: ${account?.idToken}")

            account?.idToken
        } catch (e: ApiException) {
            Log.e(TAG, "Google 로그인 실패 - 상태 코드: ${e.statusCode}", e)
            when (e.statusCode) {
                12501 -> Log.e(TAG, "사용자가 로그인을 취소했습니다")
                7 -> Log.e(TAG, "네트워크 연결 오류")
                8 -> Log.e(TAG, "내부 오류")
                else -> Log.e(TAG, "기타 오류: ${e.message}")
            }
            null
        }
    }

    /**
     * 현재 로그인된 계정 확인
     */
    fun getLastSignedInAccount(): GoogleSignInAccount? {
        return GoogleSignIn.getLastSignedInAccount(context)
    }

    /**
     * Google 로그아웃
     */
    fun signOut() {
        googleSignInClient.signOut().addOnCompleteListener {
            Log.d(TAG, "Google 로그아웃 완료")
        }
    }

    /**
     * 계정 연결 해제
     */
    fun revokeAccess() {
        googleSignInClient.revokeAccess().addOnCompleteListener {
            Log.d(TAG, "Google 계정 연결 해제 완료")
        }
    }
}