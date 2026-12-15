/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.config;

import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

@Configuration
public class McpConfig {

    private static final Logger logger = LoggerFactory.getLogger(McpConfig.class);

    // Registers the services' Spring proxies, not their targets, so @Validated tool arguments are
    // validated.
    @Bean
    public List<ToolCallback> registerTools(ApplicationContext applicationContext) {
        Object[] toolServices =
                applicationContext.getBeansWithAnnotation(Service.class).values().stream()
                        .filter(McpConfig::hasToolMethods)
                        .toArray();
        ToolCallback[] toolCallbacks = ToolCallbacks.from(toolServices);
        logger.info(
                "Registered {} tools from {} services", toolCallbacks.length, toolServices.length);
        return List.of(toolCallbacks);
    }

    private static boolean hasToolMethods(Object service) {
        return Arrays.stream(AopUtils.getTargetClass(service).getDeclaredMethods())
                .anyMatch(method -> method.isAnnotationPresent(Tool.class));
    }
}
