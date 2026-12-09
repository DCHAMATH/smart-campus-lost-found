package com.smartcampus.lostfound.service;

import com.smartcampus.lostfound.dto.ItemDtos.MatchDto;
import com.smartcampus.lostfound.model.Category;
import com.smartcampus.lostfound.model.Item;
import com.smartcampus.lostfound.model.ItemStatus;
import com.smartcampus.lostfound.model.ItemType;
import com.smartcampus.lostfound.model.Role;
import com.smartcampus.lostfound.model.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the matching algorithm. No database or Spring needed:
 * we create Item objects in memory and call score(...) directly.
 * Run with:  mvn test
 */
class MatchingServiceTest {

    private final MatchingService matchingService = new MatchingService(null);
    private final User reporter = new User("Test User", "test@campus.lv", "hash", Role.USER);
    private final LocalDate today = LocalDate.of(2026, 12, 1);

    @Test
    void similarPhoneReportsGetHighScore() {
        Item lost = item(ItemType.LOST, "Black Samsung phone", "Black Samsung with blue case",
                Category.PHONE, "Main Library", today);
        Item found = item(ItemType.FOUND, "Samsung phone", "Found a black Samsung phone in a blue case",
                Category.PHONE, "Main Library", today.plusDays(1));

        MatchDto match = matchingService.score(lost, found, false);

        assertThat(match.score()).isGreaterThanOrEqualTo(80);
        assertThat(match.reasons()).contains("Same category", "Same location", "Dates are within 2 days");
    }

    @Test
    void unrelatedReportsAreBelowThreshold() {
        Item lost = item(ItemType.LOST, "Blue backpack", "Nike backpack with notebooks",
                Category.BAG, "Sports Hall", today);
        Item found = item(ItemType.FOUND, "Car keys", "Toyota key with a black remote",
                Category.KEYS, "Parking Area", today.plusDays(20));

        MatchDto match = matchingService.score(lost, found, false);

        assertThat(match.score()).isLessThan(MatchingService.MIN_SCORE);
    }

    @Test
    void itemFoundBeforeItWasLostGetsNoDatePoints() {
        Item lost = item(ItemType.LOST, "Keys", "Keys", Category.KEYS, "Canteen", today);
        Item found = item(ItemType.FOUND, "Keys", "Keys", Category.KEYS, "Canteen", today.minusDays(10));

        MatchDto match = matchingService.score(lost, found, false);

        assertThat(match.reasons()).noneMatch(reason -> reason.startsWith("Dates"));
    }

    @Test
    void keywordsIgnoreShortAndCommonWords() {
        Set<String> words = MatchingService.keywords("Lost my black phone near the library!");

        assertThat(words).containsExactly("black", "phone", "library");
    }

    private Item item(ItemType type, String title, String description, Category category,
                      String location, LocalDate date) {
        Item item = new Item();
        item.setType(type);
        item.setTitle(title);
        item.setDescription(description);
        item.setCategory(category);
        item.setLocation(location);
        item.setEventDate(date);
        item.setStatus(ItemStatus.initialFor(type));
        item.setVerified(true);
        item.setReporter(reporter);
        return item;
    }
}
