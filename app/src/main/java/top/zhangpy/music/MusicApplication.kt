package top.zhangpy.music

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MusicApplication : Application() {

    @Inject
    lateinit var imageLoader: ImageLoader

    override fun onCreate() {
        super.onCreate()
        // Set the Hilt-provided ImageLoader as the global singleton for Coil
        SingletonImageLoader.setSafe { imageLoader }
    }
}

