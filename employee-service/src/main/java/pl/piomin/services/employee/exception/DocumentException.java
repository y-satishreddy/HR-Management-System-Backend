package pl.piomin.services.employee.exception;

import org.springframework.http.HttpStatus;
import pl.piomin.services.employee.enums.ErrorCodes;

public class DocumentException extends RuntimeException {
    private final ErrorCodes errorCode;
    private final HttpStatus httpStatus;
    public DocumentException(HttpStatus httpStatus, ErrorCodes errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
    public ErrorCodes getErrorCode() {
        return errorCode;
    }
}
