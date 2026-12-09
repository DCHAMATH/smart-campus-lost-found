package com.smartcampus.lostfound.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** A lost or found report. Mapped to the "items" table. Indexes speed up the search filters. */
@Entity
@Table(name = "items", indexes = {
        @Index(name = "idx_items_type_status", columnList = "item_type, status"),
        @Index(name = "idx_items_category", columnList = "category"),
        @Index(name = "idx_items_event_date", columnList = "event_date")
})
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, columnDefinition = "varchar(10)")
    private ItemType type;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    // stored as text (VARCHAR) so a new category only needs a change in Category.java, not in the database
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(30)")
    private Category category;

    /** Where the item was lost or found, e.g. "Main Library, 2nd floor". */
    @Column(nullable = false, length = 150)
    private String location;

    /** The day the item was lost or found. */
    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    /** Cloudinary URL (or /uploads/... when running locally without Cloudinary). */
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private ItemStatus status;

    /** New reports must be verified by an admin before they appear publicly. */
    @Column(nullable = false)
    private boolean verified = false;

    /** Many items can belong to one user -> foreign key reporter_id. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    /** When a lost item is matched with a found item, both point to each other. */
    @ManyToOne
    @JoinColumn(name = "matched_item_id")
    private Item matchedItem;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public ItemType getType() { return type; }
    public void setType(ItemType type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public ItemStatus getStatus() { return status; }
    public void setStatus(ItemStatus status) { this.status = status; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public User getReporter() { return reporter; }
    public void setReporter(User reporter) { this.reporter = reporter; }
    public Item getMatchedItem() { return matchedItem; }
    public void setMatchedItem(Item matchedItem) { this.matchedItem = matchedItem; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
