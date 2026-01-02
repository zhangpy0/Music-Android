package top.zhangpy.music.util

object Constants {
    // Server Base URL (use 10.0.2.2 for Android emulator to access localhost)
    const val BASE_URL = "http://192.168.2.16:8080/"
    
    // API Prefix
    const val API_PREFIX = "api/"
    
    // DataStore Keys
    const val DATASTORE_NAME = "music_preferences"
    const val KEY_TOKEN = "auth_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_ROLE = "user_role"
    
    // File Types
    const val FILE_TYPE_MUSIC = "music"
    const val FILE_TYPE_COVER = "cover"
    const val FILE_TYPE_LYRIC = "lyric"
    const val FILE_TYPE_AVATAR = "avatar"
}
