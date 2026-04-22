package com.johnai.domain.capability;

import java.util.Map;
import java.util.Set;

/**
 * 业务包贡献的可调用工具（纯领域契约，不依赖 Spring AI 类型）。
 */
public interface ToolContribution {

  String name();

  String description();

  /**
   * 简单键入参数名集合；复杂 JSON 可用单参数 "payload" 传字符串再自行解析。
   */
  Set<String> argumentNames();

  String run(Map<String, String> args);
}
