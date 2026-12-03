/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

/** The kinds of risk an organization's own advisory can be. VULNERABILITY can't be created. */
public enum OwnRiskAdvisoryType {
    SECURITY,
    COMPLIANCE,
    SEC_8K,
    LEGAL,
    GEOPOLITICAL,
    FINANCIAL,
    OPERATIONAL
}
