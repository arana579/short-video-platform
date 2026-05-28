package com.example.userservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.userservice.mapper.UserMapper;
import com.example.userservice.mapper.entity.User;
import com.example.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private static final String FOLLOW_KEY_PREFIX = "user:follow:";
    private static final String FANS_KEY_PREFIX = "user:fans:";

    @Override
    public boolean existsByUsername(String username) {
        return this.lambdaQuery().eq(User::getUsername, username).count() > 0;
    }

    @Override
    public boolean register(User user) {
        if (existsByUsername(user.getUsername())) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return this.save(user);
    }

    @Override
    public String login(String username, String password) {
        User user = this.lambdaQuery().eq(User::getUsername, username).one();
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set("auth:token:" + token, user.getId().toString(), 3600 * 24);
        return token;
    }

    @Override
    public boolean followUser(Long userId, Long followUserId, boolean isFollow) {
        String followKey = FOLLOW_KEY_PREFIX + userId;
        String fansKey = FANS_KEY_PREFIX + followUserId;
        if (isFollow) {
            redisTemplate.opsForSet().add(followKey, followUserId.toString());
            redisTemplate.opsForSet().add(fansKey, userId.toString());
        } else {
            redisTemplate.opsForSet().remove(followKey, followUserId.toString());
            redisTemplate.opsForSet().remove(fansKey, userId.toString());
        }
        return true;
    }

    @Override
    public List<User> getFollowList(Long userId) {
        Set<String> followIds = redisTemplate.opsForSet().members(FOLLOW_KEY_PREFIX + userId);
        if (followIds == null || followIds.isEmpty()) return Collections.emptyList();
        List<Long> ids = followIds.stream().map(Long::valueOf).collect(Collectors.toList());
        return this.listByIds(ids);
    }

    @Override
    public List<User> getFansList(Long userId) {
        Set<String> fansIds = redisTemplate.opsForSet().members(FANS_KEY_PREFIX + userId);
        if (fansIds == null || fansIds.isEmpty()) return Collections.emptyList();
        List<Long> ids = fansIds.stream().map(Long::valueOf).collect(Collectors.toList());
        return this.listByIds(ids);
    }
}