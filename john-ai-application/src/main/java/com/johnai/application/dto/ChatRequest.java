package com.johnai.application.dto;

import com.johnai.domain.model.AgentContext;

public record ChatRequest(AgentContext context, String userMessage) {
}
