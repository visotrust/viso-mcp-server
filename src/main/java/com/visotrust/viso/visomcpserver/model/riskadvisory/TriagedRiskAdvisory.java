/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import jakarta.annotation.Nullable;

/**
 * A risk advisory with where the organization is with it and how its vendors have responded.
 *
 * @param statusAutomatic whether the status was set automatically, because nobody in the
 *     organization has picked one
 */
public record TriagedRiskAdvisory(
        RiskAdvisory advisory,
        AdvisoryStatus status,
        boolean statusAutomatic,
        @Nullable AdvisoryPerson assignee,
        VendorResponseCounts vendorResponses) {

    /**
     * How the vendors asked about the advisory have responded, leaving out vendors withdrawn by
     * archiving their relationship before they answered.
     *
     * @param asked vendors asked about the advisory
     * @param reached vendors the request reached
     * @param responded vendors that have responded, "Still investigating" included
     * @param overdue whether a vendor the request reached is past its due date without responding
     * @param targetFixDatePassed whether a vendor still remediating is past the target fix date it
     *     gave
     */
    public record VendorResponseCounts(
            long asked,
            long reached,
            long responded,
            boolean overdue,
            boolean targetFixDatePassed) {}
}
