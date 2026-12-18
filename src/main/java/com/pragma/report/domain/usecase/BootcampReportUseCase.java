package com.pragma.report.domain.usecase;

import com.pragma.report.domain.api.BootcampReportServicePort;
import com.pragma.report.domain.enums.TechnicalMessage;
import com.pragma.report.domain.exceptions.BusinessException;
import com.pragma.report.domain.model.BootcampReport;
import com.pragma.report.domain.model.CapabilityReport;
import com.pragma.report.domain.model.EnrolledPersonReport;
import com.pragma.report.domain.spi.BootcampReportPersistencePort;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BootcampReportUseCase implements BootcampReportServicePort {

    private final BootcampReportPersistencePort persistencePort;

    public BootcampReportUseCase(BootcampReportPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Mono<BootcampReport> registerReport(BootcampReport report, String messageId) {
        if (report == null || report.bootcampId() == null || report.name() == null || report.name().isBlank()) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST));
        }

        List<CapabilityReport> caps = report.capabilities() != null ? report.capabilities() : Collections.emptyList();
        List<EnrolledPersonReport> persons = report.enrolledPersons() != null
                ? report.enrolledPersons() : Collections.emptyList();
        int capCount = report.capabilitiesCount() != null ? report.capabilitiesCount() : caps.size();
        int techCount = report.technologiesCount() != null
                ? report.technologiesCount()
                : caps.stream().mapToInt(capability -> capability.technologies() == null ? 0 : capability.technologies().size()).sum();
        int enrolledCount = report.enrolledPersonsCount() != null ? report.enrolledPersonsCount() : persons.size();
        Instant now = Instant.now();

        return persistencePort.findByBootcampId(report.bootcampId())
                .map(existing -> new BootcampReport(
                        existing.id(),
                        report.bootcampId(),
                        report.name(),
                        report.description(),
                        report.launchDate(),
                        report.duration(),
                        capCount,
                        techCount,
                        existing.enrolledPersonsCount() != null ? existing.enrolledPersonsCount() : enrolledCount,
                        caps,
                        existing.enrolledPersons() != null ? existing.enrolledPersons() : persons,
                        existing.createdAt() != null ? existing.createdAt() : now,
                        now
                ))
                .switchIfEmpty(Mono.just(new BootcampReport(
                        null,
                        report.bootcampId(),
                        report.name(),
                        report.description(),
                        report.launchDate(),
                        report.duration(),
                        capCount,
                        techCount,
                        enrolledCount,
                        caps,
                        persons,
                        now,
                        now
                )))
                .flatMap(persistencePort::save);
    }

    @Override
    public Mono<BootcampReport> registerEnrollment(Long bootcampId, EnrolledPersonReport person, String messageId) {
        if (bootcampId == null || bootcampId <= 0) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_BOOTCAMP_ID));
        }
        if (person == null || person.id() == null || person.name() == null || person.name().isBlank()
                || person.email() == null || person.email().isBlank()) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_PERSON_DATA));
        }

        return persistencePort.findByBootcampId(bootcampId)
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.REPORT_NOT_FOUND)))
                .flatMap(existing -> {
                    List<EnrolledPersonReport> updatedList = new ArrayList<>(
                            existing.enrolledPersons() != null ? existing.enrolledPersons() : Collections.emptyList()
                    );
                    boolean alreadyExists = updatedList.stream().anyMatch(enrolledPerson -> person.id().equals(enrolledPerson.id()));
                    if (!alreadyExists) {
                        updatedList.add(person);
                    }
                    BootcampReport updated = new BootcampReport(
                            existing.id(),
                            existing.bootcampId(),
                            existing.name(),
                            existing.description(),
                            existing.launchDate(),
                            existing.duration(),
                            existing.capabilitiesCount(),
                            existing.technologiesCount(),
                            updatedList.size(),
                            existing.capabilities(),
                            updatedList,
                            existing.createdAt(),
                            Instant.now()
                    );
                    return persistencePort.save(updated);
                });
    }

    @Override
    public Mono<BootcampReport> getMostPopularBootcamp(String messageId) {
        return persistencePort.findMostPopular()
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.NO_REPORTS_AVAILABLE)));
    }

    @Override
    public Mono<Void> deleteReportByBootcampId(Long bootcampId, String messageId) {
        if (bootcampId == null || bootcampId <= 0) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_BOOTCAMP_ID));
        }
        return persistencePort.deleteByBootcampId(bootcampId);
    }
}
