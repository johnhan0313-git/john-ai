package com.johnai.web;

import com.johnai.application.dto.ChatRequest;
import com.johnai.application.rag.RunRagAugmentedChatUseCase;
import com.johnai.domain.model.AgentContext;
import com.johnai.domain.port.McpBridgePort;
import com.johnai.domain.port.ToolRuntimePort;
import com.johnai.application.agent.RunAgentChatUseCase;
import com.johnai.application.workflow.RunDomainWorkflowUseCase;
import com.johnai.domain.model.WorkflowId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/ai")
public class ChatController {

  private final RunRagAugmentedChatUseCase ragChat;
  private final RunAgentChatUseCase directChat;
  private final RunDomainWorkflowUseCase workflow;
  private final ToolRuntimePort tools;
  private final McpBridgePort mcp;

  public ChatController(RunRagAugmentedChatUseCase ragChat, RunAgentChatUseCase directChat, RunDomainWorkflowUseCase workflow,
      ToolRuntimePort tools, McpBridgePort mcp) {
    this.ragChat = ragChat;
    this.directChat = directChat;
    this.workflow = workflow;
    this.tools = tools;
    this.mcp = mcp;
  }

  @PostMapping("/chat")
  public Map<String, String> chat(@RequestBody ChatHttpRequest body) {
    AgentContext ctx = new AgentContext(body.sessionId() == null ? "default" : body.sessionId(), body.tenantId(), body.attributes());
    if (body.useRag() == null || body.useRag()) {
      return Map.of("reply", ragChat.handle(new ChatRequest(ctx, body.message()), body.ragTopK() == null ? 4 : body.ragTopK()).reply());
    }
    return Map.of("reply", directChat.handle(new ChatRequest(ctx, body.message())).reply());
  }

  @GetMapping("/tools")
  public Set<String> tools() {
    return tools.listToolNames();
  }

  @GetMapping("/mcp/tools")
  public List<String> mcpTools() {
    return mcp.listRemoteToolNames();
  }

  @PostMapping("/workflow/run")
  public Map<String, String> runWorkflow(@RequestBody WorkflowHttpRequest body) {
    return Map.of("result", workflow.run(new WorkflowId(body.workflowId()), body.inputs() == null ? Map.of() : body.inputs()));
  }

  public record ChatHttpRequest(String sessionId, String tenantId, Map<String, String> attributes, String message, Boolean useRag,
      Integer ragTopK) {
  }

  public record WorkflowHttpRequest(String workflowId, Map<String, String> inputs) {
  }
}
