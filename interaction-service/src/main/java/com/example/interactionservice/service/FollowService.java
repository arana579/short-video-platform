package com.example.interactionservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.entity.Follow;
import com.example.common.mapper.FollowMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FollowService extends ServiceImpl<FollowMapper, Follow> {

    public boolean follow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new RuntimeException("不能关注自己");
        }
        
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, followerId)
               .eq(Follow::getFollowingId, followingId);
        
        Follow existingFollow = this.getOne(wrapper);
        
        if (existingFollow != null) {
            if (existingFollow.getStatus() == 1) {
                existingFollow.setStatus(0);
                this.updateById(existingFollow);
                return false;
            } else {
                existingFollow.setStatus(1);
                this.updateById(existingFollow);
                return true;
            }
        } else {
            Follow follow = new Follow();
            follow.setFollowerId(followerId);
            follow.setFollowingId(followingId);
            follow.setStatus(1);
            follow.setCreateTime(LocalDateTime.now());
            this.save(follow);
            return true;
        }
    }

    public boolean isFollowing(Long followerId, Long followingId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, followerId)
               .eq(Follow::getFollowingId, followingId)
               .eq(Follow::getStatus, 1);
        return this.count(wrapper) > 0;
    }

    public Page<Follow> getFollowers(Long userId, Integer page, Integer size) {
        Page<Follow> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowingId, userId)
               .eq(Follow::getStatus, 1)
               .orderByDesc(Follow::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    public Page<Follow> getFollowings(Long userId, Integer page, Integer size) {
        Page<Follow> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, userId)
               .eq(Follow::getStatus, 1)
               .orderByDesc(Follow::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    public Long getFollowerCount(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowingId, userId)
               .eq(Follow::getStatus, 1);
        return this.count(wrapper);
    }

    public Long getFollowingCount(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, userId)
               .eq(Follow::getStatus, 1);
        return this.count(wrapper);
    }
}
