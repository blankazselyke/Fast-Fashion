package hu.bme.fastfashion.api.controller;

import hu.bme.fastfashion.service.FileStorageService;
import hu.bme.fastfashion.service.auth.model.UserPrincipal;
import hu.bme.fastfashion.service.exception.InvalidFileException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final FileStorageService fileStorageService;

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<String> uploadImage(@AuthenticationPrincipal UserPrincipal userPrincipal, @RequestPart("image") MultipartFile image) {
        try {
            String imageUuid = fileStorageService.saveImage(image, userPrincipal);
            return ResponseEntity.ok(imageUuid);

        } catch (InvalidFileException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Szerverhiba: " + ex.getMessage());
        }
    }
}