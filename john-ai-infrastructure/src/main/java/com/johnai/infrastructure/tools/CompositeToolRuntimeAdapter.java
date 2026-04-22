package com.johnai.infrastructure.tools;

import com.johnai.domain.capability.ToolContribution;
import com.johnai.domain.port.ToolRuntimePort;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
/**
 * 将业务包注册的 {@link ToolContribution} 暴露为统一工具入口；可在此合并 MCP/远程工具。
 */
public class CompositeToolRuntimeAdapter implements ToolRuntimePort {

  private final Map<String, ToolContribution> tools = new ConcurrentHashMap<>();

  public CompositeToolRuntimeAdapter(List<ToolContribution> contributions) {
    if (contributions != null) {
      for (ToolContribution t : contributions) {
        if (t != null && StringUtils.hasText(t.name())) {
          tools.put(t.name(), t);
        }
      }
    }
  }

  @Override
  public String invoke(String toolName, Map<String, String> args) {
    ToolContribution t = tools.get(toolName);
    if (t == null) {
      return "Unknown tool: " + toolName;
    }
    return t.run(args == null ? Map.of() : args);
  }

  @Override
  public Set<String> listToolNames() {
    return new HashSet<>(tools.keySet());
  }
}
