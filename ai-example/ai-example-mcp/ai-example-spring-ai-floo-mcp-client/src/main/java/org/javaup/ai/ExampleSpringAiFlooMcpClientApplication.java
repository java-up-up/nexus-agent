package org.javaup.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Spring AI MCP client example for the remote Floo MCP server.
 *
 * <p>Unlike the office example, there is no local MCP server to start: Floo
 * hosts the server at https://api.getfloo.com/mcp (Streamable HTTP). The
 * client discovers Floo's tools at startup and hands them to the chat model,
 * so a Nexus Agent conversation can create and manage production web apps
 * (hosting, Postgres, auth, scheduled jobs and storage) through MCP.
 * Authentication is a Floo API key sent as a Bearer token; see
 * application.yaml (FLOO_KEY environment variable).
 */
@SpringBootApplication
public class ExampleSpringAiFlooMcpClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExampleSpringAiFlooMcpClientApplication.class, args);
    }

    /**
     * Builds a ChatClient with every tool discovered from the Floo MCP
     * server, mirroring AssistantService in the office MCP client example.
     */
    @Bean
    public ChatClient flooChatClient(ChatModel chatModel,
                                     SyncMcpToolCallbackProvider toolCallbackProvider) {
        ToolCallback[] toolCallbacks = toolCallbackProvider.getToolCallbacks();
        return ChatClient.builder(chatModel)
                .defaultToolCallbacks(toolCallbacks)
                .build();
    }

    @RestController
    @RequestMapping("/api/assistant")
    static class FlooAssistantController {

        private final ChatClient flooChatClient;

        FlooAssistantController(ChatClient flooChatClient) {
            this.flooChatClient = flooChatClient;
        }

        @PostMapping("/chat")
        public ChatResponse chat(@RequestBody ChatRequest request) {
            String reply = flooChatClient.prompt()
                    .user(request.message())
                    .call()
                    .content();
            return new ChatResponse(reply);
        }

        public record ChatRequest(String message) {
        }

        public record ChatResponse(String reply) {
        }
    }
}
