package com.johnai.application.rag;

import com.johnai.application.dto.ChatRequest;
import com.johnai.application.dto.ChatResult;
import com.johnai.application.agent.RunAgentChatUseCase;

/**
 * 在代理对话前拼入 RAG 背景（应用服务组合，不修改领域端口签名）。
 */
public class RunRagAugmentedChatUseCase {

  private final BuildRagContextUseCase rag;
  private final RunAgentChatUseCase agent;

  public RunRagAugmentedChatUseCase(BuildRagContextUseCase rag, RunAgentChatUseCase agent) {
    this.rag = rag;
    this.agent = agent;
  }

  public ChatResult handle(ChatRequest request, int ragTopK) {
    String ctx = rag.buildForQuestion(request.userMessage(), ragTopK);
    String message = request.userMessage();
    if (!ctx.isEmpty()) {
      message = "Context from knowledge base:\n" + ctx + "\n\nUser question:\n" + message;
    }
    return agent.handle(new ChatRequest(request.context(), message));
  }
}
