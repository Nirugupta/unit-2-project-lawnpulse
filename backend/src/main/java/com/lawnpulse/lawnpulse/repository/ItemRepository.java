package com.lawnpulse.lawnpulse.repository;

import com.lawnpulse.lawnpulse.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByUserId(Long userId);

    List<Item> findByUserIdAndCategoryIgnoreCase(Long userId, String category);

    List<Item> findByUserIdAndNameContainingIgnoreCaseOrUserIdAndLocationContainingIgnoreCase(
            Long userIdForName, String name, Long userIdForLocation, String location);
}