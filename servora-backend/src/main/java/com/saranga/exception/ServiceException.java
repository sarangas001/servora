package com.saranga.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ServiceException extends RuntimeException {
    private final HttpStatus status;

    public ServiceException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static ServiceException DurationNotFound(String message)
    {
        return new ServiceException(HttpStatus.NOT_FOUND, message);
    }



}
