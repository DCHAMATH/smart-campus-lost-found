package com.smartcampus.lostfound.dto;

import com.smartcampus.lostfound.model.Category;
import com.smartcampus.lostfound.model.Item;
import com.smartcampus.lostfound.model.ItemStatus;
import com.smartcampus.lostfound.model.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Request/response objects (DTOs) for lost & found items. */
public final class ItemDtos {

    private ItemDtos() {
    }

    /** Body of POST /api/items (create) and PUT /api/items/{id} (update). */
    public record ItemRequest(
            @NotNull(message = "Choose LOST or FOUND")
            ItemType type,

            @NotBlank(message = "Title is required")
            @Size(max = 120, message = "Title is too long (max 120 characters)")
            String title,

            @NotBlank(message = "Description is required")
            @Size(max = 1000, message = "Description is too long (max 1000 characters)")
            String description,

            @NotNull(message = "Category is required")
            Category category,

            @NotBlank(message = "Location is required")
            @Size(max = 150, message = "Location is too long")
            String location,

            @NotNull(message = "Date is required")
            @PastOrPresent(message = "Date cannot be in the future")
            LocalDate eventDate,

            @Size(max = 500)
            String imageUrl) {
    }

    /** What the API sends back for an item. */
    public record ItemDto(
            Long id,
            ItemType type,
            String title,
            String description,
            Category category,
            String location,
            LocalDate eventDate,
            String imageUrl,
            ItemStatus status,
            boolean verified,
            Long reporterId,
            String reporterName,
            String reporterEmail,
            Long matchedItemId,
            String matchedItemTitle,
            LocalDateTime createdAt) {

        /**
         * @param showContact the reporter's email is only shown to logged-in users
         */
        public static ItemDto from(Item item, boolean showContact) {
            Item matched = item.getMatchedItem();
            return new ItemDto(
                    item.getId(),
                    item.getType(),
                    item.getTitle(),
                    item.getDescription(),
                    item.getCategory(),
                    item.getLocation(),
                    item.getEventDate(),
                    item.getImageUrl(),
                    item.getStatus(),
                    item.isVerified(),
                    item.getReporter().getId(),
                    item.getReporter().getFullName(),
                    showContact ? item.getReporter().getEmail() : null,
                    matched == null ? null : matched.getId(),
                    matched == null ? null : matched.getTitle(),
                    item.getCreatedAt());
        }
    }

    /** One suggested match: the other item, a score from 0 to 100 and the reasons. */
    public record MatchDto(ItemDto item, int score, List<String> reasons) {
    }

    /** Body of PATCH /api/items/{id}/status */
    public record StatusRequest(@NotNull(message = "Status is required") ItemStatus status) {
    }

    /** Response of POST /api/uploads/image */
    public record UploadResponse(String url) {
    }
}
