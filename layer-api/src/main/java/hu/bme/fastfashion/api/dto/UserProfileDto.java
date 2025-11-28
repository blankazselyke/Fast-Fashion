package hu.bme.fastfashion.api.dto;

import lombok.Data;

@Data
public class UserProfileDto {
    private String firstName;
    private String lastName;
    private String username;
}
