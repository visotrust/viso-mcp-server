/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * A risk advisory the organization creates or replaces for itself. Only the organization can see
 * it.
 */
public record OwnRiskAdvisoryRequest(
        @ToolParam(
                        description =
                                "The id of the organization the advisory is about: a vendor in the VISO TRUST "
                                        + "directory, one of your own custom organizations, or one you have a "
                                        + "relationship with. An update must keep it the same; to cover another "
                                        + "organization, create a new advisory.")
                @NotNull
                Long orgId,
        @ToolParam(description = "The kind of risk") @NotNull OwnRiskAdvisoryType type,
        @ToolParam(description = "A short title, at most 125 characters") @NotBlank @Size(max = 125)
                String title,
        @ToolParam(
                        required = false,
                        description =
                                "What happened and why it matters, as HTML, at most 50,000 characters. Only a "
                                        + "safe subset of tags is kept, and it comes back HTML-encoded; use <br> or "
                                        + "<p> for line breaks.")
                @Nullable
                @Size(max = 50_000)
                String description,
        @ToolParam(description = "When it was published, as YYYY-MM-DD; not in the future") @NotNull
                LocalDate publishedDate,
        @ToolParam(
                        description =
                                "Whether it is a material security incident. Only a SECURITY advisory can be "
                                        + "material.")
                boolean material,
        @ToolParam(
                        description =
                                "The http(s) URL the information comes from, at most 2048 characters")
                @NotBlank
                @Size(max = 2048)
                String url,
        @ToolParam(
                        required = false,
                        description =
                                "What to do about it, as HTML, at most 50,000 characters. Only a safe subset of "
                                        + "tags is kept, and it comes back HTML-encoded; use <br> or <p> for line "
                                        + "breaks.")
                @Nullable
                @Size(max = 50_000)
                String remediation) {}
