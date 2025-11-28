package hu.bme.fastfashion.service;

import hu.bme.fastfashion.data.entity.Image;
import hu.bme.fastfashion.data.entity.User;
import hu.bme.fastfashion.data.repository.ImageRepository;
import hu.bme.fastfashion.data.repository.UserRepository;
import hu.bme.fastfashion.service.auth.model.UserPrincipal;
import hu.bme.fastfashion.service.exception.InvalidFileException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadLocation;
    private final long MAX_SIZE_BYTES = 5L * 1024L * 1024L; // 5 MB
    private final ImageRepository imageRepository;
    private final UserRepository userRepository;

    @Autowired
    public FileStorageService(ImageRepository imageRepository, UserRepository userRepository,
                              @Value("${app.file-storage.upload-dir:uploads}") String uploadDir) {
        this.imageRepository = imageRepository;
        this.userRepository = userRepository;
        this.uploadLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadLocation);
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült létrehozni az upload könyvtárat: " + this.uploadLocation, e);
        }
    }

    public Resource loadImage(UserPrincipal user, String uuid) throws IOException, AccessDeniedException {
        Image img = imageRepository.findByUuid(uuid).orElse(null);

        if (img == null) {
            throw new IOException("Cannot find image.");
        }

        if(!img.getOwner().getUuid().equals(user.getUuid())) {
            throw new AccessDeniedException("Access denied for this image.");
        }

        Path imagePath = Paths.get(img.getPath());

        return new FileSystemResource(imagePath);
    }

    public String saveImage(MultipartFile file, UserPrincipal user) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("A fájl üres vagy hiányzik.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new InvalidFileException("Csak képfájl tölthető fel.");
        }

        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidFileException("A fájl túl nagy. Maximum 5MB engedélyezett.");
        }

        String original = StringUtils.getFilename(file.getOriginalFilename());
        String ext = null;
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.') + 1);
        }

        String uuid = UUID.randomUUID().toString();

        User userEntity = userRepository.findByUuid(user.getUuid()).orElseThrow();

        String filename = uuid + (ext != null ? "." + ext : "");
        Path target = uploadLocation.resolve(filename).normalize();

        Image image = new Image();
        image.setUuid(uuid);
        image.setPath(target.toString());
        image.setOwner(userEntity);
        image.setCreated(LocalDateTime.now());
        imageRepository.save(image);

        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return uuid;
        } catch (IOException e) {
            throw new IOException("Fájl mentése sikertelen.", e);
        }
    }
}
