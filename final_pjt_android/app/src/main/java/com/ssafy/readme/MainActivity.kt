package com.ssafy.readme

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.google.firebase.messaging.FirebaseMessaging
import com.ssafy.readme.data.local.UserManager
import com.ssafy.readme.ui.theme.READMETheme
import com.ssafy.readme.util.rememberPermissionChecker

private const val TAG = "MainActivity_README"

class MainActivity : ComponentActivity() {
    private var nfcAdapter: NfcAdapter? = null
    private var pendingIntent: PendingIntent? = null
    private var intentFilters: Array<IntentFilter>? = null
    private lateinit var userManager: UserManager

    // NFC로 읽은 데이터를 저장할 상태
    var nfcData by mutableStateOf<String?>(null)
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        // 스플래시 스크린에서 권한을 처리하므로 기본 설정만
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { false }

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // UserManager 초기화
        userManager = UserManager(this)

        // NFC 어댑터 초기화
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        // 포그라운드 디스패치 설정
        setupNfcForegroundDispatch()

        // 앱 시작 시 NFC Intent 처리
        handleNfcIntent(intent)

        // FCM 초기화
        initializeFcm()

        setContent {
            READMETheme {
                val navController = rememberNavController()

                // FCM 권한 체크
                FcmPermissionHandler()

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .windowInsetsPadding(WindowInsets.statusBars),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ReadmeApp(
                        navController = navController,
                        nfcData = nfcData,
                        onNfcDataConsumed = { clearNfcData() }
                    )
                }
            }
        }
    }

    @Composable
    private fun FcmPermissionHandler() {
        val context = LocalContext.current

        val permissionChecker = rememberPermissionChecker(
            onPermissionGranted = {
                Log.d(TAG, "FCM 알림 권한 허용됨")
                // FCM 토큰 가져오기
                getFcmToken()
            },
            onPermissionDenied = {
                Log.w(TAG, "FCM 알림 권한 거부됨")
            }
        )

        // Android 13 이상에서만 알림 권한 요청
        LaunchedEffect(Unit) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val permissions = arrayOf(Manifest.permission.POST_NOTIFICATIONS)
                if (!permissionChecker.hasPermissions(permissions)) {
                    permissionChecker.requestPermissions(permissions)
                } else {
                    getFcmToken()
                }
            } else {
                // Android 12 이하에서는 권한 요청 없이 토큰 가져오기
                getFcmToken()
            }
        }
    }

    private fun initializeFcm() {
        Log.d(TAG, "FCM 초기화 시작")

        // FCM 토큰 새로고침 시 처리는 MyFirebaseMessageService에서 처리됨
    }

    private fun getFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "FCM 토큰 가져오기 실패", task.exception)
                return@addOnCompleteListener
            }

            // 새 FCM 토큰 가져오기
            val token = task.result
            Log.d(TAG, "FCM 토큰: $token")

            // FCM 토큰은 저장하지 않고 로그만 출력
            // TODO: 필요시 서버에 토큰 업로드
        }
    }

    private fun setupNfcForegroundDispatch() {
        // PendingIntent 설정
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        pendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        } else {
            PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        // IntentFilter 설정 - 모든 NFC 태그를 감지
        val tagFilter = IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED)
        val ndefFilter = IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED)
        val techFilter = IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)

        intentFilters = arrayOf(tagFilter, ndefFilter, techFilter)

        Log.d(TAG, "NFC 포그라운드 디스패치 설정 완료")
    }

    override fun onResume() {
        super.onResume()

        // 포그라운드 디스패치 활성화
        nfcAdapter?.let { adapter ->
            pendingIntent?.let { intent ->
                intentFilters?.let { filters ->
                    try {
                        adapter.enableForegroundDispatch(this, intent, filters, null)
                        Log.d(TAG, "NFC 포그라운드 디스패치 활성화")
                    } catch (e: Exception) {
                        Log.e(TAG, "NFC 포그라운드 디스패치 활성화 실패: ${e.message}")
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()

        // 포그라운드 디스패치 비활성화
        nfcAdapter?.let { adapter ->
            try {
                adapter.disableForegroundDispatch(this)
                Log.d(TAG, "NFC 포그라운드 디스패치 비활성화")
            } catch (e: Exception) {
                Log.e(TAG, "NFC 포그라운드 디스패치 비활성화 실패: ${e.message}")
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.d(TAG, "onNewIntent 호출: ${intent.action}")
        setIntent(intent)

        // FCM 알림에서 오는 데이터 처리
        handleFcmIntent(intent)

        // NFC 데이터 처리
        handleNfcIntent(intent)
    }

    private fun handleFcmIntent(intent: Intent?) {
        intent?.extras?.let { extras ->
            Log.d(TAG, "FCM Intent 데이터: $extras")

            // FCM에서 전달된 데이터 처리
            val data1 = extras.getString("data1")
            val data2 = extras.getString("data2")
            val bookId = extras.getString("bookId")

            if (bookId != null) {
                Log.d(TAG, "FCM에서 bookId 수신: $bookId")
                // BookDetailScreen으로 이동하는 로직은 ReadmeApp에서 처리
            }
        }
    }

    private fun handleNfcIntent(intent: Intent?) {
        when (intent?.action) {
            NfcAdapter.ACTION_NDEF_DISCOVERED,
            NfcAdapter.ACTION_TAG_DISCOVERED,
            NfcAdapter.ACTION_TECH_DISCOVERED -> {
                Log.d(TAG, "NFC 태그 감지: ${intent.action}")
                parseNfcData(intent)
            }
        }
    }

    private fun parseNfcData(intent: Intent) {
        try {
            // NDEF 메시지 추출
            val ndefMessages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableArrayExtra(
                    NfcAdapter.EXTRA_NDEF_MESSAGES,
                    NdefMessage::class.java
                )
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
            }

            ndefMessages?.let { messages ->
                val ndefMessage = messages[0] as? NdefMessage
                ndefMessage?.records?.forEach { record ->
                    val payload = record.payload
                    val data = String(payload)

                    Log.d(TAG, "NFC 데이터 파싱: $data")

                    // bookId 추출
                    val bookId = extractBookId(data)
                    if (bookId != null) {
                        Log.d(TAG, "BookId 추출 성공: $bookId")
                        nfcData = bookId
                    } else {
                        Log.w(TAG, "BookId 추출 실패: $data")
                    }
                }
            } ?: run {
                Log.w(TAG, "NDEF 메시지가 없습니다")

                // NDEF가 없는 경우 태그 ID로 시도
                val tag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(NfcAdapter.EXTRA_TAG, android.nfc.Tag::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
                }

                tag?.let {
                    val tagId = it.id.joinToString("") { byte -> "%02x".format(byte) }
                    Log.d(TAG, "태그 ID: $tagId")
                    // 필요시 태그 ID를 bookId로 매핑하는 로직 추가
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "NFC 데이터 파싱 오류: ${e.message}")
        }
    }

    private fun extractBookId(nfcData: String): String? {
        return try {
            Log.d(TAG, "원본 NFC 데이터: '$nfcData'")

            // "enbookId:1" 또는 "bookId:1" 형태에서 bookId 추출
            when {
                // enbookId:1 형태 (언어 코드 포함)
                nfcData.contains("bookId:") -> {
                    val id = nfcData.substringAfter("bookId:")
                    Log.d(TAG, "bookId 뒤의 데이터: '$id'")
                    if (id.matches(Regex("\\d+"))) {
                        Log.d(TAG, "추출된 bookId: $id")
                        id
                    } else null
                }
                // 숫자만 있는 경우
                nfcData.trim().matches(Regex("\\d+")) -> {
                    Log.d(TAG, "숫자만 있는 데이터: ${nfcData.trim()}")
                    nfcData.trim()
                }
                // 기타 문자가 포함된 경우 정리해서 다시 시도
                else -> {
                    // 알파벳, 숫자, 콜론만 남기고 정리
                    val cleaned = nfcData.replace("[^a-zA-Z0-9:]".toRegex(), "")
                    Log.d(TAG, "정리된 데이터: '$cleaned'")

                    if (cleaned.contains("bookId:")) {
                        val id = cleaned.substringAfter("bookId:")
                        Log.d(TAG, "정리 후 bookId 뒤의 데이터: '$id'")
                        if (id.matches(Regex("\\d+"))) {
                            Log.d(TAG, "정리 후 추출된 bookId: $id")
                            id
                        } else null
                    } else if (cleaned.matches(Regex("\\d+"))) {
                        Log.d(TAG, "정리 후 숫자만: $cleaned")
                        cleaned
                    } else {
                        Log.w(TAG, "bookId를 찾을 수 없습니다: '$cleaned'")
                        null
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "BookId 추출 실패: ${e.message}")
            null
        }
    }

    fun clearNfcData() {
        nfcData = null
        Log.d(TAG, "NFC 데이터 클리어")
    }
}