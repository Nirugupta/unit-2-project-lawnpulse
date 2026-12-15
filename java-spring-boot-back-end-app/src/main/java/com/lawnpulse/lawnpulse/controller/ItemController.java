package com.lawnpulse.lawnpulse.controller;

import com.lawnpulse.lawnpulse.dto.ItemRequest;
import com.lawnpulse.lawnpulse.dto.ItemResponse;
import com.lawnpulse.lawnpulse.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public ResponseEntity<List<ItemResponse>> getItems(
            @PathVariable Long userId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(itemService.getItemsForUser(userId, category, search));
    }

    @PostMapping
    public ResponseEntity<ItemResponse> createItem(
            @PathVariable Long userId,
            @Valid @RequestBody ItemRequest request) {
        ItemResponse createdItem = itemService.createItem(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }

    @PutMapping("/{itemId}")
    public ResponseEntity<ItemResponse> updateItem(
            @PathVariable Long userId,
            @PathVariable Long itemId,
            @Valid @RequestBody ItemRequest request) {
        return ResponseEntity.ok(itemService.updateItem(userId, itemId, request));
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long userId,
            @PathVariable Long itemId) {
        itemService.deleteItem(userId, itemId);
        return ResponseEntity.noContent().build();
    }
}