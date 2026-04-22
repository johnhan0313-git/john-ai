package com.johnai.infrastructure.llm;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 无真实 API Key 时用于本地联调；生产环境应关闭并启用 DashScope / 其他 {@link ChatModel}。
 */
public class StubChatModel implements ChatModel {

  @Override
  public ChatResponse call(Prompt prompt) {
    String in = extractLastUserText(prompt);
    String out = "[stub-llm] 未配置有效大模型。最后用户输入："
        + (StringUtils.hasText(in) ? in : "(empty)");
    return new ChatResponse(List.of(new Generation(new AssistantMessage(out))));
  }

  private static String extractLastUserText(Prompt prompt) {
    if (prompt == null || prompt.getInstructions() == null) {
      return "";
    }
    return prompt.getInstructions()
        .stream()
        .filter(m -> m.getMessageType() != null && m.getMessageType().name().equals("USER"))
        .map(m -> m.getText() == null ? "" : m.getText())
        .collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
          if (list.isEmpty()) {
            return "";
          }
          return list.get(list.size() - 1);
        }));
  }
}
