package hu.bme.fastfashion.service.auth.exception;

import org.springframework.security.core.AuthenticationException;

public class InvalidLastNameException extends AuthenticationException {
    public InvalidLastNameException(String message) {
        super(message);
    }

    public InvalidLastNameException(String message, Throwable cause) {
        super(message, cause);
    }


}
