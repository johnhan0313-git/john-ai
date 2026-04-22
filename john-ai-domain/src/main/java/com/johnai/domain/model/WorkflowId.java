package com.johnai.domain.model;

import java.util.Objects;

public final class WorkflowId {

  private final String value;

  public WorkflowId(String value) {
    this.value = Objects.requireNonNull(value, "value");
  }

  public String getValue() {
    return value;
  }

  @Override
  public String toString() {
    return value;
  }
}
