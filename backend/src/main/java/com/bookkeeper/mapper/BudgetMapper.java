package com.bookkeeper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookkeeper.entity.Budget;
import org.apache.ibatis.annotations.Mapper;

/**
 * 预算 Mapper 接口
 */
@Mapper
public interface BudgetMapper extends BaseMapper<Budget> {
}