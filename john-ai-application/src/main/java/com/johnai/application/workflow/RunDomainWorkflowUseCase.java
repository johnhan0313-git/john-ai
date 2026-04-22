package com.johnai.application.workflow;

import com.johnai.domain.model.WorkflowId;
import com.johnai.domain.port.WorkflowRunPort;

import java.util.Map;

public class RunDomainWorkflowUseCase {

  private final WorkflowRunPort engine;

  public RunDomainWorkflowUseCase(WorkflowRunPort engine) {
    this.engine = engine;
  }

  public String run(WorkflowId id, Map<String, String> inputs) {
    return engine.run(id, inputs);
  }
}
