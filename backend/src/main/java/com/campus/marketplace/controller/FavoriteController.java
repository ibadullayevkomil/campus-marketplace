package com.campus.marketplace.controller;

import com.campus.marketplace.entity.Favorite;
import com.campus.marketplace.entity.Item;
import com.campus.marketplace.repository.FavoriteRepository;
import com.campus.marketplace.repository.ItemRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final ItemRepository itemRepository;

    public FavoriteController(FavoriteRepository favoriteRepository, ItemRepository itemRepository) {
        this.favoriteRepository = favoriteRepository;
        this.itemRepository = itemRepository;
    }

    @GetMapping("/user/{userId}")
    public List<Item> getUserFavorites(@PathVariable Long userId) {
        List<Long> itemIds = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(Favorite::getItemId)
                .toList();
        return itemRepository.findAllById(itemIds);
    }

    @GetMapping("/user/{userId}/ids")
    public List<Long> getUserFavoriteIds(@PathVariable Long userId) {
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(Favorite::getItemId)
                .toList();
    }

    @PostMapping("/toggle")
    public Map<String, Object> toggleFavorite(@RequestBody Map<String, Long> body) {
        Long userId = body.get("userId");
        Long itemId = body.get("itemId");

        Optional<Favorite> existing = favoriteRepository.findByUserIdAndItemId(userId, itemId);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return Map.of("favorited", false);
        } else {
            Favorite fav = new Favorite();
            fav.setUserId(userId);
            fav.setItemId(itemId);
            favoriteRepository.save(fav);
            return Map.of("favorited", true);
        }
    }
}