package com.smartcampus.lostfound.service;

import com.smartcampus.lostfound.dto.AdminDtos.StatsDto;
import com.smartcampus.lostfound.dto.AuthDtos.UserDto;
import com.smartcampus.lostfound.dto.ItemDtos.ItemDto;
import com.smartcampus.lostfound.exception.ApiException;
import com.smartcampus.lostfound.model.Item;
import com.smartcampus.lostfound.model.ItemStatus;
import com.smartcampus.lostfound.model.ItemType;
import com.smartcampus.lostfound.model.User;
import com.smartcampus.lostfound.repository.ItemRepository;
import com.smartcampus.lostfound.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Admin-only operations: dashboard numbers, verifying reports, managing users. */
@Service
@Transactional
public class AdminService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    public AdminService(ItemRepository itemRepository, UserRepository userRepository) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public StatsDto stats() {
        return new StatsDto(
                itemRepository.count(),
                itemRepository.countByType(ItemType.LOST),
                itemRepository.countByType(ItemType.FOUND),
                itemRepository.countByStatus(ItemStatus.MATCHED),
                itemRepository.countByStatus(ItemStatus.RETURNED),
                itemRepository.countByVerifiedFalse(),
                userRepository.count());
    }

    /** @param verified null = all items, false = waiting for verification, true = verified */
    @Transactional(readOnly = true)
    public List<ItemDto> items(Boolean verified) {
        List<Item> items = verified == null
                ? itemRepository.findAllByOrderByCreatedAtDesc()
                : itemRepository.findByVerifiedOrderByCreatedAtDesc(verified);
        return items.stream().map(item -> ItemDto.from(item, true)).toList();
    }

    public ItemDto verify(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> ApiException.notFound("Item"));
        item.setVerified(true);
        return ItemDto.from(item, true);
    }

    @Transactional(readOnly = true)
    public List<UserDto> users() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream().map(UserDto::from).toList();
    }

    public UserDto setEnabled(Long userId, boolean enabled, User admin) {
        if (userId.equals(admin.getId()) && !enabled) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot block your own account");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> ApiException.notFound("User"));
        user.setEnabled(enabled);
        return UserDto.from(user);
    }
}
