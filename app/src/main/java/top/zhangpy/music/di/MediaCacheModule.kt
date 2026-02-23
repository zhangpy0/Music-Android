package top.zhangpy.music.di

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.DatabaseProvider
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
@androidx.annotation.OptIn(UnstableApi::class)
object MediaCacheModule {

    private const val MAX_CACHE_SIZE = 500L * 1024 * 1024 // 500 MB

    @Provides
    @Singleton
    fun provideDatabaseProvider(@ApplicationContext context: Context): DatabaseProvider {
        return StandaloneDatabaseProvider(context)
    }

    @Provides
    @Singleton
    fun provideCacheEvictor(): LeastRecentlyUsedCacheEvictor {
        return LeastRecentlyUsedCacheEvictor(MAX_CACHE_SIZE)
    }

    @Provides
    @Singleton
    fun provideMediaCache(
        @ApplicationContext context: Context,
        databaseProvider: DatabaseProvider,
        evictor: LeastRecentlyUsedCacheEvictor
    ): Cache {
        val cacheDir = File(context.cacheDir, "media_cache")
        return SimpleCache(cacheDir, evictor, databaseProvider)
    }
}
