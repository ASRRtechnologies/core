package nl.asrr.core.auth.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import nl.asrr.core.auth.dto.AuthResponse
import nl.asrr.core.auth.dto.LoginRequest
import nl.asrr.core.auth.dto.RefreshTokenRequest
import nl.asrr.core.auth.model.BasicUser
import nl.asrr.core.auth.model.RefreshToken
import nl.asrr.core.auth.service.GenericAuthService
import nl.asrr.core.auth.service.GenericRefreshTokenService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping

@Tag(name = "Auth", description = "API for authentication")
@RequestMapping("/auth")
abstract class GenericAuthController<T : BasicUser>(
    private val authService: GenericAuthService<T>,
    private val refreshTokenService: GenericRefreshTokenService<T>
) {
    @PostMapping("/login")
    @Operation(description = "Given a login request, attempts to log in a user")
    open fun login(@RequestBody @Valid request: LoginRequest): ResponseEntity<AuthResponse> {
        return authService.login(request)
    }

    /**
     * Revokes the refresh token in the body. Needs no access token: a client whose access token has
     * run out must still be able to end its session. Add `/auth/logout` to the app's public paths.
     */
    @PostMapping("/logout")
    @Operation(description = "Given a refresh token in the request body, revokes it and ends its session")
    open fun logoutSession(@RequestBody @Valid request: RefreshTokenRequest): ResponseEntity<Void> {
        return authService.logout(request.refreshToken)
    }

    /** Rotates the refresh token in the body. Add `/auth/refresh` to the app's public paths. */
    @PostMapping("/refresh")
    @Operation(description = "Given a refresh token in the request body, refreshes access and refresh tokens for the corresponding user")
    open fun refreshSession(@RequestBody @Valid request: RefreshTokenRequest): ResponseEntity<AuthResponse> {
        return refreshTokenService.refresh(request.refreshToken)
    }

    /** Puts the refresh token in the URL, and so in access logs: use `POST /auth/logout`. */
    @GetMapping("/logout/{refreshToken}")
    @Operation(description = "Deprecated: use POST /auth/logout. Given a refreshToken, revokes it", deprecated = true)
    open fun logout(@PathVariable refreshToken: String): ResponseEntity<Void> {
        return authService.logout(refreshToken)
    }

    /** Puts the refresh token in the URL, and so in access logs: use `POST /auth/refresh`. */
    @GetMapping("/refresh/{refreshToken}")
    @Operation(description = "Deprecated: use POST /auth/refresh. Given a refresh token, refreshes access and refresh tokens", deprecated = true)
    open fun refresh(@PathVariable refreshToken: String): ResponseEntity<AuthResponse> {
        return refreshTokenService.refresh(refreshToken)
    }

    @GetMapping("/refresh/find-all")
    @Operation(description = "Lists all refresh tokens")
    open fun findAllRefreshTokens(): ResponseEntity<List<RefreshToken>> {
        return refreshTokenService.findAll()
    }
}
