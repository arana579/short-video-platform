package com.example.contentservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.contentservice.mapper.entity.Content;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ContentMapper extends BaseMapper<Content> {
}