package com.johnai.infrastructure.memory;

import com.johnai.domain.model.AgentContext;
import com.johnai.domain.model.ChatMessageRecord;
import com.johnai.domain.port.ChatMemoryPort;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * 进程内记忆；可替换为基于 Spring AI JdbcChatMemoryRepository 等的实现。
 */
public class InMemoryChatMemoryAdapter implements ChatMemoryPort {

  private final Map<String, Deque<ChatMessageRecord>> store = new ConcurrentHashMap<>();

  @Override
  public void append(AgentContext context, ChatMessageRecord message) {
    Deque<ChatMessageRecord> d = store.computeIfAbsent(context.getSessionId(), k -> new ConcurrentLinkedDeque<>());
    d.addLast(message);
  }

  @Override
  public List<ChatMessageRecord> recent(AgentContext context, int maxMessages) {
    Deque<ChatMessageRecord> d = store.get(context.getSessionId());
    if (d == null || d.isEmpty()) {
      return List.of();
    }
    int n = Math.min(maxMessages, d.size());
    List<ChatMessageRecord> all = new ArrayList<>(d);
    int from = Math.max(0, all.size() - n);
    return Collections.unmodifiableList(all.subList(from, all.size()));
  }
}
