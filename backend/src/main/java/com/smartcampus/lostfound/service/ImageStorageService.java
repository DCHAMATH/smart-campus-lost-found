package com.smartcampus.lostfound.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.smartcampus.lostfound.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * Stores item photos.
 * - Cloud: uploads to Cloudinary and returns its https URL (works on any cloud server).
 * - Local development (no CLOUDINARY_URL): saves into the "uploads" folder and returns "/uploads/<file>".
 */
@Service
public class ImageStorageService {

    private final Cloudinary cloudinary; // null when Cloudinary is not configured
    private final Path uploadDir;

    public ImageStorageService(@Value("${app.cloudinary.url}") String cloudinaryUrl,
                               @Value("${app.upload-dir}") String uploadDir) {
        this.cloudinary = (cloudinaryUrl == null || cloudinaryUrl.isBlank()) ? null : new Cloudinary(cloudinaryUrl);
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public boolean usesCloudinary() {
        return cloudinary != null;
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please choose an image file");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only image files are allowed");
        }

        try {
            if (cloudinary != null) {
                Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(),
                        ObjectUtils.asMap("folder", "smart-campus-lost-found", "resource_type", "image"));
                return (String) result.get("secure_url");
            }

            Files.createDirectories(uploadDir);
            String fileName = UUID.randomUUID() + extensionOf(file.getOriginalFilename());
            Files.copy(file.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the image");
        }
    }

    /** Keeps only a safe extension like ".jpg" or ".png". */
    private String extensionOf(String originalName) {
        if (originalName != null) {
            int dot = originalName.lastIndexOf('.');
            if (dot >= 0) {
                String ext = originalName.substring(dot).toLowerCase();
                if (ext.matches("\\.[a-z0-9]{1,5}")) {
                    return ext;
                }
            }
        }
        return ".jpg";
    }
}
