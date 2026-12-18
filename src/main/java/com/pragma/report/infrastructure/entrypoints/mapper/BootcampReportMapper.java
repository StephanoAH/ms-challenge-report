package com.pragma.report.infrastructure.entrypoints.mapper;

import com.pragma.report.domain.model.BootcampReport;
import com.pragma.report.domain.model.EnrolledPersonReport;
import com.pragma.report.infrastructure.entrypoints.dto.BootcampReportDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BootcampReportMapper {
    BootcampReport toDomain(BootcampReportDTO dto);
    BootcampReportDTO toDTO(BootcampReport model);
    EnrolledPersonReport toPersonDomain(BootcampReportDTO.EnrolledPersonDTO dto);
}
