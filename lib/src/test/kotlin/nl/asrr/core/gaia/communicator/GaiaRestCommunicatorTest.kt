package nl.asrr.core.gaia.communicator

import nl.asrr.core.gaia.dto.NodeUpdate
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.ServerSocket
import java.time.Duration
import kotlin.concurrent.thread

class GaiaRestCommunicatorTest {

    @Test
    fun `a Gaia that accepts but never answers does not hang the heartbeat`() {
        ServerSocket(0).use { server ->
            val held = mutableListOf<java.net.Socket>()
            thread(isDaemon = true) { runCatching { while (true) held += server.accept() } }
            val communicator = GaiaRestCommunicator(
                baseUrl = "http://127.0.0.1:${server.localPort}",
                readTimeout = Duration.ofMillis(300),
            )
            val started = System.nanoTime()
            communicator.updateNode(NodeUpdate("ASRR", "zeus", "Zeus API", "node", "node"))
            val elapsed = Duration.ofNanos(System.nanoTime() - started)
            assertTrue(elapsed < Duration.ofSeconds(5), "updateNode took $elapsed")
            held.forEach { it.close() }
        }
    }
}
