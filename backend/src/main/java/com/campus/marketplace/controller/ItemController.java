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

    // Sotuvchining o'z e'lonlari ro'yxati
    @GetMapping("/seller/{sellerId}")
    public List<Item> getSellerItems(@PathVariable Long sellerId) {
        return itemRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
    }

    // E'lonni sotuvdan olib tashlash (Unpublish)
    @PatchMapping("/{itemId}/unpublish")
    public Item unpublishItem(@PathVariable Long itemId, @RequestParam Long userId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));
        if (!item.getSellerId().equals(userId)) {
            throw new SecurityException("You can only unpublish your own listings");
        }
        item.setStatus("UNPUBLISHED");
        return itemRepository.save(item);
    }
}
