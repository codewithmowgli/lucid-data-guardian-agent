package com.lucid.guardian.agent;

import com.lucid.guardian.tools.AuditTool;
import com.lucid.guardian.tools.NotificationTool;
import com.lucid.guardian.tools.SalesforceTool;
import com.lucid.guardian.tools.ValidationTool;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class DataGuardianAgentConfig {

    @Value("${langchain4j.ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${langchain4j.ollama.model-name}")
    private String modelName;

    @Bean
    public DataGuardianAgent dataGuardianAgent(
            SalesforceTool salesforceTool,
            ValidationTool validationTool,
            AuditTool auditTool,
            NotificationTool notificationTool
    ) {
        OllamaChatModel model = OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(modelName)
                .timeout(Duration.ofSeconds(120))
                .temperature(0.0)
                .numPredict(2048)
                .build();

        return AiServices.builder(DataGuardianAgent.class)
                .chatLanguageModel(model)
                .tools(salesforceTool, validationTool, auditTool, notificationTool)
                .build();
    }
}
