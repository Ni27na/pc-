package com.bookkeeper.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 记账记录请求参数
 */
@Data
public class RecordDTO {

    /** 分类ID */
    private Long categoryId;

    /** 金额 */
    private BigDecimal amount;

    /** 记录类型：1-支出，2-收入 */
    private Integer type;

    /** 记账日期，格式：yyyy-MM-dd */
    private String recordDate;

    /** 备注 */
    private String remark;
}