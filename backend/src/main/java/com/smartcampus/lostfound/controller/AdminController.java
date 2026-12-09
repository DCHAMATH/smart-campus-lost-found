package com.smartcampus.lostfound.controller;

import com.smartcampus.lostfound.dto.AdminDtos.EnabledRequest;
import com.smartcampus.lostfound.dto.AdminDtos.StatsDto;
import com.smartcampus.lostfound.dto.AuthDtos.UserDto;
import com.smartcampus.lostfound.dto.ItemDtos.ItemDto;
import com.smartcampus.lostfound.dto.ItemDtos.StatusRequest;
import com.smartcampus.lostfound.model.User;
import com.smartcampus.lostfound.service.AdminService;
import com.smartcampus.lostfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Admin panel API. SecurityConfig only lets users with role ADMIN reach /api/admin/**.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final ItemService itemService;

    public AdminController(AdminService adminService, ItemService itemService) {
        this.adminService = adminService;
        this.itemService = itemService;
    }

    @GetMapping("/stats")
    public StatsDto stats() {
        return adminService.stats();
    }

    /** GET /api/admin/items?verified=false -> reports waiting for verification */
    @GetMapping("/items")
    public List<ItemDto> items(@RequestParam(name = "verified", required = false) Boolean verified) {
        return adminService.items(verified);
    }

    @PatchMapping("/items/{id}/verify")
    public ItemDto verify(@PathVariable("id") Long id) {
        return adminService.verify(id);
    }

    @PatchMapping("/items/{id}/status")
    public ItemDto setStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusRequest request,
                             @AuthenticationPrincipal User admin) {
        return itemService.updateStatus(id, request.status(), admin);
    }

    /** Remove a false or inappropriate report. */
    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable("id") Long id, @AuthenticationPrincipal User admin) {
        itemService.delete(id, admin);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users")
    public List<UserDto> users() {
        return adminService.users();
    }

    /** Block (enabled=false) or unblock (enabled=true) a user. */
    @PatchMapping("/users/{id}/enabled")
    public UserDto setEnabled(@PathVariable("id") Long id, @Valid @RequestBody EnabledRequest request,
                              @AuthenticationPrincipal User admin) {
        return adminService.setEnabled(id, request.enabled(), admin);
    }
}
