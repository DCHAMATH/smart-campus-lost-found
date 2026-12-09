package com.smartcampus.lostfound.dto;

import jakarta.validation.constraints.NotNull;

/** DTOs used only by the admin panel. */
public final class AdminDtos {

    private AdminDtos() {
    }

    /** Numbers shown on the admin dashboard. */
    public record StatsDto(
            long totalItems,
            long lostItems,
            long foundItems,
            long matchedItems,
            long returnedItems,
            long pendingVerification,
            long totalUsers) {
    }

    /** Body of PATCH /api/admin/users/{id}/enabled */
    public record EnabledRequest(@NotNull(message = "enabled is required") Boolean enabled) {
    }
}
