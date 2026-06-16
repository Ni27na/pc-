package com.bookkeeper.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookkeeper.common.Result;
import com.bookkeeper.entity.Category;
import com.bookkeeper.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务类
 * 处理分类的查询和管理
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 获取默认分类列表（系统预置）
     */
    public Result<?> getDefaultCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(Category::getUserId)
                .orderByAsc(Category::getType, Category::getSortOrder);
        List<Category> categories = categoryMapper.selectList(wrapper);
        return Result.success(categories);
    }

    /**
     * 获取用户所有分类（默认 + 自定义）
     */
    public Result<?> getUserCategories(Long userId, Integer type) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.isNull(Category::getUserId).or().eq(Category::getUserId, userId));
        if (type != null) {
            wrapper.eq(Category::getType, type);
        }
        wrapper.orderByAsc(Category::getType, Category::getSortOrder);
        List<Category> categories = categoryMapper.selectList(wrapper);
        return Result.success(categories);
    }

    /**
     * 添加自定义分类
     */
    public Result<?> addCategory(Long userId, Category category) {
        category.setUserId(userId);
        categoryMapper.insert(category);
        return Result.success("添加成功", null);
    }

    /**
     * 删除自定义分类（只能删除自己创建的）
     */
    public Result<?> deleteCategory(Long userId, Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            return Result.error("分类不存在");
        }
        if (!userId.equals(category.getUserId())) {
            return Result.error("无权删除系统分类");
        }
        categoryMapper.deleteById(categoryId);
        return Result.success("删除成功", null);
    }
}