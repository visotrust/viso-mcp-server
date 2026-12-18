/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import jakarta.annotation.Nullable;
import java.time.LocalDate;
import java.time.ZonedDateTime;

/**
 * A vendor the organization asked about a risk advisory, and where its response stands.
 *
 * @param relationshipId the organization's relationship with the vendor
 * @param tier the name of the vendor's tier, if it has one
 * @param contact who the request went to; null when the vendor had no contact to send it to
 * @param withdrawn whether the relationship was archived before the vendor answered, which withdrew
 *     its request
 * @param overdue whether the request reached the vendor and its due date has ended everywhere (in
 *     UTC-12) without an answer
 * @param viewedDate when the vendor first opened the request
 * @param remindedDate when someone in the organization last reminded the vendor
 * @param answer the vendor's current answer, from the latest version it submitted
 * @param versionCount how many versions of its answer the vendor has submitted
 */
public record VendorResponse(
        Long relationshipId,
        String vendorName,
        @Nullable String tier,
        @Nullable Contact contact,
        VendorResponseStatus status,
        boolean withdrawn,
        LocalDate dueDate,
        boolean overdue,
        @Nullable ZonedDateTime sentDate,
        @Nullable ZonedDateTime viewedDate,
        @Nullable ZonedDateTime remindedDate,
        @Nullable Answer answer,
        int versionCount) {

    public record Contact(@Nullable String firstName, @Nullable String lastName, String email) {}

    /**
     * @param targetFixDate when the vendor expects to finish remediating, if it is still doing so
     * @param responseText what the vendor wrote, as HTML
     */
    public record Answer(
            @Nullable LocalDate targetFixDate,
            @Nullable String responseText,
            String signerName,
            String signerTitle,
            @Nullable String signerEmail,
            ZonedDateTime submittedDate) {}
}
