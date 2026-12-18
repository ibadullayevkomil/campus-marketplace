package com.campus.marketplace.controller;

import com.campus.marketplace.entity.Item;
import com.campus.marketplace.entity.User;
import com.campus.marketplace.repository.ItemRepository;
import com.campus.marketplace.repository.UserRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    public AdminController(ItemRepository itemRepository, UserRepository userRepository) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    private void checkAdmin(Long adminId) {
        User user = userRepository.findById(adminId)
                .orElseThrow(() -> new SecurityException("Foydalanuvchi topilmadi"));
        if (!"ADMIN".equals(user.getRole())) {
            throw new SecurityException("Faqat ADMIN bu amalni bajara oladi");
        }
    }

    // Tasdiq kutayotgan barcha e'lonlar
    @GetMapping("/items/pending")
    public List<Item> getPendingItems(@RequestParam Long adminId) {
        checkAdmin(adminId);
        return itemRepository.findByStatusOrderByCreatedAtDesc("PENDING_REVIEW");
    }

    // E'lonni tasdiqlash (ON_SALE) yoki rad etish (REJECTED)
    @PatchMapping("/items/{itemId}/review")
    public Item reviewItem(@PathVariable Long itemId, @RequestBody Map<String, String> body) {
        Long adminId = Long.valueOf(body.get("adminId"));
        checkAdmin(adminId);

        String action = body.get("action"); // APPROVE or REJECT
        String reason = body.getOrDefault("reason", "");

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Mahsulot topilmadi"));

        if ("APPROVE".equalsIgnoreCase(action)) {
            item.setStatus("ON_SALE");
            item.setRejectReason(null);
        } else if ("REJECT".equalsIgnoreCase(action)) {
            item.setStatus("REJECTED");
            item.setRejectReason(reason);
        } else {
            throw new IllegalArgumentException("action faqat APPROVE yoki REJECT bo'lishi kerak");
        }

        return itemRepository.save(item);
    }
}