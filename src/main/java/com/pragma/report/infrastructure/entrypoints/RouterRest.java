package com.pragma.report.infrastructure.entrypoints;

import com.pragma.report.infrastructure.entrypoints.dto.BootcampReportDTO;
import com.pragma.report.infrastructure.entrypoints.handler.BootcampReportHandlerImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {

    public static final String REPORTS_PATH = "/api/v1/reports/bootcamps";
    public static final String MOST_POPULAR_PATH = "/api/v1/reports/bootcamps/most-popular";
    public static final String REPORT_BY_ID_PATH = "/api/v1/reports/bootcamps/{bootcampId}";
    public static final String REPORT_ENROLLMENTS_PATH = "/api/v1/reports/bootcamps/{bootcampId}/enrollments";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = REPORTS_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    consumes = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.POST,
                    beanClass = BootcampReportHandlerImpl.class,
                    beanMethod = "createBootcampReport",
                    operation = @Operation(
                            operationId = "createBootcampReport",
                            summary = "Registrar reporte de bootcamp (HU 8)",
                            tags = {"Reportes"},
                            requestBody = @RequestBody(required = true, content = @Content(schema = @Schema(implementation = BootcampReportDTO.class))),
                            responses = {
                                    @ApiResponse(responseCode = "202", description = "Reporte de bootcamp registrado exitosamente")
                            }
                    )
            ),
            @RouterOperation(
                    path = MOST_POPULAR_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = BootcampReportHandlerImpl.class,
                    beanMethod = "getMostPopularBootcamp",
                    operation = @Operation(
                            operationId = "getMostPopularBootcamp",
                            summary = "Consultar el bootcamp con mayor cantidad de personas inscritas (HU 9)",
                            tags = {"Reportes"},
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Bootcamp más exitoso consultado exitosamente"),
                                    @ApiResponse(responseCode = "404", description = "No existen reportes registrados")
                            }
                    )
            ),
            @RouterOperation(
                    path = REPORT_ENROLLMENTS_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    consumes = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.PATCH,
                    beanClass = BootcampReportHandlerImpl.class,
                    beanMethod = "addEnrolledPerson",
                    operation = @Operation(
                            operationId = "addEnrolledPerson",
                            summary = "Actualizar inscritos en reporte de bootcamp (soporte HU 7 / HU 9)",
                            tags = {"Reportes"},
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Reporte actualizado exitosamente")
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> routerFunction(BootcampReportHandlerImpl handler) {
        return route(POST(REPORTS_PATH), handler::createBootcampReport)
                .andRoute(GET(MOST_POPULAR_PATH), handler::getMostPopularBootcamp)
                .andRoute(PATCH(REPORT_ENROLLMENTS_PATH), handler::addEnrolledPerson)
                .andRoute(DELETE(REPORT_BY_ID_PATH), handler::deleteBootcampReport);
    }
}
