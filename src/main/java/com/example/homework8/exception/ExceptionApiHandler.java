package com.example.homework8.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ExceptionApiHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(OperationException.class)
    public ResponseEntity<?> handleApplicationException(OperationException e) {
        BaseExceptionResponse exceptionResponse = new BaseExceptionResponse(e.getStatusCode(), e.getMessage());
        return ResponseEntity.status(e.getStatusCode()).body(exceptionResponse);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<?> handleApplicationException(NotFoundException e) {
        BaseExceptionResponse exceptionResponse = new BaseExceptionResponse(e.getStatusCode(), e.getMessage());
        return ResponseEntity.status(e.getStatusCode()).body(exceptionResponse);
    }

    @ExceptionHandler(LimitException.class)
    public ResponseEntity<?> handleApplicationException(LimitException e) {
        BaseExceptionResponse exceptionResponse = new BaseExceptionResponse(e.getStatusCode(), e.getMessage());
        return ResponseEntity.status(e.getStatusCode()).body(exceptionResponse);
    }
}
