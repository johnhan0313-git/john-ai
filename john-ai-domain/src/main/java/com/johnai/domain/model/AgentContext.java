package com.johnai.domain.model;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * 领域级 Agent 上下文：业务可扩展的元数据，不绑定具体 LLM SDK。
 */
public final class AgentContext {

  private final String sessionId;
  private final String tenantId;
  private final Map<String, String> attributes;

  public AgentContext(String sessionId, String tenantId, Map<String, String> attributes) {
    this.sessionId = Objects.requireNonNull(sessionId, "sessionId");
    this.tenantId = tenantId;
    this.attributes = attributes == null
        ? Collections.emptyMap()
        : Collections.unmodifiableMap(attributes);
  }

  public String getSessionId() {
    return sessionId;
  }

  public String getTenantId() {
    return tenantId;
  }

  public Map<String, String> getAttributes() {
    return attributes;
  }
}
