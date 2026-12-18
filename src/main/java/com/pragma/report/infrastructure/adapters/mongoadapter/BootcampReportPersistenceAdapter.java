package com.pragma.report.infrastructure.adapters.mongoadapter;

import com.pragma.report.domain.enums.TechnicalMessage;
import com.pragma.report.domain.exceptions.TechnicalException;
import com.pragma.report.domain.model.BootcampReport;
import com.pragma.report.domain.spi.BootcampReportPersistencePort;
import com.pragma.report.infrastructure.adapters.mongoadapter.mapper.BootcampReportDocumentMapper;
import com.pragma.report.infrastructure.adapters.mongoadapter.repository.BootcampReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@Slf4j
public class BootcampReportPersistenceAdapter implements BootcampReportPersistencePort {

    private final BootcampReportRepository repository;
    private final BootcampReportDocumentMapper mapper;

    @Override
    public Mono<BootcampReport> save(BootcampReport report) {
        return repository.save(mapper.toDocument(report))
                .map(mapper::toModel)
                .onErrorMap(ex -> {
                    log.error("Error saving bootcamp report in MongoDB bootcampId={}", report.bootcampId(), ex);
                    return new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS);
                });
    }

    @Override
    public Mono<BootcampReport> findByBootcampId(Long bootcampId) {
        return repository.findByBootcampId(bootcampId)
                .map(mapper::toModel)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Mono<BootcampReport> findMostPopular() {
        return repository.findFirstByOrderByEnrolledPersonsCountDesc()
                .map(mapper::toModel)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Mono<Void> deleteByBootcampId(Long bootcampId) {
        return repository.deleteByBootcampId(bootcampId)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }
}
