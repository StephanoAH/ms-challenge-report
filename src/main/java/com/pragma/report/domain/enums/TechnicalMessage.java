package com.pragma.report.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum TechnicalMessage {

    INTERNAL_ERROR("500", "Ocurrió un error interno, por favor intente nuevamente", ""),
    INTERNAL_ERROR_IN_ADAPTERS("500", "Ocurrió un error al comunicarse con la base de datos de reportes", ""),
    INVALID_REQUEST("400", "Solicitud inválida, por favor verifique los datos enviados", ""),
    REPORT_CREATED("202", "Reporte de bootcamp registrado exitosamente", ""),
    REPORT_UPDATED("200", "Reporte de bootcamp actualizado exitosamente", ""),
    REPORT_DELETED("200", "Reporte de bootcamp eliminado exitosamente", ""),
    MOST_POPULAR_BOOTCAMP_FOUND("200", "Bootcamp con mayor cantidad de personas inscritas consultado exitosamente", ""),
    REPORT_NOT_FOUND("404", "No se encontró el reporte del bootcamp solicitado", "bootcampId"),
    NO_REPORTS_AVAILABLE("404", "No existen reportes de bootcamps registrados", ""),
    INVALID_BOOTCAMP_ID("400", "El identificador del bootcamp es inválido", "bootcampId"),
    INVALID_PERSON_DATA("400", "Los datos de la persona inscrita son obligatorios (id, nombre y correo)", "person");

    private final String code;
    private final String message;
    private final String param;
}
