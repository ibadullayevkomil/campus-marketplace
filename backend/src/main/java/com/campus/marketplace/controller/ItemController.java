package com.campus.marketplace.controller;

import com.campus.marketplace.entity.Item;
import com.campus.marketplace.repository.ItemRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "*")
public class ItemController {

    private final ItemRepository itemRepository;

    public ItemController(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    // Sotuvdagi (ON_SALE) barcha mahsulotlarni olish
    @GetMapping
    public List<Item> getOnSaleItems() {
        return itemRepository.findByStatusOrderByCreatedAtDesc("ON_SALE");
    }

    // Yangi e'lon qo'shish (boshida PENDING_REVIEW holatida bo'ladi)
    @PostMapping
    public Item createItem(@RequestBody Item item) {
        item.setStatus("PENDING_REVIEW");
        return itemRepository.save(item);
    }
}