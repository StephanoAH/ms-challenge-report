package com.pragma.report.domain.exceptions;

import com.pragma.report.domain.enums.TechnicalMessage;

public class BusinessException extends ProcessorException {
    public BusinessException(TechnicalMessage technicalMessage) {
        super(technicalMessage.getMessage(), technicalMessage);
    }
}
