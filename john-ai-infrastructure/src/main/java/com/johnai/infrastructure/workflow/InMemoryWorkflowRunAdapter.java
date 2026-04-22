package com.johnai.infrastructure.workflow;

import com.johnai.domain.model.WorkflowId;
import com.johnai.domain.port.WorkflowRunPort;
import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 可注册简单字符串变换链；可替换为 Spring AI Alibaba Graph 引擎适配器。
 */
public class InMemoryWorkflowRunAdapter implements WorkflowRunPort {

  @FunctionalInterface
  public interface Step {
    String apply(String input, Map<String, String> inputMap);
  }

  private final Map<String, java.util.List<Step>> steps = new ConcurrentHashMap<>();

  public void register(String id, java.util.List<Step> s) {
    if (StringUtils.hasText(id) && s != null) {
      steps.put(id, java.util.List.copyOf(s));
    }
  }

  @Override
  public String run(WorkflowId workflowId, Map<String, String> inputs) {
    var chain = steps.get(workflowId.getValue());
    if (chain == null) {
      return "Unknown workflow: " + workflowId.getValue();
    }
    String acc = joinInputs(inputs);
    for (Step step : chain) {
      acc = step.apply(acc, inputs == null ? Map.of() : inputs);
    }
    return acc;
  }

  private static String joinInputs(Map<String, String> inputs) {
    if (inputs == null || inputs.isEmpty()) {
      return "";
    }
    return inputs.entrySet()
        .stream()
        .map(e -> e.getKey().toLowerCase(Locale.ROOT) + "=" + e.getValue())
        .collect(Collectors.joining(";"));
  }
}
