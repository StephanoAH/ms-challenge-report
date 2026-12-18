package com.pragma.report.infrastructure.entrypoints.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BootcampReportDTO {
    private String id;
    private Long bootcampId;
    private String name;
    private String description;
    private String launchDate;
    private Integer duration;
    private Integer capabilitiesCount;
    private Integer technologiesCount;
    private Integer enrolledPersonsCount;
    private List<CapabilityReportDTO> capabilities;
    private List<EnrolledPersonDTO> enrolledPersons;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CapabilityReportDTO {
        private Long id;
        private String name;
        private String description;
        private List<TechnologyReportDTO> technologies;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TechnologyReportDTO {
        private Long id;
        private String name;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnrolledPersonDTO {
        private Long id;
        private String name;
        private String email;
    }
}
