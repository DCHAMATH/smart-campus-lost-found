package com.smartcampus.lostfound.controller;

import com.smartcampus.lostfound.dto.ItemDtos.UploadResponse;
import com.smartcampus.lostfound.service.ImageStorageService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * POST /api/uploads/image (multipart/form-data, field "file") -> {"url": "https://res.cloudinary.com/..."}
 * The frontend uploads the photo first, then sends the returned URL inside the item JSON.
 */
@RestController
@RequestMapping("/api/uploads")
public class UploadController {

    private final ImageStorageService imageStorageService;

    public UploadController(ImageStorageService imageStorageService) {
        this.imageStorageService = imageStorageService;
    }

    @PostMapping("/image")
    public UploadResponse uploadImage(@RequestParam("file") MultipartFile file) {
        return new UploadResponse(imageStorageService.store(file));
    }
}
