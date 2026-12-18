/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import jakarta.validation.constraints.NotNull;

public record AdvisoryStatusRequest(@NotNull AdvisoryStatus status) {}
