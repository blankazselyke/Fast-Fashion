package hu.bme.fastfashion.service.auth.exception;

import org.springframework.security.core.AuthenticationException;

public class InvalidFirstNameException extends AuthenticationException {
    public InvalidFirstNameException(String message) {
        super(message);
    }

    public InvalidFirstNameException(String message, Throwable cause) {
        super(message, cause);
    }

}
