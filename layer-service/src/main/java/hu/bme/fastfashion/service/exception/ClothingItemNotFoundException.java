package hu.bme.fastfashion.service.exception;

public class ClothingItemNotFoundException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public ClothingItemNotFoundException() {
        super();
    }

    public ClothingItemNotFoundException(String message) {
        super(message);
    }

    public ClothingItemNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public ClothingItemNotFoundException(Throwable cause) {
        super(cause);
    }
}

