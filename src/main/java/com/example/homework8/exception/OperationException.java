package com.example.homework8.exception;

import lombok.Getter;
import org.springframework.http.HttpStatusCode;

@Getter
public class OperationException extends RuntimeException {

    private final HttpStatusCode statusCode;

    public OperationException(String message, HttpStatusCode statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
}
