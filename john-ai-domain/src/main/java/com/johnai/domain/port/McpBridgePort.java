package com.johnai.domain.port;

import java.util.List;
import java.util.Map;

/**
 * 与 Model Context Protocol 的桥接：列出远端工具、转发调用。实现侧通常委托 Spring AI MCP client。
 */
public interface McpBridgePort {

  List<String> listRemoteToolNames();

  String call(String toolName, Map<String, String> arguments);
}
