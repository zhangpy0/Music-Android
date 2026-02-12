package top.zhangpy.music.util

import android.content.Context
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.yalantis.ucrop.UCrop
import java.io.File

/**
 * Image picker and cropper utility for Compose.
 * Provides a unified way to pick images from gallery and crop them to square.
 */
object ImagePickerUtils {

    /**
     * Create a temporary file URI for cropped image output
     */
    fun createTempImageUri(context: Context, prefix: String = "cropped"): Uri {
        val file = File.createTempFile(
            "${prefix}_${System.currentTimeMillis()}",
            ".jpg",
            context.cacheDir
        )
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    /**
     * Build UCrop options with square aspect ratio
     * @param isCircleOverlay Whether to show circle overlay (for avatars)
     * @param toolbarColor Toolbar background color
     * @param statusBarColor Status bar color
     * @param activeWidgetColor Active widget color (controls)
     */
    fun buildCropOptions(
        isCircleOverlay: Boolean = false,
        toolbarColor: Int = Color(0xFF1E1E2E).toArgb(),
        statusBarColor: Int = Color(0xFF1E1E2E).toArgb(),
        activeWidgetColor: Int = Color(0xFF6C63FF).toArgb()
    ): UCrop.Options {
        return UCrop.Options().apply {
            setCircleDimmedLayer(isCircleOverlay)
            setShowCropGrid(!isCircleOverlay)
            setShowCropFrame(!isCircleOverlay)
            setToolbarColor(toolbarColor)
//            setStatusBarColor(statusBarColor)
            setActiveControlsWidgetColor(activeWidgetColor)
            setToolbarWidgetColor(Color.White.toArgb())
            setCompressionQuality(90)
            withMaxResultSize(1024, 1024)
            withAspectRatio(1f, 1f) // Square crop
        }
    }
}

/**
 * State holder for image picking and cropping workflow
 */
data class ImageCropperResult(
    val croppedUri: Uri?,
    val error: String? = null
)

/**
 * Composable helper to create image picker with crop functionality
 */
@Composable
fun rememberImagePickerWithCrop(
    context: Context,
    isCircleOverlay: Boolean = false,
    onResult: (ImageCropperResult) -> Unit
): ImagePickerWithCropLauncher {
    var pendingSourceUri by remember { mutableStateOf<Uri?>(null) }
    var pendingDestinationUri by remember { mutableStateOf<Uri?>(null) }

    // Crop result launcher
    val cropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            onResult(ImageCropperResult(croppedUri = pendingDestinationUri))
        } else {
            val error = result.data?.let { UCrop.getError(it) }
            onResult(ImageCropperResult(croppedUri = null, error = error?.message))
        }
    }

    // Image picker launcher
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            pendingSourceUri = uri
            pendingDestinationUri = ImagePickerUtils.createTempImageUri(context)

            val cropIntent = UCrop.of(uri, pendingDestinationUri!!)
                .withOptions(ImagePickerUtils.buildCropOptions(isCircleOverlay))
                .getIntent(context)

            cropLauncher.launch(cropIntent)
        }
    }

    return remember(pickerLauncher, cropLauncher) {
        ImagePickerWithCropLauncher(pickerLauncher)
    }
}

/**
 * Wrapper for launching image picker
 */
class ImagePickerWithCropLauncher(
    private val launcher: ManagedActivityResultLauncher<String, Uri?>
) {
    fun launch() {
        launcher.launch("image/*")
    }
}
