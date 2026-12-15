package com.lawnpulse.lawnpulse.controller;

import com.lawnpulse.lawnpulse.dto.ItemRequest;
import com.lawnpulse.lawnpulse.dto.ItemResponse;
import com.lawnpulse.lawnpulse.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Exposes user-scoped REST endpoints for managing garden items and yard zones under /api/users/{userId}/items.
@RestController
@RequestMapping("/api/users/{userId}/items")
public class ItemController {

    private final ItemService itemService;

    // Injects ItemService via constructor so the controller delegates business logic and database access.
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * Retrieves all garden items belonging to the specified user, optionally filtered
     * by category and/or a search keyword.
     */
    @GetMapping
    public ResponseEntity<List<ItemResponse>> getItems(
            @PathVariable Long userId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(itemService.getItemsForUser(userId, category, search));
    }

    /**
     * Creates a new garden item for the specified user.
     * - @Valid ensures incoming request fields satisfy ItemRequest validation rules.
     * - Returns HTTP 201 (Created) with the newly saved item details.
     */
    @PostMapping
    public ResponseEntity<ItemResponse> createItem(
            @PathVariable Long userId,
            @Valid @RequestBody ItemRequest request) {
        ItemResponse createdItem = itemService.createItem(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }

    /**
     * Updates an existing garden item owned by the given user.
     * - Returns HTTP 200 (OK) with the updated item details.
     */
    @PutMapping("/{itemId}")
    public ResponseEntity<ItemResponse> updateItem(
            @PathVariable Long userId,
            @PathVariable Long itemId,
            @Valid @RequestBody ItemRequest request) {
        return ResponseEntity.ok(itemService.updateItem(userId, itemId, request));
    }

    /**
     * Deletes a specific garden item belonging to the user.
     * - Returns HTTP 204 (No Content) when deletion succeeds with no response body needed.
     */
    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long userId,
            @PathVariable Long itemId) {
        itemService.deleteItem(userId, itemId);
        return ResponseEntity.noContent().build();
    }
}