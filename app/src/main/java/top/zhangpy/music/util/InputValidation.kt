package top.zhangpy.music.util

/**
 * 输入验证约束常量
 * Input validation constraints for all input fields
 */
object InputConstraints {
    // 用户名约束 (Username constraints)
    const val USERNAME_MIN_LENGTH = 3
    const val USERNAME_MAX_LENGTH = 20
    val USERNAME_PATTERN = Regex("^[a-zA-Z0-9_]+$")  // 只允许字母、数字、下划线

    // 密码约束 (Password constraints)
    const val PASSWORD_MIN_LENGTH = 6
    const val PASSWORD_MAX_LENGTH = 32

    // 昵称约束 (Nickname constraints)
    const val NICKNAME_MIN_LENGTH = 1
    const val NICKNAME_MAX_LENGTH = 20

    // 歌单名称约束 (Playlist name constraints)
    const val PLAYLIST_NAME_MIN_LENGTH = 1
    const val PLAYLIST_NAME_MAX_LENGTH = 50

    // 歌单简介约束 (Playlist description constraints)
    const val PLAYLIST_DESC_MAX_LENGTH = 200

    // Base URL 约束 (Base URL constraints)
    const val BASE_URL_MAX_LENGTH = 256
}

/**
 * 验证结果密封类
 * Sealed class representing validation result
 */
sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
    
    val isValid: Boolean get() = this is Valid
    val errorMessage: String? get() = (this as? Invalid)?.message
}

/**
 * 输入验证器
 * Input validator with encapsulated validation logic
 */
object InputValidator {

    /**
     * 验证用户名
     * Validates username: 3-20 characters, only alphanumeric and underscore
     */
    fun validateUsername(value: String): ValidationResult {
        return when {
            value.isBlank() -> ValidationResult.Invalid("用户名不能为空")
            value.length < InputConstraints.USERNAME_MIN_LENGTH -> 
                ValidationResult.Invalid("用户名至少${InputConstraints.USERNAME_MIN_LENGTH}个字符")
            value.length > InputConstraints.USERNAME_MAX_LENGTH -> 
                ValidationResult.Invalid("用户名最多${InputConstraints.USERNAME_MAX_LENGTH}个字符")
            !InputConstraints.USERNAME_PATTERN.matches(value) -> 
                ValidationResult.Invalid("用户名只能包含字母、数字和下划线")
            else -> ValidationResult.Valid
        }
    }

    /**
     * 验证密码
     * Validates password: 6-32 characters
     */
    fun validatePassword(value: String): ValidationResult {
        return when {
            value.isBlank() -> ValidationResult.Invalid("密码不能为空")
            value.length < InputConstraints.PASSWORD_MIN_LENGTH -> 
                ValidationResult.Invalid("密码至少${InputConstraints.PASSWORD_MIN_LENGTH}个字符")
            value.length > InputConstraints.PASSWORD_MAX_LENGTH -> 
                ValidationResult.Invalid("密码最多${InputConstraints.PASSWORD_MAX_LENGTH}个字符")
            else -> ValidationResult.Valid
        }
    }

    /**
     * 验证昵称
     * Validates nickname: 1-20 characters
     */
    fun validateNickname(value: String): ValidationResult {
        return when {
            value.isBlank() -> ValidationResult.Invalid("昵称不能为空")
            value.length < InputConstraints.NICKNAME_MIN_LENGTH -> 
                ValidationResult.Invalid("昵称至少${InputConstraints.NICKNAME_MIN_LENGTH}个字符")
            value.length > InputConstraints.NICKNAME_MAX_LENGTH -> 
                ValidationResult.Invalid("昵称最多${InputConstraints.NICKNAME_MAX_LENGTH}个字符")
            else -> ValidationResult.Valid
        }
    }

    /**
     * 验证歌单名称
     * Validates playlist name: 1-50 characters
     */
    fun validatePlaylistName(value: String): ValidationResult {
        return when {
            value.isBlank() -> ValidationResult.Invalid("歌单名称不能为空")
            value.length < InputConstraints.PLAYLIST_NAME_MIN_LENGTH -> 
                ValidationResult.Invalid("歌单名称至少${InputConstraints.PLAYLIST_NAME_MIN_LENGTH}个字符")
            value.length > InputConstraints.PLAYLIST_NAME_MAX_LENGTH -> 
                ValidationResult.Invalid("歌单名称最多${InputConstraints.PLAYLIST_NAME_MAX_LENGTH}个字符")
            else -> ValidationResult.Valid
        }
    }

    /**
     * 验证歌单简介
     * Validates playlist description: optional, max 200 characters
     */
    fun validatePlaylistDescription(value: String): ValidationResult {
        return when {
            value.length > InputConstraints.PLAYLIST_DESC_MAX_LENGTH -> 
                ValidationResult.Invalid("简介最多${InputConstraints.PLAYLIST_DESC_MAX_LENGTH}个字符")
            else -> ValidationResult.Valid
        }
    }

    /**
     * 验证 Base URL
     * Validates Base URL: must start with http:// or https://, end with /
     */
    fun validateBaseUrl(value: String): ValidationResult {
        return when {
            value.isBlank() -> ValidationResult.Invalid("URL不能为空")
            value.length > InputConstraints.BASE_URL_MAX_LENGTH -> 
                ValidationResult.Invalid("URL最多${InputConstraints.BASE_URL_MAX_LENGTH}个字符")
            !value.startsWith("http://") && !value.startsWith("https://") -> 
                ValidationResult.Invalid("URL必须以 http:// 或 https:// 开头")
            !value.endsWith("/") -> 
                ValidationResult.Invalid("URL必须以 / 结尾")
            else -> ValidationResult.Valid
        }
    }
}

/**
 * 输入过滤器扩展函数
 * Extension functions for input filtering
 */

/**
 * 限制字符串长度
 * Limits string to specified max length
 */
fun String.limitLength(maxLength: Int): String {
    return if (this.length > maxLength) this.take(maxLength) else this
}

/**
 * 过滤用户名无效字符
 * Filters out invalid characters for username
 */
fun String.filterUsernameChars(): String {
    return this.filter { it.isLetterOrDigit() || it == '_' }
}
