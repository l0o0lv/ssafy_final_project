package com.ssafy.readme.data.local

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

class UserManager(context: Context) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        "user_prefs", Context.MODE_PRIVATE
    )

    companion object {
        private const val TAG = "UserManager_Debug"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }

    // 사용자 ID 저장
    fun saveUserId(userId: Long) {
        Log.d(TAG, "saveUserId 호출됨: userId = $userId")

        val editor = sharedPreferences.edit()
        editor.putLong(KEY_USER_ID, userId)
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        val success = editor.commit() // apply() 대신 commit() 사용하여 즉시 저장

        Log.d(TAG, "저장 성공 여부: $success")

        // 저장 후 바로 확인
        val savedUserId = sharedPreferences.getLong(KEY_USER_ID, -1L)
        val savedIsLoggedIn = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
        Log.d(TAG, "저장 후 확인 - userId: $savedUserId, isLoggedIn: $savedIsLoggedIn")
    }

    // 사용자 ID 가져오기
    fun getUserId(): Long? {
        val userId = sharedPreferences.getLong(KEY_USER_ID, -1L)
        Log.d(TAG, "getUserId 호출됨: userId = $userId")

        // 모든 저장된 값 확인
        val allValues = sharedPreferences.all
        Log.d(TAG, "SharedPreferences 모든 값: $allValues")

        return if (userId != -1L) userId else null
    }

    // 로그인 상태 확인
    fun isLoggedIn(): Boolean {
        val isLoggedIn = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
        Log.d(TAG, "isLoggedIn 호출됨: $isLoggedIn")
        return isLoggedIn
    }

    // 로그아웃 (사용자 정보 삭제)
    fun logout() {
        Log.d(TAG, "logout 호출됨")

        val editor = sharedPreferences.edit()
        editor.remove(KEY_USER_ID)
        editor.putBoolean(KEY_IS_LOGGED_IN, false)
        val success = editor.commit()

        Log.d(TAG, "로그아웃 성공 여부: $success")

        // 삭제 후 확인
        val userId = sharedPreferences.getLong(KEY_USER_ID, -1L)
        val isLoggedIn = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
        Log.d(TAG, "로그아웃 후 확인 - userId: $userId, isLoggedIn: $isLoggedIn")
    }
}