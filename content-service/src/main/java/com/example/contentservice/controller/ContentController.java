package com.example.contentservice.controller;

import com.example.contentservice.mapper.entity.Content;
import com.example.contentservice.service.impl.ContentServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/content")
public class ContentController {

    @Autowired
    private ContentServiceImpl contentService; // 👈 换回原装实现类，红线立马就灭了！ // 👈 焊死改成接口，别用 Impl 实现类！

    @PostMapping("/publish")
    public String publish(@RequestBody Content content) {
        boolean success = contentService.publish(content);
        return success ? "Publish Success" : "Publish Failed";
    }

    @GetMapping("/user/list")
    public List<Content> getUserWorkList(@RequestParam Long userId) {
        return contentService.findByUserId(userId);
    }
}