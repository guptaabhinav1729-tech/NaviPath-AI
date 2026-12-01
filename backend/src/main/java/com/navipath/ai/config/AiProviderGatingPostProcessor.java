package com.navipath.ai.config;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

/**
 * Ensures Spring AI Google GenAI chat autoconfiguration only activates when
 * ai.gemini.enabled=true AND a non-placeholder GEMINI_API_KEY is supplied.
 * Runs at LOWEST_PRECEDENCE after ConfigDataEnvironmentPostProcessor loads application.yml.
 */
public class AiProviderGatingPostProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        boolean enabled = Boolean.parseBoolean(environment.getProperty("ai.gemini.enabled", "false"));
        String apiKey = environment.getProperty("ai.gemini.api-key", "");
        if (apiKey.isBlank()) {
            apiKey = environment.getProperty("GEMINI_API_KEY", "");
        }

        boolean keyValid = !apiKey.isBlank()
                && !"your_gemini_api_key_here".equalsIgnoreCase(apiKey.trim());

        Map<String, Object> overrides = new HashMap<>();
        if (enabled && keyValid) {
            overrides.put("spring.ai.model.chat", "google-genai");
            overrides.put("spring.ai.google.genai.api-key", apiKey.trim());
        } else {
            overrides.put("spring.ai.model.chat", "none");
        }
        environment.getPropertySources().addFirst(new MapPropertySource("navipathAiGating", overrides));
    }
}
