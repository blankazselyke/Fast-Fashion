package hu.bme.fastfashion.api.controller;


import hu.bme.fastfashion.api.dto.LoginRequestDTO;
import hu.bme.fastfashion.api.dto.LoginResponseDTO;
import hu.bme.fastfashion.api.dto.RegisterRequestDTO;
import hu.bme.fastfashion.api.dto.RegisterResponseDTO;
import hu.bme.fastfashion.service.auth.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Validated LoginRequestDTO request) {
        String username = request.getUsername();
        String password = request.getPassword();
        if (request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    LoginResponseDTO.builder()
                            .success(false)
                            .message("The password is missing!")
                            .build()
            );
        }
        if (request.getUsername().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    LoginResponseDTO.builder()
                            .success(false)
                            .message("The username is missing!")
                            .build()
            );
        }
        try{
        String token = userService.loginUser(username, password);
        return ResponseEntity.ok(
                LoginResponseDTO.builder()
                        .accessToken(token)
                        .success(true)
                        .build());
        } catch (AuthenticationException e) {
            return ResponseEntity.status(403).body(
                    LoginResponseDTO.builder()
                            .success(false)
                            .message(e.getMessage())
                            .build());
        }

    }

    @Transactional
    @PostMapping("/auth/register")
    public ResponseEntity<RegisterResponseDTO> register(@RequestBody @Validated RegisterRequestDTO request) {

        if (request.getFirstName().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    RegisterResponseDTO.builder()
                            .registrationSuccessful(false)
                            .message("The first name is missing!")
                            .build()
            );
        }
        if (request.getLastName().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    RegisterResponseDTO.builder()
                            .registrationSuccessful(false)
                            .message("The last name is missing!")
                            .build()
            );
        }
        if (request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    RegisterResponseDTO.builder()
                            .registrationSuccessful(false)
                            .message("The password is missing!")
                            .build()
            );
        }
        if (request.getUsername().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    RegisterResponseDTO.builder()
                            .registrationSuccessful(false)
                            .message("The username is missing!")
                            .build()
            );
        }
        String firstName = request.getFirstName();
        String lastName = request.getLastName();
        String username = request.getUsername();
        String password = request.getPassword();

        try {
            boolean registrationSuccessful = userService.registerUser(username, password, firstName, lastName);
            return ResponseEntity.ok(
                    RegisterResponseDTO.builder()
                            .registrationSuccessful(registrationSuccessful)
                            .message("You have successfully registered!")
                            .build()
            );
        } catch (AuthenticationException e) {
            return ResponseEntity.badRequest().body(
                    RegisterResponseDTO.builder()
                            .registrationSuccessful(false)
                            .message(e.getMessage())
                            .build()
            );
        }
    }
}
