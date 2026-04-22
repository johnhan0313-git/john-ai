package com.johnai.domain.model;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public final class RagChunk {

  private final String id;
  private final String text;
  private final double score;
  private final Map<String, String> metadata;

  public RagChunk(String id, String text, double score, Map<String, String> metadata) {
    this.id = id;
    this.text = Objects.requireNonNull(text, "text");
    this.score = score;
    this.metadata = metadata == null
        ? Collections.emptyMap()
        : Map.copyOf(metadata);
  }

  public String getId() {
    return id;
  }

  public String getText() {
    return text;
  }

  public double getScore() {
    return score;
  }

  public Map<String, String> getMetadata() {
    return metadata;
  }
}
