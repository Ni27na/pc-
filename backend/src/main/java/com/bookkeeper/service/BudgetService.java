package com.bookkeeper.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookkeeper.common.Result;
import com.bookkeeper.entity.Budget;
import com.bookkeeper.mapper.BudgetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 预算服务类
 * 处理预算的设置和查询
 */
@Service
public class BudgetService {

    @Autowired
    private BudgetMapper budgetMapper;

    /**
     * 设置月度预算（已存在则更新）
     */
    public Result<?> setBudget(Long userId, Budget budget) {
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Budget::getUserId, userId)
                .eq(Budget::getMonth, budget.getMonth());
        Budget existing = budgetMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setAmount(budget.getAmount());
            budgetMapper.updateById(existing);
        } else {
            budget.setUserId(userId);
            budgetMapper.insert(budget);
        }
        return Result.success("预算设置成功", null);
    }

    /**
     * 获取某月预算
     */
    public Result<?> getBudget(Long userId, String month) {
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Budget::getUserId, userId)
                .eq(Budget::getMonth, month);
        Budget budget = budgetMapper.selectOne(wrapper);
        return Result.success(budget);
    }
}