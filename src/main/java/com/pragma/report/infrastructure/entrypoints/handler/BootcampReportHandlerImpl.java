package com.pragma.report.infrastructure.entrypoints.handler;

import com.pragma.report.domain.api.BootcampReportServicePort;
import com.pragma.report.domain.enums.TechnicalMessage;
import com.pragma.report.domain.exceptions.BusinessException;
import com.pragma.report.domain.exceptions.TechnicalException;
import com.pragma.report.infrastructure.entrypoints.dto.BootcampReportDTO;
import com.pragma.report.infrastructure.entrypoints.mapper.BootcampReportMapper;
import com.pragma.report.infrastructure.entrypoints.util.APIResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class BootcampReportHandlerImpl {

    public static final String X_MESSAGE_ID = "X-Message-Id";

    private final BootcampReportServicePort servicePort;
    private final BootcampReportMapper mapper;

    public Mono<ServerResponse> createBootcampReport(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return request.bodyToMono(BootcampReportDTO.class)
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST)))
                .flatMap(dto -> servicePort.registerReport(mapper.toDomain(dto), messageId))
                .map(mapper::toDTO)
                .flatMap(saved -> buildSuccess(HttpStatus.ACCEPTED, messageId, TechnicalMessage.REPORT_CREATED, saved))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> addEnrolledPerson(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parsePathLong(request, "bootcampId")
                .flatMap(bootcampId -> request.bodyToMono(BootcampReportDTO.EnrolledPersonDTO.class)
                        .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.INVALID_PERSON_DATA)))
                        .flatMap(dto -> servicePort.registerEnrollment(bootcampId, mapper.toPersonDomain(dto), messageId)))
                .map(mapper::toDTO)
                .flatMap(updated -> buildSuccess(HttpStatus.OK, messageId, TechnicalMessage.REPORT_UPDATED, updated))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> getMostPopularBootcamp(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return servicePort.getMostPopularBootcamp(messageId)
                .map(mapper::toDTO)
                .flatMap(dto -> buildSuccess(HttpStatus.OK, messageId, TechnicalMessage.MOST_POPULAR_BOOTCAMP_FOUND, dto))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> deleteBootcampReport(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parsePathLong(request, "bootcampId")
                .flatMap(bootcampId -> servicePort.deleteReportByBootcampId(bootcampId, messageId))
                .then(Mono.defer(() -> buildSuccess(HttpStatus.OK, messageId, TechnicalMessage.REPORT_DELETED, null)))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    private Mono<Long> parsePathLong(ServerRequest request, String name) {
        try {
            return Mono.just(Long.parseLong(request.pathVariable(name)));
        } catch (NumberFormatException ex) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_BOOTCAMP_ID));
        }
    }

    private Mono<ServerResponse> handleErrors(Mono<ServerResponse> mono, String messageId) {
        return mono
                .doOnError(ex -> log.error("Error procesando reporte messageId={}", messageId, ex))
                .onErrorResume(ServerWebInputException.class, ex -> buildError(HttpStatus.BAD_REQUEST, messageId, TechnicalMessage.INVALID_REQUEST))
                .onErrorResume(BusinessException.class, ex -> {
                    HttpStatus status = switch (ex.getTechnicalMessage()) {
                        case REPORT_NOT_FOUND, NO_REPORTS_AVAILABLE -> HttpStatus.NOT_FOUND;
                        default -> HttpStatus.BAD_REQUEST;
                    };
                    return buildError(status, messageId, ex.getTechnicalMessage());
                })
                .onErrorResume(TechnicalException.class, ex -> buildError(HttpStatus.INTERNAL_SERVER_ERROR, messageId, TechnicalMessage.INTERNAL_ERROR))
                .onErrorResume(ex -> buildError(HttpStatus.INTERNAL_SERVER_ERROR, messageId, TechnicalMessage.INTERNAL_ERROR));
    }

    private <T> Mono<ServerResponse> buildSuccess(HttpStatus status, String identifier, TechnicalMessage msg, T data) {
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(APIResponse.<T>builder()
                        .code(msg.getCode())
                        .message(msg.getMessage())
                        .identifier(identifier)
                        .date(Instant.now().toString())
                        .data(data)
                        .build());
    }

    private Mono<ServerResponse> buildError(HttpStatus status, String identifier, TechnicalMessage msg) {
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(APIResponse.<Void>builder()
                        .code(msg.getCode())
                        .message(msg.getMessage())
                        .identifier(identifier)
                        .date(Instant.now().toString())
                        .errors(List.of(APIResponse.ErrorDTO.builder()
                                .code(msg.getCode())
                                .param(msg.getParam())
                                .message(msg.getMessage())
                                .build()))
                        .build());
    }

    private String resolveMessageId(ServerRequest request) {
        String header = request.headers().firstHeader(X_MESSAGE_ID);
        return (header != null && !header.isBlank()) ? header : UUID.randomUUID().toString();
    }
}
