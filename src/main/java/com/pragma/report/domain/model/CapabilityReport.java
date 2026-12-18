package com.pragma.report.domain.model;

import java.util.List;

public record CapabilityReport(Long id, String name, String description, List<TechnologyReport> technologies) {
}
