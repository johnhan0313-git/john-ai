package com.johnai.capability;

import com.johnai.domain.capability.ToolContribution;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * 业务侧工具扩展示例：新增业务包时按同样方式增加 {@link ToolContribution} Bean 即可注册。
 */
@Component
public class DemoToolContribution implements ToolContribution {

  @Override
  public String name() {
    return "demo.ping";
  }

  @Override
  public String description() {
    return "回显入参中的 text。";
  }

  @Override
  public Set<String> argumentNames() {
    return Set.of("text");
  }

  @Override
  public String run(Map<String, String> args) {
    return "pong: " + (args == null ? "" : args.getOrDefault("text", ""));
  }
}
