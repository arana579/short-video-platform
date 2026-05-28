package com.example.contentservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.contentservice.mapper.ContentMapper;
import com.example.contentservice.mapper.entity.Content;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@org.springframework.context.annotation.Scope(proxyMode = org.springframework.context.annotation.ScopedProxyMode.TARGET_CLASS)
public class ContentServiceImpl extends ServiceImpl<ContentMapper, Content> {

    // 发布作品
    public boolean publish(Content content) {
        return this.save(content);
    }

    // 查询个人作品列表
    public List<Content> findByUserId(Long userId) {
        return this.lambdaQuery()
                .eq(Content::getUserId, userId)
                .orderByDesc(Content::getCreateTime)
                .list();
    }
}