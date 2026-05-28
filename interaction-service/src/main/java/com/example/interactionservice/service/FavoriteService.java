package com.example.interactionservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.entity.Favorite;
import com.example.common.mapper.FavoriteMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FavoriteService extends ServiceImpl<FavoriteMapper, Favorite> {

    public boolean favorite(Long userId, Long videoId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getVideoId, videoId);
        
        Favorite existingFavorite = this.getOne(wrapper);
        
        if (existingFavorite != null) {
            if (existingFavorite.getStatus() == 1) {
                existingFavorite.setStatus(0);
                this.updateById(existingFavorite);
                return false;
            } else {
                existingFavorite.setStatus(1);
                this.updateById(existingFavorite);
                return true;
            }
        } else {
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setVideoId(videoId);
            favorite.setStatus(1);
            favorite.setCreateTime(LocalDateTime.now());
            this.save(favorite);
            return true;
        }
    }

    public boolean isFavorited(Long userId, Long videoId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getVideoId, videoId)
               .eq(Favorite::getStatus, 1);
        return this.count(wrapper) > 0;
    }

    public Page<Favorite> getUserFavorites(Long userId, Integer page, Integer size) {
        Page<Favorite> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getStatus, 1)
               .orderByDesc(Favorite::getCreateTime);
        return this.page(pageParam, wrapper);
    }
}
