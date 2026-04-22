package com.johnai;

import com.johnai.infrastructure.config.JohnAiInfrastructureConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication(scanBasePackages = "com.johnai")
@Import(JohnAiInfrastructureConfig.class)
public class JohnAiApplication {

  public static void main(String[] args) {
    SpringApplication.run(JohnAiApplication.class, args);
  }
}
