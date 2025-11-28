package hu.bme.fastfashion.api.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RegisterResponseDTO {
    private final boolean registrationSuccessful;
    private final String message;
}
