package com.pragma.report.domain.api;

import com.pragma.report.domain.model.BootcampReport;
import com.pragma.report.domain.model.EnrolledPersonReport;
import reactor.core.publisher.Mono;

public interface BootcampReportServicePort {
    Mono<BootcampReport> registerReport(BootcampReport report, String messageId);
    Mono<BootcampReport> registerEnrollment(Long bootcampId, EnrolledPersonReport person, String messageId);
    Mono<BootcampReport> getMostPopularBootcamp(String messageId);
    Mono<Void> deleteReportByBootcampId(Long bootcampId, String messageId);
}
