package top.zhangpy.music.di

import android.content.Context
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

/**
 * Hilt module that provides Coil ImageLoader configured with the app's OkHttpClient.
 * 
 * This ensures that all image loading (via AsyncImage) goes through the same
 * OkHttpClient that has the BaseUrlInterceptor, allowing dynamic BASE_URL changes
 * to affect cover images as well.
 */
@Module
@InstallIn(SingletonComponent::class)
object ImageLoaderModule {

    @Provides
    @Singleton
    fun provideImageLoader(
        @ApplicationContext context: Context,
        okHttpClient: OkHttpClient
    ): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                // Use OkHttp for network fetching instead of Coil's default
                add(OkHttpNetworkFetcherFactory(okHttpClient))
            }
            .build()
    }
}
