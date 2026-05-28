package com.example.contentservice.mapper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data; // 1. 确保引入了 Lombok 的 Data 注解
import java.util.Date;

@Data // 2. 必须加上这个注解，它会自动在编译时生成 getUserId 和 getCreateTime
@TableName("tb_content")
public class Content {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String videoUrl;
    private Long userId;     // 生成 getUserId()
    private Date createTime; // 生成 getCreateTime()
}