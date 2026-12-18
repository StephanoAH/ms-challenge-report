package com.pragma.report.infrastructure.adapters.mongoadapter.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "bootcamp_reports")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BootcampReportDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    private Long bootcampId;

    private String name;
    private String description;
    private String launchDate;
    private Integer duration;
    private Integer capabilitiesCount;
    private Integer technologiesCount;

    @Indexed
    private Integer enrolledPersonsCount;

    private List<CapabilityReportDocument> capabilities;
    private List<EnrolledPersonDocument> enrolledPersons;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CapabilityReportDocument {
        private Long id;
        private String name;
        private String description;
        private List<TechnologyReportDocument> technologies;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TechnologyReportDocument {
        private Long id;
        private String name;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnrolledPersonDocument {
        private Long id;
        private String name;
        private String email;
    }
}
