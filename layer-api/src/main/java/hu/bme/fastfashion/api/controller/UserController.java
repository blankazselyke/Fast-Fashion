package hu.bme.fastfashion.api.controller;

import hu.bme.fastfashion.api.dto.RegisterResponseDTO;
import hu.bme.fastfashion.api.dto.UserProfileDto;
import hu.bme.fastfashion.service.auth.UserService;
import hu.bme.fastfashion.service.auth.exception.UserNotFoundException;
import hu.bme.fastfashion.service.auth.model.UserPrincipal;
import hu.bme.fastfashion.service.domain.UserProfileModel;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ModelMapper modelMapper;

    @GetMapping("/profile")
    public UserProfileDto getProfile(@AuthenticationPrincipal UserPrincipal principal) {

        UserProfileModel model = userService.getUserProfile(principal.getUuid());
        return modelMapper.map(model, UserProfileDto.class);
    }

    @PutMapping("/profile")
    public UserProfileDto updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody UserProfileDto requestDto
    ) {
        if (requestDto.getFirstName().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The first name is missing!");
        }
        if (requestDto.getLastName().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The last name is missing!");
        }
        if (requestDto.getUsername().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The username is missing!");
        }
        UserProfileModel requestModel = modelMapper.map(requestDto, UserProfileModel.class);
        try {
            UserProfileModel updatedModel = userService.updateUserProfile(principal.getUuid(), requestModel);
            return modelMapper.map(updatedModel, UserProfileDto.class);
        }catch (UserNotFoundException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found", e);
        }catch (AuthenticationException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }
}