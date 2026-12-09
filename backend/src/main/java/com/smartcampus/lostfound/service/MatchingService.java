package com.smartcampus.lostfound.service;

import com.smartcampus.lostfound.dto.ItemDtos.ItemDto;
import com.smartcampus.lostfound.dto.ItemDtos.MatchDto;
import com.smartcampus.lostfound.model.Item;
import com.smartcampus.lostfound.model.ItemStatus;
import com.smartcampus.lostfound.model.ItemType;
import com.smartcampus.lostfound.repository.ItemRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Suggests possible matches between LOST and FOUND reports.
 *
 * Score (0-100) = category (35) + common keywords (up to 35) + location (up to 15) + date (up to 15).
 * Only candidates with a score of at least MIN_SCORE are suggested, best first, max 5.
 */
@Service
public class MatchingService {

    static final int MIN_SCORE = 40;
    private static final int MAX_RESULTS = 5;

    /** Common words that say nothing about the item itself. */
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "and", "for", "with", "was", "were", "has", "have", "had", "this", "that", "near",
            "from", "found", "lost", "left", "item", "some", "very", "about", "inside", "small", "big",
            "please", "contact", "around", "floor", "room", "building", "campus", "my", "its", "are", "not");

    private final ItemRepository itemRepository;

    public MatchingService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<MatchDto> findMatches(Item source, boolean showContact) {
        if (!source.getStatus().isOpen()) {
            return List.of(); // already matched or returned
        }
        List<Item> candidates = itemRepository.findByTypeAndVerifiedTrueAndStatusIn(
                source.getType().opposite(), List.of(ItemStatus.LOST, ItemStatus.FOUND));

        return candidates.stream()
                .map(candidate -> score(source, candidate, showContact))
                .filter(match -> match.score() >= MIN_SCORE)
                .sorted(Comparator.comparingInt(MatchDto::score).reversed())
                .limit(MAX_RESULTS)
                .toList();
    }

    /** Compares two items. Package-private so the unit test can call it directly. */
    MatchDto score(Item source, Item candidate, boolean showContact) {
        int score = 0;
        List<String> reasons = new ArrayList<>();

        // 1) Category (35 points)
        if (source.getCategory() == candidate.getCategory()) {
            score += 35;
            reasons.add("Same category");
        }

        // 2) Keywords in title + description (7 points per common word, max 35)
        Set<String> common = keywords(source.getTitle() + " " + source.getDescription());
        common.retainAll(keywords(candidate.getTitle() + " " + candidate.getDescription()));
        if (!common.isEmpty()) {
            score += Math.min(35, common.size() * 7);
            reasons.add("Common words: " + common.stream().limit(5).collect(Collectors.joining(", ")));
        }

        // 3) Location (15 points if equal, 8 if they share a word such as "library")
        if (source.getLocation().trim().equalsIgnoreCase(candidate.getLocation().trim())) {
            score += 15;
            reasons.add("Same location");
        } else {
            Set<String> sharedPlace = keywords(source.getLocation());
            sharedPlace.retainAll(keywords(candidate.getLocation()));
            if (!sharedPlace.isEmpty()) {
                score += 8;
                reasons.add("Similar location");
            }
        }

        // 4) Date: an item cannot be found before it was lost (1 day tolerance)
        LocalDate lostDate = source.getType() == ItemType.LOST ? source.getEventDate() : candidate.getEventDate();
        LocalDate foundDate = source.getType() == ItemType.FOUND ? source.getEventDate() : candidate.getEventDate();
        long days = ChronoUnit.DAYS.between(lostDate, foundDate); // positive = found after lost
        if (days >= -1) {
            if (days <= 2) {
                score += 15;
                reasons.add("Dates are within 2 days");
            } else if (days <= 7) {
                score += 10;
                reasons.add("Dates are within a week");
            } else if (days <= 30) {
                score += 5;
                reasons.add("Dates are within a month");
            }
        }

        return new MatchDto(ItemDto.from(candidate, showContact), Math.min(score, 100), reasons);
    }

    /** "Black Samsung phone, cracked screen!" -> {black, samsung, phone, cracked, screen} */
    static Set<String> keywords(String text) {
        if (text == null) {
            return new LinkedHashSet<>();
        }
        return Arrays.stream(text.toLowerCase().split("[^\\p{L}\\p{N}]+"))
                .filter(word -> word.length() >= 3)
                .filter(word -> !STOP_WORDS.contains(word))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
