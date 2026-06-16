package com.bookkeeper.controller;

import com.bookkeeper.common.Result;
import com.bookkeeper.entity.Budget;
import com.bookkeeper.service.BudgetService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 预算控制器
 * 提供预算设置和查询接口
 */
@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

    /**
     * 设置月度预算
     * POST /api/budget/set
     */
    @PostMapping("/set")
    public Result<?> setBudget(HttpServletRequest request, @RequestBody Budget budget) {
        Long userId = (Long) request.getAttribute("userId");
        return budgetService.setBudget(userId, budget);
    }

    /**
     * 获取某月预算
     * GET /api/budget?month=2024-01
     */
    @GetMapping
    public Result<?> getBudget(HttpServletRequest request, @RequestParam String month) {
        Long userId = (Long) request.getAttribute("userId");
        return budgetService.getBudget(userId, month);
    }
}