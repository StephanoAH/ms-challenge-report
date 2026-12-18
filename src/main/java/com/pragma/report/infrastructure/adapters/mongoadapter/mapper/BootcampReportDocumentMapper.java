package com.pragma.report.infrastructure.adapters.mongoadapter.mapper;

import com.pragma.report.domain.model.BootcampReport;
import com.pragma.report.infrastructure.adapters.mongoadapter.document.BootcampReportDocument;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BootcampReportDocumentMapper {
    BootcampReport toModel(BootcampReportDocument document);
    BootcampReportDocument toDocument(BootcampReport report);
}
