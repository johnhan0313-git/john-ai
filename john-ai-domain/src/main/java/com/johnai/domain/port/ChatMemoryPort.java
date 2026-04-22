package com.johnai.domain.port;

import com.johnai.domain.model.AgentContext;
import com.johnai.domain.model.ChatMessageRecord;

import java.util.List;

/**
 * 对话记忆：可替换为 JDBC / Redis / 向量等实现。
 */
public interface ChatMemoryPort {

  void append(AgentContext context, ChatMessageRecord message);

  List<ChatMessageRecord> recent(AgentContext context, int maxMessages);
}
