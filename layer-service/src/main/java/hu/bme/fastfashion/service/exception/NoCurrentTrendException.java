package hu.bme.fastfashion.service.exception;

public class NoCurrentTrendException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public NoCurrentTrendException() {
        super();
    }

    public NoCurrentTrendException(String message) {
        super(message);
    }

    public NoCurrentTrendException(String message, Throwable cause) {
        super(message, cause);
    }

    public NoCurrentTrendException(Throwable cause) {
        super(cause);
    }
}

