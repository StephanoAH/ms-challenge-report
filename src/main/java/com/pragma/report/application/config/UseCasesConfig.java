package com.pragma.report.application.config;

import com.pragma.report.domain.api.BootcampReportServicePort;
import com.pragma.report.domain.spi.BootcampReportPersistencePort;
import com.pragma.report.domain.usecase.BootcampReportUseCase;
import com.pragma.report.infrastructure.adapters.mongoadapter.BootcampReportPersistenceAdapter;
import com.pragma.report.infrastructure.adapters.mongoadapter.mapper.BootcampReportDocumentMapper;
import com.pragma.report.infrastructure.adapters.mongoadapter.repository.BootcampReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class UseCasesConfig {

    private final BootcampReportRepository repository;
    private final BootcampReportDocumentMapper mapper;

    @Bean
    public BootcampReportPersistencePort bootcampReportPersistencePort() {
        return new BootcampReportPersistenceAdapter(repository, mapper);
    }

    @Bean
    public BootcampReportServicePort bootcampReportServicePort(BootcampReportPersistencePort persistencePort) {
        return new BootcampReportUseCase(persistencePort);
    }
}
