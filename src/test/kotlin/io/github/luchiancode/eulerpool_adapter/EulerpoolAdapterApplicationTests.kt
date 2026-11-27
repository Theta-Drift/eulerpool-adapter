package io.github.luchiancode.eulerpool_adapter

import io.modelcontextprotocol.server.McpSyncServer
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import kotlin.test.assertEquals

@SpringBootTest
@ActiveProfiles("no-db")
internal class EulerpoolAdapterApplicationTests @Autowired constructor(private val mcpServer: McpSyncServer) {
    @Test
    fun `MCP tools are available without a database`() {
        assertEquals(
            setOf("get_quotes", "get_market_news", "search_news_by_ticker"),
            mcpServer.listTools().map { it.name() }.toSet(),
        )
    }
}
