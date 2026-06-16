package com.bookkeeper.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 记账记录实体类
 * 对应数据库表：record
 * 记录每一笔收入或支出
 */
@Data
@TableName("record")
public class Record {

    /** 主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户ID */
    private Long userId;

    /** 分类ID */
    private Long categoryId;

    /** 金额 */
    private BigDecimal amount;

    /** 记录类型：1-支出，2-收入 */
    private Integer type;

    /** 记账日期 */
    private LocalDate recordDate;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除标志 */
    @TableLogic
    private Integer deleted;
}