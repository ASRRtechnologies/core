package nl.asrr.core.auth.service

import nl.asrr.core.auth.dto.AuthResponse
import nl.asrr.core.auth.dto.LoginRequest
import nl.asrr.core.auth.jwt.JwtTokenUtil
import nl.asrr.core.auth.model.BasicUser
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken

abstract class GenericAuthService<T : BasicUser>(
    private val authenticationManager: AuthenticationManager,
    private val jwtTokenUtil: JwtTokenUtil,
    private val refreshTokenService: GenericRefreshTokenService<T>
) {
    @Suppress("UNCHECKED_CAST")
    open fun login(request: LoginRequest): ResponseEntity<AuthResponse> {
        return try {
            val authentication =
                authenticationManager.authenticate(UsernamePasswordAuthenticationToken(request.username, request.password))

            val user = authentication.principal as T

            val (accessToken, accessExpires) = jwtTokenUtil.generateAccessToken(user)
            val refreshToken = refreshTokenService.generateRefreshToken(user)

            ResponseEntity.ok(
                AuthResponse(
                    user.id,
                    user.username,
                    accessToken,
                    refreshToken.token,
                    accessExpires
                )
            )
        } catch (ex: BadCredentialsException) {
            ResponseEntity(HttpStatus.UNAUTHORIZED)
        }
    }

    /**
     * Revokes the refresh token, on the token alone: no signed-in user is needed, so a client whose
     * access token has run out can still end its session. Unknown tokens are a no-op.
     */
    open fun logout(refreshToken: String): ResponseEntity<Void> {
        refreshTokenService.revoke(refreshToken)
        return ResponseEntity<Void>(HttpStatus.NO_CONTENT)
    }
}
