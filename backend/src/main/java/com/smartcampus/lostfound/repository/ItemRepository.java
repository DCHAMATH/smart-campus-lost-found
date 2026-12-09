package com.smartcampus.lostfound.repository;

import com.smartcampus.lostfound.model.Category;
import com.smartcampus.lostfound.model.Item;
import com.smartcampus.lostfound.model.ItemStatus;
import com.smartcampus.lostfound.model.ItemType;
import com.smartcampus.lostfound.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    /**
     * Search & filter for the public "Browse" page.
     * Every filter is optional: when a parameter is NULL its condition is skipped.
     * keyword and location must already be in the form "%text%" (lower case).
     */
    @Query("""
            SELECT i FROM Item i
            WHERE i.verified = true
              AND (:type IS NULL OR i.type = :type)
              AND (:category IS NULL OR i.category = :category)
              AND (:status IS NULL OR i.status = :status)
              AND (:keyword IS NULL
                   OR LOWER(i.title) LIKE :keyword
                   OR LOWER(i.description) LIKE :keyword)
              AND (:location IS NULL OR LOWER(i.location) LIKE :location)
              AND (:fromDate IS NULL OR i.eventDate >= :fromDate)
              AND (:toDate IS NULL OR i.eventDate <= :toDate)
            ORDER BY i.createdAt DESC
            """)
    List<Item> search(@Param("type") ItemType type,
                      @Param("category") Category category,
                      @Param("status") ItemStatus status,
                      @Param("keyword") String keyword,
                      @Param("location") String location,
                      @Param("fromDate") LocalDate fromDate,
                      @Param("toDate") LocalDate toDate);

    /** "My reports" page. */
    List<Item> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    /** Admin panel lists. */
    List<Item> findAllByOrderByCreatedAtDesc();

    List<Item> findByVerifiedOrderByCreatedAtDesc(boolean verified);

    /** Candidates for the matching algorithm: opposite type, verified, still open. */
    List<Item> findByTypeAndVerifiedTrueAndStatusIn(ItemType type, Collection<ItemStatus> statuses);

    /** Items that point to the given item (used before deleting it). */
    List<Item> findByMatchedItem(Item matchedItem);

    // ----- counters for the admin dashboard -----
    long countByType(ItemType type);

    long countByStatus(ItemStatus status);

    long countByVerifiedFalse();
}
