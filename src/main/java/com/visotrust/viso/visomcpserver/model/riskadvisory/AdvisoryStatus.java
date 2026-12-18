/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

/**
 * Where an organization is with a risk advisory. NEEDS_EVALUATION and NOT_RELEVANT are also set
 * automatically, until someone picks one: NEEDS_EVALUATION when the advisory is about the
 * organization itself, one of its vendors or an organization in their risk networks, and
 * NOT_RELEVANT otherwise.
 */
public enum AdvisoryStatus {
    NEEDS_EVALUATION,
    REQUESTING_VENDOR_RESPONSES,
    RESOLVED,
    NOT_RELEVANT
}
