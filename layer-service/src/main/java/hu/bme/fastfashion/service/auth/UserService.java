package hu.bme.fastfashion.service.auth;

import hu.bme.fastfashion.data.entity.User;
import hu.bme.fastfashion.data.repository.UserRepository;
import hu.bme.fastfashion.service.auth.exception.*;
import hu.bme.fastfashion.service.auth.jwt.JwtIssuer;
import hu.bme.fastfashion.service.auth.model.UserPrincipal;
import hu.bme.fastfashion.service.domain.UserProfileModel;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtIssuer jwtIssuer;
    private final AuthenticationManager authenticationManager;
    private final ModelMapper modelMapper;

    private boolean validateUsername(String username) {
        if (username == null) return false;
        String trimmed = username.trim();
        if (trimmed.length() < 3 || trimmed.length() > 30) return false;
        // - must start with a letter
        // - allowed chars: letters, digits, dot, underscore, hyphen
        // - no consecutive special chars (., _, -)
        // - must end with a letter or digit
        String pattern = "^(?=.{3,30}$)(?!.*[._-]{2})[A-Za-z][A-Za-z0-9._-]*[A-Za-z0-9]$";
        return trimmed.matches(pattern);
    }

    private boolean validatePassword(String password) {
        if (password == null) return false;
        String trimmed = password.trim();
        // enforce length between 12 and 128
        if (trimmed.length() < 12 || trimmed.length() > 128) return false;

        // Basic composition rules:
        // - at least one lowercase
        // - at least one uppercase
        // - at least one digit
        // - at least one special character
        // - no whitespace
        // - no three identical characters in a row
        String compositionPattern = "^(?=.{12,128}$)(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^\\p{Alnum}\\s])(?!.*\\s)(?!.*(.)\\1\\1).+$";
        if (!trimmed.matches(compositionPattern)) return false;

        String lower = trimmed.toLowerCase();

        // 1) Reject common passwords / obvious patterns
        List<String> common = List.of(
            "password", "123456", "12345678", "qwerty", "abc123", "111111", "password1",
            "123456789", "1234567", "letmein", "welcome", "admin", "iloveyou", "qwerty123",
            "000000", "passw0rd", "master", "monkey", "dragon", "football", "baseball",
            "princess", "sunshine", "freedom", "whatever", "qazwsx", "trustno1"
        );
        for (String c : common) {
            if (lower.equals(c) || lower.contains(c)) return false;
        }

        // 2) Reject simple keyboard rows and short repeated keyboard sequences
        List<String> keyboard = List.of("qwerty", "asdf", "zxcv", "qaz", "1234", "4321");
        for (String k : keyboard) {
            if (lower.contains(k)) return false;
        }

        // 3) Reject long sequential character runs (ascending or descending) of length >= 4
        int seqThreshold = 4;
        char[] chars = lower.toCharArray();
        for (int start = 0; start <= chars.length - seqThreshold; start++) {
            // check ascending
            boolean asc = true;
            boolean desc = true;
            for (int i = 1; i < seqThreshold; i++) {
                if (chars[start + i] != chars[start + i - 1] + 1) asc = false;
                if (chars[start + i] != chars[start + i - 1] - 1) desc = false;
            }
            if (asc || desc) return false;
            // also check longer than threshold (sliding window)
            for (int end = start + seqThreshold; end < chars.length; end++) {
                boolean ascLong = true;
                boolean descLong = true;
                for (int i = start + 1; i <= end; i++) {
                    if (chars[i] != chars[i - 1] + 1) ascLong = false;
                    if (chars[i] != chars[i - 1] - 1) descLong = false;
                    if (!ascLong && !descLong) break;
                }
                if (ascLong || descLong) return false;
            }
        }

        // 4) Reject passwords that are simple repetition of a shorter substring (e.g. "abcabcabc")
        int len = lower.length();
        for (int subLen = 1; subLen <= len / 2; subLen++) {
            if (len % subLen != 0) continue;
            String part = lower.substring(0, subLen);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < len / subLen; i++) sb.append(part);
            if (sb.toString().equals(lower)) return false;
        }

        return true;
    }

    private boolean validateName(String name) {
        if (name == null) return false;
        String trimmed = name.trim();
        if (trimmed.isEmpty() || trimmed.length() > 50) return false;
        // Allow letters, spaces, hyphens, apostrophes and explicitly include 'ő','Ő', 'ű','Ű',
        String pattern = "^[A-Za-zÀ-ÖØ-öø-ÿőŐ '-]{1,50}$";
        return trimmed.matches(pattern);
    }

    public boolean registerUser(String username, String password, String firstName, String lastName) throws AuthenticationException {
        // Validate inputs and throw specific exceptions on failure
        if (!validateUsername(username)) throw new InvalidUsernameException("Invalid username");
        if (!validatePassword(password)) throw new InvalidPasswordException("Invalid password");
        if (!validateName(firstName)) throw new InvalidFirstNameException("Invalid first name");
        if (!validateName(lastName)) throw new InvalidLastNameException("Invalid last name");

        //Check for existing user
        if (userRepository.findByUsername(username).isPresent()) {
            throw new DuplicateUserException("Username already exists");
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPasswordHash(passwordEncoder.encode(password));
        newUser.setFirstName(firstName);
        newUser.setLastName(lastName);
        newUser.setUuid(UUID.randomUUID().toString());
        userRepository.save(newUser);

        // All validations passed — proceed with persistence / further logic.
        // ...existing registration/persistence code (create UserEntity, encode password, save, send email)...
        return true;
    }

    public String loginUser(String username, String password) throws AuthenticationException {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username,password)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        var principal = (UserPrincipal) authentication.getPrincipal();
        var roles = principal.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        var token = jwtIssuer.issue(principal.getUuid(), principal.getUsername(), roles);
        return token;
    }

    public UserProfileModel getUserProfile(String userUuid) {
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return modelMapper.map(user, UserProfileModel.class);
    }

    public UserProfileModel updateUserProfile(String userUuid, UserProfileModel requestModel) throws AuthenticationException, UserNotFoundException {
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (requestModel.getUsername() != null && !requestModel.getUsername().isBlank()) {
            if (!validateUsername(requestModel.getUsername())) {
                throw new InvalidUsernameException("Invalid username format");
            }
            if (!user.getUsername().equals(requestModel.getUsername()) &&
                    userRepository.existsByUsername(requestModel.getUsername())) {

                throw new DuplicateUserException("Username is already taken!");
            }
            user.setUsername(requestModel.getUsername());
        }

        if (requestModel.getFirstName() != null) {
            if (!validateName(requestModel.getFirstName())) throw new InvalidFirstNameException("Invalid first name");
            user.setFirstName(requestModel.getFirstName());
        }

        if (requestModel.getLastName() != null) {
            if (!validateName(requestModel.getLastName())) throw new InvalidLastNameException("Invalid last name");
            user.setLastName(requestModel.getLastName());
        }

        User savedUser = userRepository.save(user);
        return modelMapper.map(savedUser, UserProfileModel.class);
    }




}
