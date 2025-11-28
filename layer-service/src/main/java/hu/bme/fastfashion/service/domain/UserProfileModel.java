package hu.bme.fastfashion.service.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileModel {
    private String firstName;
    private String lastName;
    private String username;
}