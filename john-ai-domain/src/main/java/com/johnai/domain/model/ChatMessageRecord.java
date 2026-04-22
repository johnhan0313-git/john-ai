package com.johnai.domain.model;

import java.time.Instant;
import java.util.Objects;

public final class ChatMessageRecord {

  public enum Role {
    USER, ASSISTANT, SYSTEM, TOOL
  }

  private final Role role;
  private final String content;
  private final Instant at;

  public ChatMessageRecord(Role role, String content, Instant at) {
    this.role = Objects.requireNonNull(role, "role");
    this.content = content == null ? "" : content;
    this.at = at == null ? Instant.now() : at;
  }

  public Role getRole() {
    return role;
  }

  public String getContent() {
    return content;
  }

  public Instant getAt() {
    return at;
  }
}
