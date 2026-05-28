package com.example.interactionservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.Set;

@RestController
@RequestMapping("/interaction")
public class InteractionController {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String LIKE_KEY_PREFIX = "content:like:";

    /**
     * 点赞 / 取消点赞接口
     * @param contentId 视频或图文的ID
     * @param userId 操作用户的ID
     */
    @PostMapping("/like")
    public String likeContent(@RequestParam Long contentId, @RequestParam Long userId) {
        String key = LIKE_KEY_PREFIX + contentId;

        // 检查这个用户是否已经点过赞
        Boolean isMember = redisTemplate.opsForSet().isMember(key, userId.toString());

        if (Boolean.TRUE.equals(isMember)) {
            // 已点赞：此次操作为取消点赞，从集合中移除
            redisTemplate.opsForSet().remove(key, userId.toString());
            return "Unliked Successfully. Total Likes: " + redisTemplate.opsForSet().size(key);
        } else {
            // 未点赞：此次操作为点赞，加入集合
            redisTemplate.opsForSet().add(key, userId.toString());
            return "Liked Successfully. Total Likes: " + redisTemplate.opsForSet().size(key);
        }
    }

    /**
     * 获取视频的点赞总数和点赞用户列表
     */
    @GetMapping("/like/list")
    public Set<String> getLikeUsers(@RequestParam Long contentId) {
        String key = LIKE_KEY_PREFIX + contentId;
        // 获取所有点赞过该视频的用户 ID
        return redisTemplate.opsForSet().members(key);
    }
}