/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * The changes to one of the organization's own risk advisories. Only what is given changes: a field
 * left out, or given as an empty string, keeps its current value. The organization the advisory is
 * about can't change.
 */
public record OwnRiskAdvisoryChanges(
        @ToolParam(required = false, description = "The new kind of risk") @Nullable
                OwnRiskAdvisoryType type,
        @ToolParam(required = false, description = "A new short title, at most 125 characters")
                @Nullable
                @Size(max = 125)
                String title,
        @ToolParam(
                        required = false,
                        description =
                                "A new description, as HTML, at most 50,000 characters. Only a safe subset of "
                                        + "tags is kept, and it comes back HTML-encoded; use <br> or <p> for line "
                                        + "breaks.")
                @Nullable
                @Size(max = 50_000)
                String description,
        @ToolParam(
                        required = false,
                        description =
                                "True to remove the description. Leave out description when you set this.")
                @Nullable
                Boolean clearDescription,
        @ToolParam(
                        required = false,
                        description = "A new published date, as YYYY-MM-DD; not in the future")
                @Nullable
                LocalDate publishedDate,
        @ToolParam(
                        required = false,
                        description =
                                "Whether it is a material security incident. Only a SECURITY advisory can be "
                                        + "material. Left out, it stays as it is, except that changing the type "
                                        + "away from SECURITY makes it not material.")
                @Nullable
                Boolean material,
        @ToolParam(
                        required = false,
                        description =
                                "A new http(s) URL the information comes from, at most 2048 characters")
                @Nullable
                @Size(max = 2048)
                String url,
        @ToolParam(
                        required = false,
                        description =
                                "A new remediation, as HTML, at most 50,000 characters, kept and returned the "
                                        + "same way as the description.")
                @Nullable
                @Size(max = 50_000)
                String remediation,
        @ToolParam(
                        required = false,
                        description =
                                "True to remove the remediation. Leave out remediation when you set this.")
                @Nullable
                Boolean clearRemediation) {}
