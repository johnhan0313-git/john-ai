package com.johnai.domain.port;

import com.johnai.domain.model.AgentContext;

import java.util.List;

/**
 * 出站端口：大模型对话。具体 ChatModel/Agent 链路由基础设施适配。
 */
public interface AgentLlmPort {

  String complete(AgentContext context, String systemPrompt, List<ChatTurn> history, String userMessage);

  record ChatTurn(String role, String content) {
  }
}
