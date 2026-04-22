package com.johnai.domain.model;

import java.util.Collections;
import java.util.Set;
import java.util.Objects;

/**
 * Skill：可加载的领域能力描述。具体加载（文件/MCP/远程）由基础设施与业务插件提供。
 */
public final class SkillDefinition {

  private final String id;
  private final String title;
  private final String content;
  private final Set<String> tags;

  public SkillDefinition(String id, String title, String content, Set<String> tags) {
    this.id = Objects.requireNonNull(id, "id");
    this.title = title == null ? id : title;
    this.content = content == null ? "" : content;
    this.tags = tags == null ? Set.of() : Collections.unmodifiableSet(Set.copyOf(tags));
  }

  public String getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getContent() {
    return content;
  }

  public Set<String> getTags() {
    return tags;
  }
}
