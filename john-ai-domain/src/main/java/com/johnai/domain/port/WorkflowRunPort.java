package com.johnai.domain.port;

import com.johnai.domain.model.WorkflowId;

import java.util.Map;

/**
 * 工作流/Graph 执行端口。可接 Spring AI Alibaba graph、自研状态机等。
 */
public interface WorkflowRunPort {

  String run(WorkflowId workflowId, Map<String, String> inputs);
}
