package nl.asrr.core.auth.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import nl.asrr.core.auth.jwt.JwtTokenUtil
import nl.asrr.core.auth.model.BasicUser
import nl.asrr.core.auth.model.RefreshToken
import nl.asrr.core.auth.repository.IBasicUserRepository
import nl.asrr.core.auth.repository.IRefreshTokenRepository
import nl.asrr.core.exceptions.NotFoundException
import nl.asrr.core.id.IdGenerator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import java.time.LocalDateTime

/**
 * Pentest (Workstreet, 02-12-2026, on Alpha): logout required a signed-in user, the web app sent
 * its logout without an access token, got a 401, and the session survived. Logging out works on the
 * refresh token alone: whoever holds it can already mint access tokens, so holding it is exactly
 * enough to give it up.
 */
class LogoutWithRefreshTokenTest {
    private val repository = mockk<IRefreshTokenRepository>(relaxed = true)
    private val refreshTokenService = RefreshTokenService(repository, mockk<IBasicUserRepository>(), mockk<JwtTokenUtil>(), mockk<IdGenerator>(), 2)
    private val authService = object : GenericAuthService<BasicUser>(mockk(), mockk(), refreshTokenService) {}

    @Test
    fun `logout without a signed-in user revokes the refresh token`() {
        SecurityContextHolder.clearContext()
        val token = RefreshToken("1", "user@user.nl", "refresh", LocalDateTime.now().plusDays(1))
        every { repository.findByToken("refresh") } returns token

        val response = authService.logout("refresh")

        assertEquals(HttpStatus.NO_CONTENT, response.statusCode)
        verify { repository.delete(token) }
    }

    @Test
    fun `logging out with an unknown token is a no-op`() {
        every { repository.findByToken("gone") } returns null

        assertEquals(HttpStatus.NO_CONTENT, authService.logout("gone").statusCode)
        verify(exactly = 0) { repository.delete(any()) }
    }

    @Test
    fun `an unknown token is not echoed back in the error`() {
        every { repository.findByToken("secret-token") } returns null

        val error = assertThrows<NotFoundException> { refreshTokenService.find("secret-token") }

        assertFalse(error.message!!.contains("secret-token"), "the token must not end up in logs or responses")
    }
}
