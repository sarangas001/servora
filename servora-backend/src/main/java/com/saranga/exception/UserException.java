package com.saranga.exception;

import org.springframework.http.HttpStatus;

public class UserException extends RuntimeException
{
    private HttpStatus status;

    public UserException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static UserException passwordNotMatched(String message)
    {
      return new UserException(HttpStatus.NOT_FOUND, message);
    }

    public static UserException imageProcessingException(String message)
    {
        return new UserException(HttpStatus.BAD_REQUEST, message);
    }

    public HttpStatus getStatus() {
        return status;
    }
}
