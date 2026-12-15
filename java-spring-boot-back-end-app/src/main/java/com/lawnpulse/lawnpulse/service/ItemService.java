package com.lawnpulse.lawnpulse.service;

import com.lawnpulse.lawnpulse.dto.ItemRequest;
import com.lawnpulse.lawnpulse.dto.ItemResponse;
import com.lawnpulse.lawnpulse.exception.ResourceNotFoundException;
import com.lawnpulse.lawnpulse.exception.UnauthorizedAccessException;
import com.lawnpulse.lawnpulse.model.Item;
import com.lawnpulse.lawnpulse.model.User;
import com.lawnpulse.lawnpulse.repository.ItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserService userService;

    public ItemService(ItemRepository itemRepository, UserService userService) {
        this.itemRepository = itemRepository;
        this.userService = userService;
    }

    public List<ItemResponse> getItemsForUser(Long userId, String category, String search) {
        userService.getUserEntityById(userId);
        List<Item> items;

        if (search != null && !search.isBlank()) {
            items = itemRepository.findByUserIdAndNameContainingIgnoreCaseOrUserIdAndLocationContainingIgnoreCase(
                    userId, search.trim(), userId, search.trim());
        } else if (category != null && !category.isBlank() && !category.equalsIgnoreCase("All Categories")) {
            items = itemRepository.findByUserIdAndCategoryIgnoreCase(userId, category.trim());
        } else {
            items = itemRepository.findByUserId(userId);
        }

        return items.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public ItemResponse createItem(Long userId, ItemRequest request) {
        User user = userService.getUserEntityById(userId);
        Item item = new Item(
                user,
                request.getName(),
                request.getCategory(),
                request.getLocation(),
                request.getNotes()
        );
        return mapToResponse(itemRepository.save(item));
    }

    public ItemResponse updateItem(Long userId, Long itemId, ItemRequest request) {
        Item item = getOwnedItem(userId, itemId);
        item.setName(request.getName());
        item.setCategory(request.getCategory());
        item.setLocation(request.getLocation());
        item.setNotes(request.getNotes());
        return mapToResponse(itemRepository.save(item));
    }

    public void deleteItem(Long userId, Long itemId) {
        Item item = getOwnedItem(userId, itemId);
        itemRepository.delete(item);
    }

    private Item getOwnedItem(Long userId, Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Garden item not found with id: " + itemId));

        if (!item.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("You do not have permission to modify this item.");
        }
        return item;
    }

    private ItemResponse mapToResponse(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getUser().getId(),
                item.getName(),
                item.getCategory(),
                item.getLocation(),
                item.getNotes()
        );
    }
}