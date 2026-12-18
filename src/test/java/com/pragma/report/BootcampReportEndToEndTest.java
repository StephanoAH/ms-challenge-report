package com.pragma.report;

import com.pragma.report.domain.api.BootcampReportServicePort;
import com.pragma.report.domain.spi.BootcampReportPersistencePort;
import com.pragma.report.domain.usecase.BootcampReportUseCase;
import com.pragma.report.infrastructure.adapters.mongoadapter.BootcampReportPersistenceAdapter;
import com.pragma.report.infrastructure.adapters.mongoadapter.document.BootcampReportDocument;
import com.pragma.report.infrastructure.adapters.mongoadapter.mapper.BootcampReportDocumentMapper;
import com.pragma.report.infrastructure.adapters.mongoadapter.repository.BootcampReportRepository;
import com.pragma.report.infrastructure.entrypoints.RouterRest;
import com.pragma.report.infrastructure.entrypoints.dto.BootcampReportDTO;
import com.pragma.report.infrastructure.entrypoints.handler.BootcampReportHandlerImpl;
import com.pragma.report.infrastructure.entrypoints.mapper.BootcampReportMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootcampReportEndToEndTest {

    @Mock
    private BootcampReportRepository repository;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        BootcampReportDocumentMapper docMapper = Mappers.getMapper(BootcampReportDocumentMapper.class);
        BootcampReportMapper entryMapper = Mappers.getMapper(BootcampReportMapper.class);

        BootcampReportPersistencePort persistencePort = new BootcampReportPersistenceAdapter(repository, docMapper);
        BootcampReportServicePort servicePort = new BootcampReportUseCase(persistencePort);
        BootcampReportHandlerImpl handler = new BootcampReportHandlerImpl(servicePort, entryMapper);
        RouterFunction<ServerResponse> router = new RouterRest().routerFunction(handler);

        webTestClient = WebTestClient.bindToRouterFunction(router).build();
    }

    @Test
    @DisplayName("HU 8 - Registra reporte de bootcamp con métricas y responde 202 en español")
    void shouldRegisterBootcampReport() {
        BootcampReportDTO request = BootcampReportDTO.builder()
                .bootcampId(1L)
                .name("Bootcamp Java Reactivo")
                .description("Formación WebFlux")
                .launchDate("2026-06-01")
                .duration(60)
                .capabilitiesCount(2)
                .technologiesCount(6)
                .enrolledPersonsCount(0)
                .capabilities(List.of(new BootcampReportDTO.CapabilityReportDTO(
                        10L, "Backend", "Servicios",
                        List.of(new BootcampReportDTO.TechnologyReportDTO(1L, "Java", null))
                )))
                .enrolledPersons(List.of())
                .build();

        when(repository.findByBootcampId(1L)).thenReturn(Mono.empty());
        when(repository.save(any(BootcampReportDocument.class))).thenAnswer(inv -> {
            BootcampReportDocument doc = inv.getArgument(0);
            doc.setId("mongo-id-1");
            return Mono.just(doc);
        });

        webTestClient.post()
                .uri(RouterRest.REPORTS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isAccepted()
                .expectBody()
                .jsonPath("$.code").isEqualTo("202")
                .jsonPath("$.message").isEqualTo("Reporte de bootcamp registrado exitosamente")
                .jsonPath("$.data.bootcampId").isEqualTo(1)
                .jsonPath("$.data.capabilitiesCount").isEqualTo(2)
                .jsonPath("$.data.technologiesCount").isEqualTo(6);
    }

    @Test
    @DisplayName("HU 9 - Retorna el bootcamp con mayor cantidad de inscritos incluyendo nombre y correo de personas")
    void shouldReturnMostPopularBootcamp() {
        BootcampReportDocument popular = BootcampReportDocument.builder()
                .id("mongo-1")
                .bootcampId(5L)
                .name("Bootcamp Top")
                .description("El más exitoso")
                .launchDate("2026-07-01")
                .duration(45)
                .capabilitiesCount(1)
                .technologiesCount(3)
                .enrolledPersonsCount(2)
                .capabilities(List.of(new BootcampReportDocument.CapabilityReportDocument(
                        10L, "Backend", "Desc",
                        List.of(new BootcampReportDocument.TechnologyReportDocument(1L, "Java", "Lang"))
                )))
                .enrolledPersons(List.of(
                        new BootcampReportDocument.EnrolledPersonDocument(1L, "Ana", "ana@onclass.edu"),
                        new BootcampReportDocument.EnrolledPersonDocument(2L, "Luis", "luis@onclass.edu")
                ))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(repository.findFirstByOrderByEnrolledPersonsCountDesc()).thenReturn(Mono.just(popular));

        webTestClient.get()
                .uri(RouterRest.MOST_POPULAR_PATH)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo("200")
                .jsonPath("$.data.bootcampId").isEqualTo(5)
                .jsonPath("$.data.enrolledPersonsCount").isEqualTo(2)
                .jsonPath("$.data.enrolledPersons[0].email").isEqualTo("ana@onclass.edu")
                .jsonPath("$.data.capabilities[0].technologies[0].name").isEqualTo("Java");
    }

    @Test
    @DisplayName("HU 9 - Retorna 404 en español cuando no existen reportes")
    void shouldReturn404WhenNoReports() {
        when(repository.findFirstByOrderByEnrolledPersonsCountDesc()).thenReturn(Mono.empty());

        webTestClient.get()
                .uri(RouterRest.MOST_POPULAR_PATH)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("404")
                .jsonPath("$.message").isEqualTo("No existen reportes de bootcamps registrados");
    }
}
