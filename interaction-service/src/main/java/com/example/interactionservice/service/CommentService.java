package com.example.interactionservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.entity.Comment;
import com.example.common.mapper.CommentMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService extends ServiceImpl<CommentMapper, Comment> {

    public Comment addComment(Long videoId, Long userId, Long parentId, String content) {
        Comment comment = new Comment();
        comment.setVideoId(videoId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(content);
        comment.setLikeCount(0);
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());

        this.save(comment);
        return comment;
    }

    public Page<Comment> getComments(Long videoId, Integer page, Integer size) {
        Page<Comment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getVideoId, videoId);
        wrapper.eq(Comment::getStatus, 1);
        wrapper.isNull(Comment::getParentId);
        wrapper.orderByDesc(Comment::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    public List<Comment> getReplies(Long parentId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getParentId, parentId);
        wrapper.eq(Comment::getStatus, 1);
        wrapper.orderByAsc(Comment::getCreateTime);
        return this.list(wrapper);
    }

    public Page<Comment> getUserComments(Long userId, Integer page, Integer size) {
        Page<Comment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getUserId, userId);
        wrapper.eq(Comment::getStatus, 1);
        wrapper.orderByDesc(Comment::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    public void deleteComment(Long commentId, Long userId) {
        Comment comment = this.getById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除");
        }
        this.removeById(commentId);
    }

    public void incrementLikeCount(Long commentId) {
        Comment comment = this.getById(commentId);
        if (comment != null) {
            comment.setLikeCount(comment.getLikeCount() + 1);
            comment.setUpdateTime(LocalDateTime.now());
            this.updateById(comment);
        }
    }

    public void decrementLikeCount(Long commentId) {
        Comment comment = this.getById(commentId);
        if (comment != null && comment.getLikeCount() > 0) {
            comment.setLikeCount(comment.getLikeCount() - 1);
            comment.setUpdateTime(LocalDateTime.now());
            this.updateById(comment);
        }
    }
}
