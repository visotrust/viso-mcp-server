/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.config;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class McpConfigTest {

    @Autowired private List<ToolCallback> toolCallbacks;

    @Test
    void rejectsToolArgumentsThatBreakTheInputConstraints() {
        ToolCallback createUser = tool("create_user");

        assertThatThrownBy(
                        () ->
                                createUser.call(
                                        "{\"request\":{\"email\":\"new.user@example.test\"}}"))
                .hasMessageContaining("First Name must be provided when creating a user");
    }

    private ToolCallback tool(String name) {
        return toolCallbacks.stream()
                .filter(callback -> callback.getToolDefinition().name().equals(name))
                .findFirst()
                .orElseThrow();
    }
}
