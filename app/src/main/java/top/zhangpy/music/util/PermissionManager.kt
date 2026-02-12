package top.zhangpy.music.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import android.util.Log

/**
 * Utility for handling permissions particularly Notification permission for Android 13+
 */
object PermissionManager {

    /**
     * Check if the app has notification permission
     */
    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Composable that requests notification permission on start if not granted.
     * @param onPermissionResult Callback with the result of the permission request
     */
    @Composable
    fun RequestNotificationPermission(
        onPermissionResult: (Boolean) -> Unit = {}
    ) {
        val context = LocalContext.current
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                Log.d("PermissionManager", "Permission result: $isGranted")
                if (!isGranted) {
                     android.widget.Toast.makeText(context, "Notification permission denied. Please enable in settings.", android.widget.Toast.LENGTH_LONG).show()
                }
                onPermissionResult(isGranted)
            }

            LaunchedEffect(Unit) {
                val hasPermission = hasNotificationPermission(context)
                Log.d("PermissionManager", "Checking permission: $hasPermission")
                
                if (!hasPermission) {
                    val activity = context as? android.app.Activity
                    val shouldShowRationale = activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) ?: false
                    Log.d("PermissionManager", "Should show rationale: $shouldShowRationale")
                    
                    if (shouldShowRationale) {
                        // Ideally show UI explanation here, but for now we just log/toast
                        // android.widget.Toast.makeText(context, "Please allow notifications for playback controls", android.widget.Toast.LENGTH_LONG).show()
                    }
                    
                    Log.d("PermissionManager", "Launching permission request")
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    Log.d("PermissionManager", "Permission already granted")
                    onPermissionResult(true)
                }
            }
        } else {
            // Below Android 13, permission is granted at install time
            LaunchedEffect(Unit) {
                onPermissionResult(true)
            }
        }
    }
}
