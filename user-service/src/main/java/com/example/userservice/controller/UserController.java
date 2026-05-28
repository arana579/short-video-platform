package com.example.userservice.controller;

import com.example.userservice.dto.UserRegisterDTO;
import com.example.userservice.mapper.entity.User;
import com.example.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String register(@RequestBody UserRegisterDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setPhone(dto.getPhone());
        boolean success = userService.register(user);
        return success ? "Register Success" : "Username Already Exists";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password) {
        String token = userService.login(username, password);
        return token != null ? "Token: " + token : "Invalid Username or Password";
    }

    @GetMapping("/{id}")
    public User getUserInfo(@PathVariable Long id) {
        return userService.getById(id);
    }

    @PutMapping("/update")
    public String updateUserInfo(@RequestBody User user) {
        boolean success = userService.updateById(user);
        return success ? "Update Success" : "Update Failed";
    }

    @PostMapping("/follow")
    public String follow(@RequestParam Long userId, @RequestParam Long followUserId, @RequestParam boolean isFollow) {
        userService.followUser(userId, followUserId, isFollow);
        return isFollow ? "Follow Success" : "Unfollow Success";
    }

    @GetMapping("/follow/list")
    public List<User> getFollows(@RequestParam Long userId) {
        return userService.getFollowList(userId);
    }

    @GetMapping("/fans/list")
    public List<User> getFans(@RequestParam Long userId) {
        return userService.getFansList(userId);
    }
}