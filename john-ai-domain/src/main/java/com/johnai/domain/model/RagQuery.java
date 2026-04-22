package com.johnai.domain.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * RAG 检索需求（领域对象）；具体向量库与分块策略由基础设施实现。
 */
public final class RagQuery {

  private final String userQuestion;
  private final List<String> metadataFilters;
  private final int topK;

  public RagQuery(String userQuestion, List<String> metadataFilters, int topK) {
    this.userQuestion = Objects.requireNonNull(userQuestion, "userQuestion");
    this.metadataFilters = metadataFilters == null
        ? Collections.emptyList()
        : List.copyOf(metadataFilters);
    this.topK = topK <= 0 ? 4 : topK;
  }

  public String getUserQuestion() {
    return userQuestion;
  }

  public List<String> getMetadataFilters() {
    return metadataFilters;
  }

  public int getTopK() {
    return topK;
  }
}
