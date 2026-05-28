package com.example.interactionservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.entity.Like;
import com.example.common.mapper.LikeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class LikeService extends ServiceImpl<LikeMapper, Like> {

    private static final String LIKE_KEY_PREFIX = "like:";
    private static final String LIKE_COUNT_KEY_PREFIX = "like:count:";
    private static final long CACHE_EXPIRE_DAYS = 7;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private LikeMapper likeMapper;

    public boolean like(Long userId, Long videoId, String type) {
        String likeKey = LIKE_KEY_PREFIX + userId + ":" + videoId + ":" + type;
        
        Boolean isLiked = (Boolean) redisTemplate.opsForValue().get(likeKey);
        
        if (isLiked != null && isLiked) {
            redisTemplate.opsForValue().set(likeKey, false, CACHE_EXPIRE_DAYS, TimeUnit.DAYS);
            updateLikeCount(videoId, type, false);
            asyncSaveLikeToDb(userId, videoId, type, false);
            return false;
        } else {
            redisTemplate.opsForValue().set(likeKey, true, CACHE_EXPIRE_DAYS, TimeUnit.DAYS);
            updateLikeCount(videoId, type, true);
            asyncSaveLikeToDb(userId, videoId, type, true);
            return true;
        }
    }

    public boolean isLiked(Long userId, Long videoId, String type) {
        String likeKey = LIKE_KEY_PREFIX + userId + ":" + videoId + ":" + type;
        
        Boolean cachedLike = (Boolean) redisTemplate.opsForValue().get(likeKey);
        if (cachedLike != null) {
            return cachedLike;
        }

        LambdaQueryWrapper<Like> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Like::getUserId, userId)
               .eq(Like::getVideoId, videoId)
               .eq(Like::getType, type)
               .eq(Like::getStatus, 1);
        boolean isLiked = this.count(wrapper) > 0;
        
        redisTemplate.opsForValue().set(likeKey, isLiked, CACHE_EXPIRE_DAYS, TimeUnit.DAYS);
        return isLiked;
    }

    private void updateLikeCount(Long videoId, String type, boolean increment) {
        String countKey = LIKE_COUNT_KEY_PREFIX + videoId + ":" + type;
        Long newCount;
        if (increment) {
            newCount = redisTemplate.opsForValue().increment(countKey);
        } else {
            newCount = redisTemplate.opsForValue().decrement(countKey);
            if (newCount < 0) {
                newCount = 0L;
                redisTemplate.opsForValue().set(countKey, 0L);
            }
        }
    }

    public Long getLikeCount(Long videoId, String type) {
        String countKey = LIKE_COUNT_KEY_PREFIX + videoId + ":" + type;
        Object cachedCount = redisTemplate.opsForValue().get(countKey);
        if (cachedCount != null) {
            return Long.valueOf(cachedCount.toString());
        }
        return 0L;
    }

    @Async
    public void asyncSaveLikeToDb(Long userId, Long videoId, String type, boolean liked) {
        try {
            LambdaQueryWrapper<Like> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Like::getUserId, userId)
                   .eq(Like::getVideoId, videoId)
                   .eq(Like::getType, type);
            Like existingLike = this.getOne(wrapper);

            if (existingLike != null) {
                existingLike.setStatus(liked ? 1 : 0);
                this.updateById(existingLike);
            } else if (liked) {
                Like like = new Like();
                like.setUserId(userId);
                like.setVideoId(videoId);
                like.setType(type);
                like.setStatus(1);
                like.setCreateTime(LocalDateTime.now());
                this.save(like);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void syncLikeCountToDb(Long videoId, String type, Long count) {
    }
}
