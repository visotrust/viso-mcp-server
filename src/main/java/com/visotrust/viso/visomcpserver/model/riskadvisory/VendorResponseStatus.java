/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

/** Where a vendor asked about a risk advisory stands. */
public enum VendorResponseStatus {
    /** The request went out, or is waiting for a contact, and the vendor has not answered. */
    NO_RESPONSE,
    /** The request could not be delivered: the vendor has no contact, or the email bounced. */
    COULD_NOT_SEND,
    NOT_AFFECTED,
    AFFECTED_REMEDIATED,
    AFFECTED_REMEDIATING,
    STILL_INVESTIGATING
}
