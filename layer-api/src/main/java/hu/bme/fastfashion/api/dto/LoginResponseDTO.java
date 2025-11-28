package hu.bme.fastfashion.api.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponseDTO {
    private boolean success;
    private  String message;
    private final String accessToken;
}
