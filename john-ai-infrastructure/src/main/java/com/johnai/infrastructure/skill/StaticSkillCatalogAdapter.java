package com.johnai.infrastructure.skill;

import com.johnai.domain.model.SkillDefinition;
import com.johnai.domain.port.SkillCatalogPort;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 静态/配置型技能表；可扩展为从 DB 或远程加载。
 */
public class StaticSkillCatalogAdapter implements SkillCatalogPort {

  private final Map<String, SkillDefinition> byId;

  public StaticSkillCatalogAdapter(List<SkillDefinition> skills) {
    this.byId = (skills == null ? List.<SkillDefinition>of() : skills).stream()
        .collect(Collectors.toMap(SkillDefinition::getId, s -> s, (a, b) -> a, ConcurrentHashMap::new));
  }

  @Override
  public List<SkillDefinition> list() {
    return List.copyOf(byId.values());
  }

  @Override
  public Optional<SkillDefinition> findById(String id) {
    return Optional.ofNullable(byId.get(id));
  }
}
