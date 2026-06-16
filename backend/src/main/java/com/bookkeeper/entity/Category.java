package com.bookkeeper.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分类实体类
 * 对应数据库表：category
 * 用于区分收入/支出的不同类别（如餐饮、交通、工资等）
 */
@Data
@TableName("category")
public class Category {

    /** 主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类名称 */
    private String name;

    /** 分类图标 */
    private String icon;

    /** 分类类型：1-支出，2-收入 */
    private Integer type;

    /** 排序序号 */
    private Integer sortOrder;

    /** 所属用户ID（null表示系统默认分类） */
    private Long userId;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 逻辑删除标志 */
    @TableLogic
    private Integer deleted;
}