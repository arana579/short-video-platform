package com.example.userservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.userservice.mapper.entity.User;
import java.util.List;

public interface UserService extends IService<User> {
    boolean existsByUsername(String username);
    boolean register(User user);
    String login(String username, String password);
    boolean followUser(Long userId, Long followUserId, boolean isFollow);
    List<User> getFollowList(Long userId);
    List<User> getFansList(Long userId);
}