package com.johnai.domain.port;

import java.util.Map;
import java.util.Set;

/**
 * 领域可调用工具的统一抽象；底层可映射为 Spring AI Function、MCP tools 等。
 */
public interface ToolRuntimePort {

  String invoke(String toolName, Map<String, String> args);

  Set<String> listToolNames();
}
