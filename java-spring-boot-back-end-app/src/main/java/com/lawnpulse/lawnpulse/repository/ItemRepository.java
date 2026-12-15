package com.lawnpulse.lawnpulse.repository;

import com.lawnpulse.lawnpulse.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the Item entity ("items" table).
 * Inherits standard CRUD operations (save, findById, deleteById, etc.) from JpaRepository
 * and defines custom derived queries scoped to a specific user.
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    // Retrieves all garden items belonging to the specified user (WHERE user_id = ?)
    List<Item> findByUserId(Long userId);

    // Filters a user's garden items by an exact category match, ignoring uppercase/lowercase differences
    List<Item> findByUserIdAndCategoryIgnoreCase(Long userId, String category);

    /**
     * Performs a case-insensitive keyword search across both item name and yard location.
     * Note: Because SQL operator precedence binds AND tighter than OR, userId is repeated on
     * both sides of the OR clause to guarantee results only belong to the requesting user:
     * WHERE (user_id = ? AND LOWER(name) LIKE %?%) OR (user_id = ? AND LOWER(location) LIKE %?%)
     */
    List<Item> findByUserIdAndNameContainingIgnoreCaseOrUserIdAndLocationContainingIgnoreCase(
            Long userIdForName, String name, Long userIdForLocation, String location);
}