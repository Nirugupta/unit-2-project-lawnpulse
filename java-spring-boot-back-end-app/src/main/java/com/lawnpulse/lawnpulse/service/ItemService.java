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

/**
 * Service layer containing business logic for managing a user's garden items.
 * Handles querying/filtering, ownership verification, and converting Item entities to ItemResponse DTOs.
 */
@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserService userService;

    // Constructor-based dependency injection of the repository and UserService
    public ItemService(ItemRepository itemRepository, UserService userService) {
        this.itemRepository = itemRepository;
        this.userService = userService;
    }

    /**
     * Retrieves all garden items for a user, applying an optional keyword search (name or location)
     * or category filter, then converts the matching entities into ItemResponse DTOs.
     */
    public List<ItemResponse> getItemsForUser(Long userId, String category, String search) {
        // Verify the user exists first (throws ResourceNotFoundException if invalid userId)
        userService.getUserEntityById(userId);
        List<Item> items;

        if (search != null && !search.isBlank()) {
            // Search across both item name and yard location, scoped strictly to this user
            items = itemRepository.findByUserIdAndNameContainingIgnoreCaseOrUserIdAndLocationContainingIgnoreCase(
                    userId, search.trim(), userId, search.trim());
        } else if (category != null && !category.isBlank() && !category.equalsIgnoreCase("All Categories")) {
            // Filter by a specific category unless the UI dropdown is set to "All Categories"
            items = itemRepository.findByUserIdAndCategoryIgnoreCase(userId, category.trim());
        } else {
            // Default: return every garden item belonging to the user
            items = itemRepository.findByUserId(userId);
        }

        return items.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Creates and persists a new garden item linked to the specified user.
     */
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

    /**
     * Updates an existing garden item after confirming the item exists and belongs to the requesting user.
     */
    public ItemResponse updateItem(Long userId, Long itemId, ItemRequest request) {
        Item item = getOwnedItem(userId, itemId);
        item.setName(request.getName());
        item.setCategory(request.getCategory());
        item.setLocation(request.getLocation());
        item.setNotes(request.getNotes());
        return mapToResponse(itemRepository.save(item));
    }

    /**
     * Deletes a garden item after confirming the item exists and belongs to the requesting user.
     */
    public void deleteItem(Long userId, Long itemId) {
        Item item = getOwnedItem(userId, itemId);
        itemRepository.delete(item);
    }

    /**
     * Helper that fetches an Item by ID (throwing 404 if missing) and verifies that its owner
     * matches userId (throwing 401 Unauthorized if another user owns it).
     */
    private Item getOwnedItem(Long userId, Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Garden item not found with id: " + itemId));

        if (!item.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("You do not have permission to modify this item.");
        }
        return item;
    }

    // Converts an internal Item JPA entity into a clean, outbound ItemResponse DTO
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