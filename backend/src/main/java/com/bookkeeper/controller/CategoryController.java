package com.bookkeeper.controller;

import com.bookkeeper.common.Result;
import com.bookkeeper.entity.Category;
import com.bookkeeper.service.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 分类控制器
 * 提供分类查询和管理接口
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取默认分类（无需登录）
     * GET /api/category/default
     */
    @GetMapping("/default")
    public Result<?> getDefaultCategories() {
        return categoryService.getDefaultCategories();
    }

    /**
     * 获取用户所有分类
     * GET /api/category/list?type=1
     */
    @GetMapping("/list")
    public Result<?> getUserCategories(HttpServletRequest request,
                                       @RequestParam(required = false) Integer type) {
        Long userId = (Long) request.getAttribute("userId");
        return categoryService.getUserCategories(userId, type);
    }

    /**
     * 添加自定义分类
     * POST /api/category/add
     */
    @PostMapping("/add")
    public Result<?> addCategory(HttpServletRequest request, @RequestBody Category category) {
        Long userId = (Long) request.getAttribute("userId");
        return categoryService.addCategory(userId, category);
    }

    /**
     * 删除自定义分类
     * DELETE /api/category/{id}
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteCategory(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        return categoryService.deleteCategory(userId, id);
    }
}