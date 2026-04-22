package com.johnai.infrastructure.llm;

import com.johnai.domain.model.AgentContext;
import com.johnai.domain.port.AgentLlmPort;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * 将领域 {@link AgentLlmPort} 接到 Spring AI {@link ChatModel}（可与 DashScope、OpenAI 等自动配置共存）。
 */
public class SpringAiAgentLlmAdapter implements AgentLlmPort {

  private final ChatModel chatModel;

  public SpringAiAgentLlmAdapter(ChatModel chatModel) {
    this.chatModel = Objects.requireNonNull(chatModel, "chatModel");
  }

  @Override
  public String complete(AgentContext context, String systemPrompt, List<ChatTurn> history, String userMessage) {
    List<Message> messages = new ArrayList<>();
    messages.add(new SystemMessage(systemPrompt == null ? "" : systemPrompt));
    for (ChatTurn t : history) {
      String r = t.role() == null ? "user" : t.role().toLowerCase(Locale.ROOT);
      if ("assistant".equals(r)) {
        messages.add(new AssistantMessage(t.content() == null ? "" : t.content()));
      } else {
        messages.add(new UserMessage(t.content() == null ? "" : t.content()));
      }
    }
    messages.add(new UserMessage(userMessage == null ? "" : userMessage));
    Prompt prompt = new Prompt(messages);
    ChatResponse response = chatModel.call(prompt);
    if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
      return "";
    }
    return response.getResult().getOutput().getText();
  }
}
