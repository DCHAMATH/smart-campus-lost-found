package com.smartcampus.lostfound.controller;

import com.smartcampus.lostfound.service.ImageStorageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/** GET /api/health -> quick check that the deployed backend is running. */
@RestController
public class HealthController {

    private final ImageStorageService imageStorageService;

    public HealthController(ImageStorageService imageStorageService) {
        this.imageStorageService = imageStorageService;
    }

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "imageStorage", imageStorageService.usesCloudinary() ? "cloudinary" : "local",
                "serverTime", LocalDateTime.now().toString());
    }
}
