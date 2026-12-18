package com.pragma.report.domain.spi;

import com.pragma.report.domain.model.BootcampReport;
import reactor.core.publisher.Mono;

public interface BootcampReportPersistencePort {
    Mono<BootcampReport> save(BootcampReport report);
    Mono<BootcampReport> findByBootcampId(Long bootcampId);
    Mono<BootcampReport> findMostPopular();
    Mono<Void> deleteByBootcampId(Long bootcampId);
}
