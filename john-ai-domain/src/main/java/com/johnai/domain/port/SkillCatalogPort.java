package com.johnai.domain.port;

import com.johnai.domain.model.SkillDefinition;

import java.util.List;
import java.util.Optional;

/**
 * 聚合来自 classpath、数据库、MCP 等的技能定义。
 */
public interface SkillCatalogPort {

  List<SkillDefinition> list();

  Optional<SkillDefinition> findById(String id);
}
