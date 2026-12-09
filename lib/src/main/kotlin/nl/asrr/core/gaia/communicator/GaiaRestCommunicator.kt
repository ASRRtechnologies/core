package nl.asrr.core.gaia.communicator

import nl.asrr.core.gaia.dto.CreateApplication
import nl.asrr.core.gaia.dto.NodeUpdate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.postForEntity
import java.time.Duration

/**
 * Bounded timeouts: the heartbeat runs on Spring's shared scheduler thread, so a request that
 * never answers stalls every other `@Scheduled` job in the app. Zeus, 9 Dec 2026: a heartbeat
 * PUT without a read timeout hung at 08:47 UTC and Gaia showed the API as down while it served.
 */
class GaiaRestCommunicator(
    private val baseUrl: String = "https://gaia.kube.asrr.nl/api/v1",
    connectTimeout: Duration = Duration.ofSeconds(5),
    readTimeout: Duration = Duration.ofSeconds(10),
) {
    private val restTemplate = RestTemplate(SimpleClientHttpRequestFactory().apply {
        setConnectTimeout(connectTimeout)
        setReadTimeout(readTimeout)
    })

    fun registerApplication(creation: CreateApplication) {
        try {
            restTemplate.postForEntity<Any>("$baseUrl/application/create", creation)
        } catch (_: Exception) {
            // ignore
        }
    }

    fun updateNode(update: NodeUpdate) = try {
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val entity = HttpEntity<NodeUpdate>(update, headers)
        restTemplate.put("$baseUrl/application/update-node", entity)
    } catch (_: Exception) {
        // ignore
    }
}
