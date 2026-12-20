package com.saranga.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException
{

  private HttpStatus status;
  public BusinessException(HttpStatus status,String message) {
    super(message);
    this.status = status;
  }

  public static BusinessException notFoundException(String message)
  {
    return new BusinessException(HttpStatus.NOT_FOUND, message);
  }

  public HttpStatus getStatus() {
    return status;
  }
}
