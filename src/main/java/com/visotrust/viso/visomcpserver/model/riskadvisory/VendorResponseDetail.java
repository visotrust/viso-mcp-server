/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * One vendor's response to a risk advisory, with every version it submitted and its evidence.
 *
 * @param versions every version of its answer the vendor submitted, oldest first
 * @param evidence the files the vendor submitted, across versions
 */
public record VendorResponseDetail(
        VendorResponse response, List<Version> versions, List<Evidence> evidence) {

    /**
     * @param version counted from 1
     */
    public record Version(int version, VendorResponseStatus status, ZonedDateTime submittedDate) {}

    /**
     * @param artifactId the attachment on the organization's relationship with the vendor
     * @param version the version the file was submitted with
     */
    public record Evidence(Long artifactId, String fileName, int version) {}
}
