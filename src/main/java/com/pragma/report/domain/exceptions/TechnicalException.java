package com.pragma.report.domain.exceptions;

import com.pragma.report.domain.enums.TechnicalMessage;

public class TechnicalException extends ProcessorException {
    public TechnicalException(Throwable cause, TechnicalMessage technicalMessage) {
        super(cause, technicalMessage);
    }
}
