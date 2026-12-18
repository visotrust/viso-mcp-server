/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import jakarta.annotation.Nullable;

/** Someone in the organization: an advisory's assignee or one of its subscribers. */
public record AdvisoryPerson(
        Long id, @Nullable String firstName, @Nullable String lastName, String email) {}
