package com.bookkeeper.controller;

import com.bookkeeper.common.Result;
import com.bookkeeper.dto.RecordDTO;
import com.bookkeeper.service.RecordService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 记账记录控制器
 * 提供记账记录的增删改查、统计等接口
 */
@RestController
@RequestMapping("/api/record")
public class RecordController {

    @Autowired
    private RecordService recordService;

    /**
     * 添加记账记录
     * POST /api/record/add
     */
    @PostMapping("/add")
    public Result<?> addRecord(HttpServletRequest request, @RequestBody RecordDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        return recordService.addRecord(userId, dto);
    }

    /**
     * 更新记账记录
     * PUT /api/record/{id}
     */
    @PutMapping("/{id}")
    public Result<?> updateRecord(HttpServletRequest request,
                                  @PathVariable Long id,
                                  @RequestBody RecordDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        return recordService.updateRecord(userId, id, dto);
    }

    /**
     * 删除记账记录
     * DELETE /api/record/{id}
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteRecord(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        return recordService.deleteRecord(userId, id);
    }

    /**
     * 分页查询记账记录
     * GET /api/record/list?type=1&month=2024-01&page=1&size=10
     */
    @GetMapping("/list")
    public Result<?> getRecordList(HttpServletRequest request,
                                   @RequestParam(required = false) Integer type,
                                   @RequestParam(required = false) String month,
                                   @RequestParam(required = false) Integer page,
                                   @RequestParam(required = false, name = "pageSize") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        return recordService.getRecordList(userId, type, month, page, size);
    }

    /**
     * 获取首页概览数据
     * GET /api/record/overview
     */
    @GetMapping("/overview")
    public Result<?> getOverview(HttpServletRequest request,
                                 @RequestParam(required = false) String month) {
        Long userId = (Long) request.getAttribute("userId");
        return recordService.getOverview(userId, month);
    }

    /**
     * 按分类统计
     * GET /api/record/stats/category?type=1&month=2024-01
     */
    @GetMapping("/stats/category")
    public Result<?> statsByCategory(HttpServletRequest request,
                                     @RequestParam Integer type,
                                     @RequestParam String month) {
        Long userId = (Long) request.getAttribute("userId");
        return recordService.statsByCategory(userId, type, month);
    }

    /**
     * 按日统计趋势
     * GET /api/record/stats/day?type=1&month=2024-01
     */
    @GetMapping("/stats/day")
    public Result<?> statsByDay(HttpServletRequest request,
                                @RequestParam Integer type,
                                @RequestParam String month) {
        Long userId = (Long) request.getAttribute("userId");
        return recordService.statsByDay(userId, type, month);
    }
}