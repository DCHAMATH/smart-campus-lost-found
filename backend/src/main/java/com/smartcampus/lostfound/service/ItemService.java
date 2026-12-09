package com.smartcampus.lostfound.service;

import com.smartcampus.lostfound.dto.ItemDtos.ItemDto;
import com.smartcampus.lostfound.dto.ItemDtos.ItemRequest;
import com.smartcampus.lostfound.dto.ItemDtos.MatchDto;
import com.smartcampus.lostfound.exception.ApiException;
import com.smartcampus.lostfound.model.Category;
import com.smartcampus.lostfound.model.Item;
import com.smartcampus.lostfound.model.ItemStatus;
import com.smartcampus.lostfound.model.ItemType;
import com.smartcampus.lostfound.model.User;
import com.smartcampus.lostfound.repository.ItemRepository;
import com.smartcampus.lostfound.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Business logic for lost & found reports: search, create, edit, delete, status changes and matching.
 * Every public method runs in a database transaction (@Transactional on the class).
 */
@Service
@Transactional
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final MatchingService matchingService;

    public ItemService(ItemRepository itemRepository, UserRepository userRepository,
                       MatchingService matchingService) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.matchingService = matchingService;
    }

    // ------------------------------------------------------------------ read

    @Transactional(readOnly = true)
    public List<ItemDto> search(ItemType type, Category category, ItemStatus status, String q,
                                String location, LocalDate from, LocalDate to, User viewer) {
        String keyword = isBlank(q) ? null : "%" + q.trim().toLowerCase() + "%";
        String place = isBlank(location) ? null : "%" + location.trim().toLowerCase() + "%";
        return itemRepository.search(type, category, status, keyword, place, from, to).stream()
                .map(item -> ItemDto.from(item, viewer != null))
                .toList();
    }

    @Transactional(readOnly = true)
    public ItemDto getById(Long id, User viewer) {
        Item item = findVisible(id, viewer);
        return ItemDto.from(item, viewer != null);
    }

    @Transactional(readOnly = true)
    public List<ItemDto> myItems(User user) {
        return itemRepository.findByReporterIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(item -> ItemDto.from(item, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MatchDto> suggestMatches(Long id, User viewer) {
        Item item = findVisible(id, viewer);
        return matchingService.findMatches(item, viewer != null);
    }

    // ------------------------------------------------------------------ write

    public ItemDto create(ItemRequest request, User user) {
        Item item = new Item();
        apply(request, item);
        item.setStatus(ItemStatus.initialFor(request.type()));
        item.setReporter(userRepository.getReferenceById(user.getId()));
        // reports made by an admin are trusted; all other reports wait for verification
        item.setVerified(user.isAdmin());
        return ItemDto.from(itemRepository.save(item), true);
    }

    public ItemDto update(Long id, ItemRequest request, User user) {
        Item item = findOrThrow(id);
        requireOwnerOrAdmin(item, user);
        if (item.getStatus().isOpen()) {
            item.setStatus(ItemStatus.initialFor(request.type())); // type may have been corrected
        } else if (item.getType() != request.type()) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot change the type of a matched or returned item");
        }
        apply(request, item);
        return ItemDto.from(item, true);
    }

    public void delete(Long id, User user) {
        Item item = findOrThrow(id);
        requireOwnerOrAdmin(item, user);
        // reopen the other side of a match so it does not point to a deleted row
        for (Item other : itemRepository.findByMatchedItem(item)) {
            other.setMatchedItem(null);
            if (other.getStatus() == ItemStatus.MATCHED) {
                other.setStatus(ItemStatus.initialFor(other.getType()));
            }
        }
        itemRepository.delete(item);
    }

    /**
     * Allowed changes:
     * - RETURNED: case closed (the matched item is closed too)
     * - LOST / FOUND: reopen the report (removes an existing match)
     * MATCHED is set only through confirmMatch().
     */
    public ItemDto updateStatus(Long id, ItemStatus newStatus, User user) {
        Item item = findOrThrow(id);
        requireOwnerOrAdmin(item, user);

        switch (newStatus) {
            case RETURNED -> {
                item.setStatus(ItemStatus.RETURNED);
                if (item.getMatchedItem() != null) {
                    item.getMatchedItem().setStatus(ItemStatus.RETURNED);
                }
            }
            case LOST, FOUND -> {
                if (newStatus != ItemStatus.initialFor(item.getType())) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "A " + item.getType() + " report can only be reopened as " + item.getType());
                }
                unlink(item);
                item.setStatus(newStatus);
            }
            case MATCHED -> throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Use 'Confirm match' to link a lost item with a found item");
        }
        return ItemDto.from(item, true);
    }

    /** Links a LOST report with a FOUND report. Caller must own one of them (or be admin). */
    public ItemDto confirmMatch(Long id, Long otherId, User user) {
        Item item = findOrThrow(id);
        Item other = findOrThrow(otherId);

        if (item.getType() == other.getType()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A match must link one LOST and one FOUND report");
        }
        if (!canManage(item, user) && !canManage(other, user)) {
            throw ApiException.forbidden();
        }
        if (!item.getStatus().isOpen() || !other.getStatus().isOpen()) {
            throw new ApiException(HttpStatus.CONFLICT, "One of the items is already matched or returned");
        }
        if (!item.isVerified() || !other.isVerified()) {
            throw new ApiException(HttpStatus.CONFLICT, "Both reports must be verified first");
        }

        item.setMatchedItem(other);
        other.setMatchedItem(item);
        item.setStatus(ItemStatus.MATCHED);
        other.setStatus(ItemStatus.MATCHED);
        return ItemDto.from(item, true);
    }

    // ------------------------------------------------------------------ helpers

    private void apply(ItemRequest request, Item item) {
        item.setType(request.type());
        item.setTitle(request.title().trim());
        item.setDescription(request.description().trim());
        item.setCategory(request.category());
        item.setLocation(request.location().trim());
        item.setEventDate(request.eventDate());
        item.setImageUrl(isBlank(request.imageUrl()) ? null : request.imageUrl().trim());
    }

    private void unlink(Item item) {
        Item other = item.getMatchedItem();
        if (other != null) {
            other.setMatchedItem(null);
            if (other.getStatus() == ItemStatus.MATCHED) {
                other.setStatus(ItemStatus.initialFor(other.getType()));
            }
            item.setMatchedItem(null);
        }
    }

    Item findOrThrow(Long id) {
        return itemRepository.findById(id).orElseThrow(() -> ApiException.notFound("Item"));
    }

    /** Unverified items are only visible to their owner and to admins. */
    private Item findVisible(Long id, User viewer) {
        Item item = findOrThrow(id);
        if (!item.isVerified() && !canManage(item, viewer)) {
            throw ApiException.notFound("Item");
        }
        return item;
    }

    static boolean canManage(Item item, User user) {
        return user != null && (user.isAdmin() || item.getReporter().getId().equals(user.getId()));
    }

    private void requireOwnerOrAdmin(Item item, User user) {
        if (!canManage(item, user)) {
            throw ApiException.forbidden();
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
