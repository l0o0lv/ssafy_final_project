package com.ssafy.readme.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

private const val TAG = "CheckPermission_Compose"

/**
 * Jetpack Compose용 권한 체크 유틸리티
 */
@Composable
fun rememberPermissionChecker(
    onPermissionGranted: () -> Unit = {},
    onPermissionDenied: () -> Unit = {}
): PermissionState {
    val context = LocalContext.current
    var showSettingsDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        Log.d(TAG, "권한 요청 결과: $permissions")

        val allGranted = permissions.values.all { it }

        if (allGranted) {
            Log.d(TAG, "모든 권한이 허가되었습니다")
            onPermissionGranted()
        } else {
            Log.w(TAG, "일부 권한이 거부되었습니다")
            showSettingsDialog = true
            onPermissionDenied()
        }
    }

    // 설정 이동 다이얼로그
    if (showSettingsDialog) {
        PermissionSettingsDialog(
            onConfirm = {
                showSettingsDialog = false
                moveToAppSettings(context)
            },
            onDismiss = {
                showSettingsDialog = false
            }
        )
    }

    return remember {
        PermissionState(
            context = context,
            launcher = permissionLauncher
        )
    }
}

/**
 * 권한 상태를 관리하는 클래스
 */
class PermissionState(
    private val context: Context,
    private val launcher: ActivityResultLauncher<Array<String>>
) {

    /**
     * 권한이 모두 허용되어 있는지 확인
     */
    fun hasPermissions(permissions: Array<String>): Boolean {
        return permissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * 특정 권한이 허용되어 있는지 확인
     */
    fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * 권한 요청
     */
    fun requestPermissions(permissions: Array<String>) {
        Log.d(TAG, "권한 요청: ${permissions.joinToString()}")

        if (hasPermissions(permissions)) {
            Log.d(TAG, "이미 모든 권한이 허가되어 있습니다")
            return
        }

        launcher.launch(permissions)
    }

    /**
     * 단일 권한 요청
     */
    fun requestPermission(permission: String) {
        requestPermissions(arrayOf(permission))
    }
}

/**
 * 설정 이동 다이얼로그
 */
@Composable
private fun PermissionSettingsDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("권한이 필요합니다")
        },
        text = {
            Text("앱을 정상적으로 사용하기 위해서는 권한이 필요합니다.\n설정으로 이동하여 권한을 허용해주세요.")
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("설정으로 이동")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}

/**
 * 앱 설정 화면으로 이동
 */
private fun moveToAppSettings(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
        Log.d(TAG, "앱 설정 화면으로 이동")
    } catch (e: Exception) {
        Log.e(TAG, "설정 화면 이동 실패: ${e.message}")
    }
}

/**
 * 사용 예시를 위한 Composable
 */
@Composable
fun PermissionExample() {
    val permissionChecker = rememberPermissionChecker(
        onPermissionGranted = {
            Log.d(TAG, "권한 허용됨 - 기능 실행")
            // 권한이 필요한 기능 실행
        },
        onPermissionDenied = {
            Log.d(TAG, "권한 거부됨")
            // 권한 거부 시 처리
        }
    )

    // 사용 예시
    LaunchedEffect(Unit) {
        val permissions = arrayOf(
            android.Manifest.permission.NFC,
            android.Manifest.permission.CAMERA
        )

        if (!permissionChecker.hasPermissions(permissions)) {
            permissionChecker.requestPermissions(permissions)
        }
    }
}