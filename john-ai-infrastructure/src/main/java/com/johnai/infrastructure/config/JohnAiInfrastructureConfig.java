package com.johnai.infrastructure.config;

import com.johnai.application.agent.RunAgentChatUseCase;
import com.johnai.domain.capability.ToolContribution;
import com.johnai.domain.model.SkillDefinition;
import com.johnai.application.rag.BuildRagContextUseCase;
import com.johnai.application.rag.RunRagAugmentedChatUseCase;
import com.johnai.application.workflow.RunDomainWorkflowUseCase;
import com.johnai.domain.port.AgentLlmPort;
import com.johnai.domain.port.ChatMemoryPort;
import com.johnai.domain.port.McpBridgePort;
import com.johnai.domain.port.RagSearchPort;
import com.johnai.domain.port.SkillCatalogPort;
import com.johnai.domain.port.ToolRuntimePort;
import com.johnai.domain.port.WorkflowRunPort;
import com.johnai.infrastructure.llm.SpringAiAgentLlmAdapter;
import com.johnai.infrastructure.llm.StubChatModel;
import com.johnai.infrastructure.memory.InMemoryChatMemoryAdapter;
import com.johnai.infrastructure.mcp.NoOpMcpBridgeAdapter;
import com.johnai.infrastructure.rag.KeywordRagSearchAdapter;
import com.johnai.infrastructure.skill.StaticSkillCatalogAdapter;
import com.johnai.infrastructure.tools.CompositeToolRuntimeAdapter;
import com.johnai.infrastructure.workflow.InMemoryWorkflowRunAdapter;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * 基础设施 Bean 装配。业务可覆盖：提供自有 {@link ToolContribution}、{@link SkillDefinition} 等 {@link org.springframework.core.annotation.Order} 或 {@code @Primary} 实现。
 */
@Configuration(proxyBeanMethods = false)
public class JohnAiInfrastructureConfig {

  /**
   * 仅当关闭 DashScope Chat 时提供 Stub，避免与 {@code dashscopeChatModel} 同时存在。
   * 若需启用通义，请设置 {@code spring.ai.dashscope.chat.enabled=true} 并配置 API Key，此时本 Bean 不注册。
   */
  @Bean("stubChatModel")
  @ConditionalOnProperty(prefix = "spring.ai.dashscope.chat", name = "enabled", havingValue = "false", matchIfMissing = false)
  public ChatModel stubChatModel() {
    return new StubChatModel();
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(ChatMemoryPort.class)
  public ChatMemoryPort chatMemoryPort() {
    return new InMemoryChatMemoryAdapter();
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(RagSearchPort.class)
  public KeywordRagSearchAdapter ragSearchPort() {
    KeywordRagSearchAdapter a = new KeywordRagSearchAdapter();
    a.index(new KeywordRagSearchAdapter.Document("doc-1", "John-AI 是一个可基于 DDD 扩展的 Spring AI 脚手架。"));
    return a;
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(SkillCatalogPort.class)
  public SkillCatalogPort skillCatalogPort() {
    return new StaticSkillCatalogAdapter(
        List.of(
            new SkillDefinition("default-builtin", "内置说明", "回答应简洁、可复现；工具名需与工具注册表一致。", java.util.Set.of("core"))));
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(ToolRuntimePort.class)
  public ToolRuntimePort toolRuntimePort(List<ToolContribution> contributions) {
    return new CompositeToolRuntimeAdapter(contributions);
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(McpBridgePort.class)
  public McpBridgePort mcpBridgePort() {
    return new NoOpMcpBridgeAdapter();
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(WorkflowRunPort.class)
  public WorkflowRunPort workflowRunPort() {
    InMemoryWorkflowRunAdapter w = new InMemoryWorkflowRunAdapter();
    w.register("echo", List.of(
        (input, in) -> StringUtils.hasText(in.getOrDefault("message", input)) ? in.getOrDefault("message", input) : input,
        (input, in) -> "workflow> " + input));
    return w;
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(AgentLlmPort.class)
  public AgentLlmPort agentLlmPort(ApplicationContext context,
      @Value("${johnai.preferred-llm-bean:}") String preferredLlmBeanName) {
    return new SpringAiAgentLlmAdapter(selectChatModel(context, preferredLlmBeanName));
  }

  private static ChatModel selectChatModel(ApplicationContext context, String preferredLlmBeanName) {
    if (StringUtils.hasText(preferredLlmBeanName) && context.containsBean(preferredLlmBeanName)) {
      return context.getBean(preferredLlmBeanName, ChatModel.class);
    }
    Map<String, ChatModel> all = context.getBeansOfType(ChatModel.class);
    if (all.isEmpty()) {
      throw new IllegalStateException(
          "无可用 ChatModel：将 spring.ai.dashscope.chat.enabled 设为 true 并配置 key，或保持 enabled=false 使用 stub。");
    }
    if (all.size() == 1) {
      return all.values().iterator().next();
    }
    if (all.containsKey("dashscopeChatModel")) {
      return all.get("dashscopeChatModel");
    }
    if (all.containsKey("stubChatModel")) {
      return all.get("stubChatModel");
    }
    return all.values().iterator().next();
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(RunAgentChatUseCase.class)
  public RunAgentChatUseCase runAgentChatUseCase(AgentLlmPort llm, ChatMemoryPort memory, SkillCatalogPort skills,
      @Value("${johnai.system-prompt:You are a helpful assistant.}") String basePrompt) {
    return new RunAgentChatUseCase(llm, memory, skills, basePrompt);
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(BuildRagContextUseCase.class)
  public BuildRagContextUseCase buildRagContextUseCase(RagSearchPort ragSearch) {
    return new BuildRagContextUseCase(ragSearch);
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(RunRagAugmentedChatUseCase.class)
  public RunRagAugmentedChatUseCase runRagAugmentedChatUseCase(BuildRagContextUseCase rag, RunAgentChatUseCase agent) {
    return new RunRagAugmentedChatUseCase(rag, agent);
  }

  @Bean
  @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(RunDomainWorkflowUseCase.class)
  public RunDomainWorkflowUseCase runDomainWorkflowUseCase(WorkflowRunPort workflowRunPort) {
    return new RunDomainWorkflowUseCase(workflowRunPort);
  }
}
