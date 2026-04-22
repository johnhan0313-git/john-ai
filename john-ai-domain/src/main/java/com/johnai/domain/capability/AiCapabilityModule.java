package com.johnai.domain.capability;

/**
 * 业务扩展点：在启动时注册本模块提供的 {@link ToolContribution}、{@link SkillContribution} 等。
 * 具体扫描与注册由应用层/基础设施层完成。
 */
public interface AiCapabilityModule {

  String name();
}
