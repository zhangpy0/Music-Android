package top.zhangpy.music.util

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for InputValidation utilities
 */
class InputValidationTest {

    // ===== Username Validation Tests =====
    
    @Test
    fun `validateUsername valid username returns Valid`() {
        val result = InputValidator.validateUsername("user_123")
        assertTrue(result.isValid)
        assertNull(result.errorMessage)
    }

    @Test
    fun `validateUsername too short returns Invalid`() {
        val result = InputValidator.validateUsername("ab")
        assertFalse(result.isValid)
        assertNotNull(result.errorMessage)
        assertTrue(result.errorMessage!!.contains("3"))
    }

    @Test
    fun `validateUsername too long returns Invalid`() {
        val result = InputValidator.validateUsername("a".repeat(21))
        assertFalse(result.isValid)
        assertNotNull(result.errorMessage)
        assertTrue(result.errorMessage!!.contains("20"))
    }

    @Test
    fun `validateUsername with special chars returns Invalid`() {
        val result = InputValidator.validateUsername("user@name")
        assertFalse(result.isValid)
        assertNotNull(result.errorMessage)
    }

    @Test
    fun `validateUsername with chinese chars returns Invalid`() {
        val result = InputValidator.validateUsername("用户名")
        assertFalse(result.isValid)
        assertNotNull(result.errorMessage)
    }

    @Test
    fun `validateUsername blank returns Invalid`() {
        val result = InputValidator.validateUsername("   ")
        assertFalse(result.isValid)
        assertNotNull(result.errorMessage)
    }

    // ===== Password Validation Tests =====
    
    @Test
    fun `validatePassword valid password returns Valid`() {
        val result = InputValidator.validatePassword("password123")
        assertTrue(result.isValid)
    }

    @Test
    fun `validatePassword too short returns Invalid`() {
        val result = InputValidator.validatePassword("12345")
        assertFalse(result.isValid)
        assertTrue(result.errorMessage!!.contains("6"))
    }

    @Test
    fun `validatePassword too long returns Invalid`() {
        val result = InputValidator.validatePassword("a".repeat(33))
        assertFalse(result.isValid)
        assertTrue(result.errorMessage!!.contains("32"))
    }

    @Test
    fun `validatePassword exact min length returns Valid`() {
        val result = InputValidator.validatePassword("123456")
        assertTrue(result.isValid)
    }

    // ===== Nickname Validation Tests =====
    
    @Test
    fun `validateNickname valid nickname returns Valid`() {
        val result = InputValidator.validateNickname("用户昵称")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateNickname too long returns Invalid`() {
        val result = InputValidator.validateNickname("a".repeat(21))
        assertFalse(result.isValid)
    }

    @Test
    fun `validateNickname blank returns Invalid`() {
        val result = InputValidator.validateNickname("")
        assertFalse(result.isValid)
    }

    // ===== Playlist Name Validation Tests =====
    
    @Test
    fun `validatePlaylistName valid name returns Valid`() {
        val result = InputValidator.validatePlaylistName("我的音乐")
        assertTrue(result.isValid)
    }

    @Test
    fun `validatePlaylistName too long returns Invalid`() {
        val result = InputValidator.validatePlaylistName("a".repeat(51))
        assertFalse(result.isValid)
    }

    // ===== Playlist Description Validation Tests =====
    
    @Test
    fun `validatePlaylistDescription empty returns Valid`() {
        val result = InputValidator.validatePlaylistDescription("")
        assertTrue(result.isValid)
    }

    @Test
    fun `validatePlaylistDescription too long returns Invalid`() {
        val result = InputValidator.validatePlaylistDescription("a".repeat(201))
        assertFalse(result.isValid)
    }

    // ===== Base URL Validation Tests =====
    
    @Test
    fun `validateBaseUrl valid http url returns Valid`() {
        val result = InputValidator.validateBaseUrl("http://example.com/")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateBaseUrl valid https url returns Valid`() {
        val result = InputValidator.validateBaseUrl("https://example.com:8080/")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateBaseUrl without protocol returns Invalid`() {
        val result = InputValidator.validateBaseUrl("example.com/")
        assertFalse(result.isValid)
        assertTrue(result.errorMessage!!.contains("http://"))
    }

    @Test
    fun `validateBaseUrl without trailing slash returns Invalid`() {
        val result = InputValidator.validateBaseUrl("http://example.com")
        assertFalse(result.isValid)
        assertTrue(result.errorMessage!!.contains("/"))
    }

    @Test
    fun `validateBaseUrl blank returns Invalid`() {
        val result = InputValidator.validateBaseUrl("")
        assertFalse(result.isValid)
    }

    // ===== Extension Function Tests =====
    
    @Test
    fun `limitLength returns same string when under limit`() {
        val result = "hello".limitLength(10)
        assertEquals("hello", result)
    }

    @Test
    fun `limitLength truncates string when over limit`() {
        val result = "hello world".limitLength(5)
        assertEquals("hello", result)
    }

    @Test
    fun `filterUsernameChars removes invalid characters`() {
        val result = "user@name#123!_test".filterUsernameChars()
        assertEquals("username123_test", result)
    }

    @Test
    fun `filterUsernameChars removes chinese characters`() {
        val result = "user用户name".filterUsernameChars()
        assertEquals("username", result)
    }
}
