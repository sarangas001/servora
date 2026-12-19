package com.saranga.exception;

import org.springframework.http.HttpStatus;

public class UsersRoleException extends RuntimeException {

  private HttpStatus status;

    public UsersRoleException(HttpStatus status, String message) {
        super(message);
      this.status = status;
    }

    public static UsersRoleException AllReadyFoundUsersRoleException(String message)
    {
      return new UsersRoleException(HttpStatus.NOT_ACCEPTABLE, message);
    }

  public HttpStatus getStatus() {
    return status;
  }
}
