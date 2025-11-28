package hu.bme.fastfashion.service.auth.exception;

import org.springframework.security.core.AuthenticationException;

public class DuplicateUserException extends AuthenticationException {
    public DuplicateUserException(String message) {
        super(message);
    }

    public DuplicateUserException(String message, Throwable cause) {
        super(message, cause);
    }

}
