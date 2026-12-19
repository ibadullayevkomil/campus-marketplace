package com.campus.marketplace.repository;

import com.campus.marketplace.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByStatusOrderByCreatedAtDesc(String status);
    List<Item> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
}
