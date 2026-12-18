package com.campus.marketplace.controller;

import com.campus.marketplace.entity.Item;
import com.campus.marketplace.entity.Order;
import com.campus.marketplace.repository.ItemRepository;
import com.campus.marketplace.repository.OrderRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;

    public OrderController(OrderRepository orderRepository, ItemRepository itemRepository) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
    }

    // Buyurtma berish (Item ON_SALE -> LOCKED)
    @PostMapping
    @Transactional
    public Order placeOrder(@RequestBody Map<String, Object> body) {
        Long itemId = Long.valueOf(body.get("itemId").toString());
        Long buyerId = Long.valueOf(body.get("buyerId").toString());
        String meetupNote = body.getOrDefault("meetupNote", "").toString();

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Mahsulot topilmadi"));

        if (!"ON_SALE".equals(item.getStatus())) {
            throw new IllegalStateException("Bu mahsulot hozir sotuvda emas (status: " + item.getStatus() + ")");
        }
        if (item.getSellerId().equals(buyerId)) {
            throw new IllegalArgumentException("O'zingizning mahsulotingizni sotib ololmaysiz");
        }

        // Item ni bloklaymiz (boshqa odam ikki marta sotib olmasligi uchun)
        item.setStatus("LOCKED");
        itemRepository.save(item);

        Order order = new Order();
        order.setOrderNo("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setItemId(item.getId());
        order.setBuyerId(buyerId);
        order.setSellerId(item.getSellerId());
        order.setPriceSnapshot(item.getPrice());
        order.setStatus("PENDING_CONFIRM");
        order.setMeetupNote(meetupNote);

        return orderRepository.save(order);
    }

    // Buyurtma holatini yangilash (Tasdiqlash / Yakunlash / Bekor qilish)
    @PatchMapping("/{orderId}/status")
    @Transactional
    public Order updateStatus(@PathVariable Long orderId, @RequestBody Map<String, String> body) {
        String newStatus = body.get("status");
        Long userId = Long.valueOf(body.get("userId"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Buyurtma topilmadi"));

        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new SecurityException("Sizda bu buyurtmani o'zgartirish huquqi yo'q");
        }

        Item item = itemRepository.findById(order.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("Mahsulot topilmadi"));

        if ("CANCELLED".equals(newStatus)) {
            order.setStatus("CANCELLED");
            item.setStatus("ON_SALE"); // Bekor qilinganda avtomatik sotuvga qaytadi
            itemRepository.save(item);
        } else if ("IN_PROGRESS".equals(newStatus) && order.getSellerId().equals(userId)) {
            order.setStatus("IN_PROGRESS");
        } else if ("COMPLETED".equals(newStatus) && order.getBuyerId().equals(userId)) {
            order.setStatus("COMPLETED");
            item.setStatus("SOLD");
            itemRepository.save(item);
        } else {
            throw new IllegalStateException("Noto'g'ri holat o'zgarishi yoki ruxsat yo'q");
        }

        return orderRepository.save(order);
    }

    @GetMapping("/buyer/{buyerId}")
    public List<Order> getBuyerOrders(@PathVariable Long buyerId) {
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId);
    }

    @GetMapping("/seller/{sellerId}")
    public List<Order> getSellerOrders(@PathVariable Long sellerId) {
        return orderRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
    }
}