package hu.bme.fastfashion.api.controller;

import hu.bme.fastfashion.service.FileStorageService;
import hu.bme.fastfashion.service.auth.model.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.nio.file.Files;


@Controller
@RequestMapping("/api/content")
@RequiredArgsConstructor
public class ContentController {

    private final FileStorageService fileStorageService;

    @GetMapping("image/{imageuuid}")
    public ResponseEntity<Resource> getImageWithAutoType(@AuthenticationPrincipal UserPrincipal user, @PathVariable String imageuuid) throws IOException {
        try {
            Resource image = fileStorageService.loadImage(user, imageuuid);

            // Auto-detect content type
            String contentType = Files.probeContentType(image.getFile().toPath());
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            return ResponseEntity
                    .ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(image);
        }catch (IOException ex) {
            return ResponseEntity.internalServerError().build();
        }catch (AccessDeniedException ex) {
            return ResponseEntity.status(403).build();
        }

    }
}
