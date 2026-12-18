/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import jakarta.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * Where the organization is with one risk advisory.
 *
 * @param statusAutomatic whether the status was set automatically, because nobody in the
 *     organization has picked one
 */
public record AdvisoryTriage(
        UUID riskAdvisoryId,
        AdvisoryStatus status,
        boolean statusAutomatic,
        @Nullable AdvisoryPerson assignee,
        List<AdvisoryPerson> subscribers) {}
