package com.johnai.infrastructure.mcp;

import com.johnai.domain.port.McpBridgePort;

import java.util.List;
import java.util.Map;

/**
 * 占位：接入 MCP 时可替换为使用 Spring AI MCP Client 的实现。
 */
public class NoOpMcpBridgeAdapter implements McpBridgePort {

  @Override
  public List<String> listRemoteToolNames() {
    return List.of();
  }

  @Override
  public String call(String toolName, Map<String, String> arguments) {
    return "MCP 未配置或尚未连接，工具: " + toolName;
  }
}
