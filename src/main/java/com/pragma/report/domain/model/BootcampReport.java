package com.pragma.report.domain.model;

import java.time.Instant;
import java.util.List;

public record BootcampReport(
        String id,
        Long bootcampId,
        String name,
        String description,
        String launchDate,
        Integer duration,
        Integer capabilitiesCount,
        Integer technologiesCount,
        Integer enrolledPersonsCount,
        List<CapabilityReport> capabilities,
        List<EnrolledPersonReport> enrolledPersons,
        Instant createdAt,
        Instant updatedAt
) {
}
