/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.relationship;

import com.visotrust.viso.visomcpserver.model.contexttype.SlimContextTypeView;
import com.visotrust.viso.visomcpserver.model.datatype.SlimDataTypeView;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.util.StringUtils;

public record RelationshipUpdateInput(
        @ToolParam(description = "ID of the relationship to update") @NotNull Long id,
        @ToolParam(required = false, description = "Name of the relationship/vendor") @Nullable
                String name,
        @ToolParam(required = false, description = "Homepage URL of the vendor") @Nullable @Homepage
                String homepage,
        @ToolParam(required = false, description = "Description of the relationship/vendor")
                @Nullable
                String description,
        @ToolParam(
                        required = false,
                        description = "List of business context types for this relationship")
                @Nullable
                List<SlimContextTypeView> contextTypes,
        @ToolParam(
                        required = false,
                        description = "List of data types handled in this relationship")
                @Nullable
                List<SlimDataTypeView> dataTypes,
        @ToolParam(required = false, description = "First name of the business owner") @Nullable
                String businessOwnerFirstName,
        @ToolParam(required = false, description = "Last name of the business owner") @Nullable
                String businessOwnerLastName,
        @ToolParam(required = false, description = "Email address of the business owner") @Nullable
                String businessOwnerEmail,
        @ToolParam(required = false, description = "List of tags to categorize this relationship")
                @Nullable
                List<String> tags) {

    // Models often send "" for an optional string they mean to leave out, and "" is not a URL.
    public RelationshipUpdateInput {
        homepage = StringUtils.hasText(homepage) ? homepage : null;
    }
}
