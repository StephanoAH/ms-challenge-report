package com.pragma.report.infrastructure.adapters.mongoadapter.repository;

import com.pragma.report.infrastructure.adapters.mongoadapter.document.BootcampReportDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface BootcampReportRepository extends ReactiveMongoRepository<BootcampReportDocument, String> {
    Mono<BootcampReportDocument> findByBootcampId(Long bootcampId);
    Mono<BootcampReportDocument> findFirstByOrderByEnrolledPersonsCountDesc();
    Mono<Void> deleteByBootcampId(Long bootcampId);
}
