package com.ssafy.readme.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ssafy.readme.MainActivity
import com.ssafy.readme.R

private const val TAG = "MyFirebaseMsgSvc_README"

class MyFirebaseMessageService : FirebaseMessagingService() {

    companion object {
        const val CHANNEL_ID = "readme_fcm_channel"
        const val CHANNEL_NAME = "README 알림"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    // 새로운 토큰이 생성될 때마다 호출
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "새로운 FCM 토큰: $token")

        // 새로운 토큰을 서버에 업로드 (추후 구현)
        uploadTokenToServer(token)
    }

    // FCM 메시지 수신 처리
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "FCM 메시지 수신: ${remoteMessage.from}")

        // 알림과 데이터 모두 처리
        remoteMessage.notification?.let { notification ->
            Log.d(TAG, "알림 메시지: ${notification.title}, ${notification.body}")

            val data = remoteMessage.data
            Log.d(TAG, "데이터 페이로드: $data")

            // 알림 표시
            showNotification(
                title = notification.title ?: "README",
                body = notification.body ?: "새로운 도서 소식이 있습니다!",
                data = data
            )
        } ?: run {
            // notification이 없는 경우 data-only 메시지 처리
            val data = remoteMessage.data
            Log.d(TAG, "데이터 전용 메시지: $data")

            // data에서 title, body 추출하여 알림 생성
            val title = data["title"] ?: "README"
            val body = data["body"] ?: "새로운 도서 소식이 있습니다!"

            showNotification(title, body, data)
        }
    }

    private fun showNotification(title: String, body: String, data: Map<String, String>) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            // 데이터를 Intent에 추가
            data.forEach { (key, value) ->
                putExtra(key, value)
            }
        }

        val pendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        } else {
            PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(R.drawable.ic_notification) // 알림 아이콘 (추가 필요)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "README 앱의 도서 알림을 위한 채널입니다"
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun uploadTokenToServer(token: String) {
        // TODO: 서버에 토큰 업로드 로직 구현
        Log.d(TAG, "서버에 토큰 업로드 필요: $token")
    }
}