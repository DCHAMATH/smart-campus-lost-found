package com.smartcampus.lostfound.controller;

import com.smartcampus.lostfound.dto.ItemDtos.ItemDto;
import com.smartcampus.lostfound.dto.ItemDtos.ItemRequest;
import com.smartcampus.lostfound.dto.ItemDtos.MatchDto;
import com.smartcampus.lostfound.dto.ItemDtos.StatusRequest;
import com.smartcampus.lostfound.model.Category;
import com.smartcampus.lostfound.model.ItemStatus;
import com.smartcampus.lostfound.model.ItemType;
import com.smartcampus.lostfound.model.User;
import com.smartcampus.lostfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * REST endpoints for lost & found items.
 *
 * GET    /api/items                    search & filter (public)
 * GET    /api/items/{id}               one item (public if verified)
 * GET    /api/items/{id}/matches       suggested matches (public if verified)
 * GET    /api/items/mine               my reports (login)
 * POST   /api/items                    create report (login)
 * PUT    /api/items/{id}               edit report (owner/admin)
 * DELETE /api/items/{id}               delete report (owner/admin)
 * PATCH  /api/items/{id}/status        mark returned / reopen (owner/admin)
 * POST   /api/items/{id}/match/{other} confirm a match (owner of either item/admin)
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemDto> search(
            @RequestParam(name = "type", required = false) ItemType type,
            @RequestParam(name = "category", required = false) Category category,
            @RequestParam(name = "status", required = false) ItemStatus status,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "location", required = false) String location,
            @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @AuthenticationPrincipal User viewer) {
        return itemService.search(type, category, status, q, location, from, to, viewer);
    }

    @GetMapping("/mine")
    public List<ItemDto> mine(@AuthenticationPrincipal User user) {
        return itemService.myItems(user);
    }

    @GetMapping("/{id}")
    public ItemDto get(@PathVariable("id") Long id, @AuthenticationPrincipal User viewer) {
        return itemService.getById(id, viewer);
    }

    @GetMapping("/{id}/matches")
    public List<MatchDto> matches(@PathVariable("id") Long id, @AuthenticationPrincipal User viewer) {
        return itemService.suggestMatches(id, viewer);
    }

    @PostMapping
    public ResponseEntity<ItemDto> create(@Valid @RequestBody ItemRequest request,
                                          @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(itemService.create(request, user));
    }

    @PutMapping("/{id}")
    public ItemDto update(@PathVariable("id") Long id, @Valid @RequestBody ItemRequest request,
                          @AuthenticationPrincipal User user) {
        return itemService.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id, @AuthenticationPrincipal User user) {
        itemService.delete(id, user);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ItemDto updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusRequest request,
                                @AuthenticationPrincipal User user) {
        return itemService.updateStatus(id, request.status(), user);
    }

    @PostMapping("/{id}/match/{otherId}")
    public ItemDto confirmMatch(@PathVariable("id") Long id, @PathVariable("otherId") Long otherId,
                                @AuthenticationPrincipal User user) {
        return itemService.confirmMatch(id, otherId, user);
    }
}
