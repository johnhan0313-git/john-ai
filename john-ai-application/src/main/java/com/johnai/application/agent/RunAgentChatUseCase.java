package com.johnai.application.agent;

import com.johnai.application.dto.ChatRequest;
import com.johnai.application.dto.ChatResult;
import com.johnai.domain.model.AgentContext;
import com.johnai.domain.model.ChatMessageRecord;
import com.johnai.domain.model.SkillDefinition;
import com.johnai.domain.port.AgentLlmPort;
import com.johnai.domain.port.ChatMemoryPort;
import com.johnai.domain.port.SkillCatalogPort;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 编排：记忆 →（可选）技能系统提示 → LLM
 */
public class RunAgentChatUseCase {

  private static final int MEMORY_WINDOW = 20;

  private final AgentLlmPort llm;
  private final ChatMemoryPort memory;
  private final SkillCatalogPort skills;
  private final String baseSystemPrompt;

  public RunAgentChatUseCase(AgentLlmPort llm, ChatMemoryPort memory, SkillCatalogPort skills, String baseSystemPrompt) {
    this.llm = llm;
    this.memory = memory;
    this.skills = skills;
    this.baseSystemPrompt = baseSystemPrompt == null ? "You are a helpful assistant." : baseSystemPrompt;
  }

  public ChatResult handle(ChatRequest request) {
    AgentContext ctx = request.context();
    List<ChatMessageRecord> recent = memory.recent(ctx, MEMORY_WINDOW);
    List<AgentLlmPort.ChatTurn> history = recent.stream()
        .map(m -> new AgentLlmPort.ChatTurn(m.getRole().name().toLowerCase(), m.getContent()))
        .collect(Collectors.toList());

    String system = buildSystemPrompt();
    String reply = llm.complete(ctx, system, history, request.userMessage());

    memory.append(ctx, new ChatMessageRecord(ChatMessageRecord.Role.USER, request.userMessage(), null));
    memory.append(ctx, new ChatMessageRecord(ChatMessageRecord.Role.ASSISTANT, reply, null));

    return new ChatResult(reply);
  }

  private String buildSystemPrompt() {
    List<SkillDefinition> all = skills.list();
    if (all.isEmpty()) {
      return baseSystemPrompt;
    }
    StringBuilder sb = new StringBuilder(baseSystemPrompt);
    sb.append("\n\n# Available skills (id -> excerpt)\n");
    for (SkillDefinition s : all) {
      String excerpt = s.getContent().length() > 400
          ? s.getContent().substring(0, 400) + "…"
          : s.getContent();
      sb.append("- ").append(s.getId()).append(": ").append(excerpt).append("\n");
    }
    return sb.toString();
  }
}
