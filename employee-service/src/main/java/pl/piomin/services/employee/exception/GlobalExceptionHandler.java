package pl.piomin.services.employee.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DocumentException.class)
    public ResponseEntity<ErrorResponse> handleDocumentException(DocumentException documentException){
        ErrorResponse errorResponse = new ErrorResponse(
                documentException.getHttpStatus().value(), documentException.getErrorCode(),documentException.getMessage()
        );
         return ResponseEntity.status(documentException.getHttpStatus()).body(errorResponse);
    }
}
