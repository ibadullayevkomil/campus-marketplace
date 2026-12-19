package com.campus.marketplace.controller;

import com.campus.marketplace.entity.Comment;
import com.campus.marketplace.entity.User;
import com.campus.marketplace.repository.CommentRepository;
import com.campus.marketplace.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*")
public class CommentController {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public CommentController(CommentRepository commentRepository, UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/item/{itemId}")
    public List<Map<String, Object>> getCommentsByItem(@PathVariable Long itemId) {
        return commentRepository.findByItemIdOrderByCreatedAtAsc(itemId).stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("itemId", c.getItemId());
            map.put("userId", c.getUserId());
            map.put("content", c.getContent());
            map.put("createdAt", c.getCreatedAt());
            String nickname = userRepository.findById(c.getUserId())
                    .map(User::getNickname)
                    .orElse("Student");
            map.put("nickname", nickname);
            return map;
        }).toList();
    }

    @PostMapping
    public Comment addComment(@RequestBody Comment comment) {
        if (comment.getContent() == null || comment.getContent().isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }
        return commentRepository.save(comment);
    }
}