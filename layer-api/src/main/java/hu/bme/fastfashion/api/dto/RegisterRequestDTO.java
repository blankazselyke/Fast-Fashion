package hu.bme.fastfashion.api.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RegisterRequestDTO {
    private String firstName;
    private String lastName;
    private String username;
    private String password;
}
