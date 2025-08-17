package com.example.homework8.exception;

import lombok.Data;
import org.springframework.http.HttpStatusCode;

import java.time.LocalDateTime;

@Data
public class BaseExceptionResponse {

    private HttpStatusCode statusCode;
    private String message;
    private LocalDateTime timestamp;

    public BaseExceptionResponse(HttpStatusCode statusCode, String message) {
        this.statusCode = statusCode;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}
