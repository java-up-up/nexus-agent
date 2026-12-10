# Floo MCP Client Example

A Spring AI MCP client sample, modeled on `ai-example-spring-ai-office-mcp-client`, that connects a Nexus Agent to a remote MCP server instead of a local one: the [Floo](https://getfloo.com) MCP server.

Floo lets you build and run production web apps with your agent: hosting, Postgres, auth, scheduled jobs and storage, managed through MCP. Its MCP server is hosted, so there is no server module to build or start in this example. Floo offers a 7-day free trial.

- Endpoint: `https://api.getfloo.com/mcp` (Streamable HTTP)
- Auth: OAuth, or `Authorization: Bearer <key>` with your Floo API key
- Tools: 40 tools for creating apps, deploying, managing Postgres, auth, scheduled jobs, storage, secrets and logs
- Docs: https://getfloo.com/docs/guides/mcp

## Configuration

`src/main/resources/application.yaml` declares the connection in the same `streamable-http` shape as the office example, with the Floo URL, the `/mcp` endpoint, and the key read from an environment variable:

```yaml
spring:
  ai:
    mcp:
      client:
        streamable-http:
          connections:
            floo:
              url: https://api.getfloo.com
              endpoint: /mcp
              headers:
                Authorization: Bearer ${FLOO_KEY}
```

## Run

```bash
export FLOO_KEY=<your Floo API key>
export SILICONFLOW_API_KEY=<your model provider key>
mvn -f ai-example/ai-example-mcp/ai-example-spring-ai-floo-mcp-client/pom.xml spring-boot:run
```

The client runs on port 7093. At startup it discovers the Floo tools and registers them with the chat model (see `ExampleSpringAiFlooMcpClientApplication`, which mirrors `AssistantService` in the office client). Then ask the assistant to use them:

```bash
curl -X POST http://localhost:7093/api/assistant/chat \
  -H 'Content-Type: application/json' \
  -d '{"message": "List my Floo apps and show the latest deploy status for each one."}'
```

> Note: this module is not yet listed in the `<modules>` of `ai-example-mcp/pom.xml`; run it with the `-f` path above, or add `<module>ai-example-spring-ai-floo-mcp-client</module>` there to build it with the reactor. A live run needs a real `FLOO_KEY`; without one the MCP handshake fails at startup, which is expected.
