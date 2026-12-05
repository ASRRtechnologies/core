package nl.asrr.core.auth.dto

import jakarta.validation.constraints.NotBlank

/**
 * The refresh token, sent in a request body. In the URL path it ends up in ingress, proxy and APM
 * logs, where anyone reading them could mint access tokens with it.
 */
data class RefreshTokenRequest(
    @field:NotBlank
    val refreshToken: String
)
