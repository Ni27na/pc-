package com.bookkeeper.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookkeeper.common.Result;
import com.bookkeeper.dto.RecordDTO;
import com.bookkeeper.entity.Category;
import com.bookkeeper.entity.Record;
import com.bookkeeper.mapper.CategoryMapper;
import com.bookkeeper.mapper.RecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 记账记录服务类
 * 处理记账记录的增删改查、统计等业务逻辑
 */
@Service
public class RecordService {

    @Autowired
    private RecordMapper recordMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 添加记账记录
     */
    public Result<?> addRecord(Long userId, RecordDTO dto) {
        Record record = new Record();
        record.setUserId(userId);
        record.setCategoryId(dto.getCategoryId());
        record.setAmount(dto.getAmount());
        record.setType(dto.getType());
        record.setRecordDate(LocalDate.parse(dto.getRecordDate(), DATE_FORMATTER));
        record.setRemark(dto.getRemark());
        recordMapper.insert(record);
        return Result.success("记账成功", null);
    }

    /**
     * 更新记账记录
     */
    public Result<?> updateRecord(Long userId, Long recordId, RecordDTO dto) {
        Record record = recordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            return Result.error("记录不存在");
        }
        record.setCategoryId(dto.getCategoryId());
        record.setAmount(dto.getAmount());
        record.setType(dto.getType());
        record.setRecordDate(LocalDate.parse(dto.getRecordDate(), DATE_FORMATTER));
        record.setRemark(dto.getRemark());
        recordMapper.updateById(record);
        return Result.success("更新成功", null);
    }

    /**
     * 删除记账记录（逻辑删除）
     */
    public Result<?> deleteRecord(Long userId, Long recordId) {
        Record record = recordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            return Result.error("记录不存在");
        }
        recordMapper.deleteById(recordId);
        return Result.success("删除成功", null);
    }

    /**
     * 分页查询记账记录
     * 支持按月份、类型筛选
     */
    public Result<?> getRecordList(Long userId, Integer type, String month, Integer page, Integer size) {
        LambdaQueryWrapper<Record> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Record::getUserId, userId);

        // 按类型筛选
        if (type != null) {
            wrapper.eq(Record::getType, type);
        }

        // 按月份筛选
        if (month != null && !month.isEmpty()) {
            LocalDate startDate = LocalDate.parse(month + "-01", DATE_FORMATTER);
            LocalDate endDate = startDate.plusMonths(1).minusDays(1);
            wrapper.between(Record::getRecordDate, startDate, endDate);
        }

        // 按日期倒序
        wrapper.orderByDesc(Record::getRecordDate, Record::getCreateTime);

        // 分页查询
        IPage<Record> pageResult = recordMapper.selectPage(
                new Page<>(page != null ? page : 1, size != null ? size : 10),
                wrapper
        );

        // 为每条记录填充分类名称
        for (Record r : pageResult.getRecords()) {
            if (r.getCategoryId() != null) {
                Category category = categoryMapper.selectById(r.getCategoryId());
                if (category != null) {
                    // 使用 Map 方式附加分类信息（避免修改实体类）
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", r.getId());
                    item.put("userId", r.getUserId());
                    item.put("categoryId", r.getCategoryId());
                    item.put("categoryName", category.getName());
                    item.put("categoryIcon", category.getIcon());
                    item.put("amount", r.getAmount());
                    item.put("type", r.getType());
                    item.put("recordDate", r.getRecordDate());
                    item.put("remark", r.getRemark());
                    item.put("createTime", r.getCreateTime());
                }
            }
        }

        return Result.success(pageResult);
    }

    /**
     * 获取首页概览数据
     * 包括：今日收支、本月收支、最近记录
     */
    public Result<?> getOverview(Long userId, String month) {
        Map<String, Object> data = new HashMap<>();
        LocalDate today = LocalDate.now();

        // 今日支出
        LambdaQueryWrapper<Record> todayExpenseWrapper = new LambdaQueryWrapper<>();
        todayExpenseWrapper.eq(Record::getUserId, userId)
                .eq(Record::getType, 1)
                .eq(Record::getRecordDate, today);
        List<Record> todayExpenseList = recordMapper.selectList(todayExpenseWrapper);
        BigDecimal todayExpense = todayExpenseList.stream()
                .map(Record::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 今日收入
        LambdaQueryWrapper<Record> todayIncomeWrapper = new LambdaQueryWrapper<>();
        todayIncomeWrapper.eq(Record::getUserId, userId)
                .eq(Record::getType, 2)
                .eq(Record::getRecordDate, today);
        List<Record> todayIncomeList = recordMapper.selectList(todayIncomeWrapper);
        BigDecimal todayIncome = todayIncomeList.stream()
                .map(Record::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 本月支出 - 支持传入month参数
        LocalDate monthStart;
        LocalDate monthEnd;
        if (month != null && !month.isEmpty()) {
            monthStart = LocalDate.parse(month + "-01", DATE_FORMATTER);
            monthEnd = monthStart.plusMonths(1).minusDays(1);
        } else {
            monthStart = today.withDayOfMonth(1);
            monthEnd = today.withDayOfMonth(today.lengthOfMonth());
        }
        LambdaQueryWrapper<Record> monthExpenseWrapper = new LambdaQueryWrapper<>();
        monthExpenseWrapper.eq(Record::getUserId, userId)
                .eq(Record::getType, 1)
                .between(Record::getRecordDate, monthStart, monthEnd);
        List<Record> monthExpenseList = recordMapper.selectList(monthExpenseWrapper);
        BigDecimal monthExpense = monthExpenseList.stream()
                .map(Record::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 本月收入
        LambdaQueryWrapper<Record> monthIncomeWrapper = new LambdaQueryWrapper<>();
        monthIncomeWrapper.eq(Record::getUserId, userId)
                .eq(Record::getType, 2)
                .between(Record::getRecordDate, monthStart, monthEnd);
        List<Record> monthIncomeList = recordMapper.selectList(monthIncomeWrapper);
        BigDecimal monthIncome = monthIncomeList.stream()
                .map(Record::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 最近5条记录
        LambdaQueryWrapper<Record> recentWrapper = new LambdaQueryWrapper<>();
        recentWrapper.eq(Record::getUserId, userId)
                .orderByDesc(Record::getRecordDate, Record::getCreateTime)
                .last("LIMIT 5");
        List<Record> recentRecords = recordMapper.selectList(recentWrapper);

        data.put("todayExpense", todayExpense);
        data.put("todayIncome", todayIncome);
        data.put("monthExpense", monthExpense);
        data.put("monthIncome", monthIncome);
        data.put("recentRecords", recentRecords);

        return Result.success(data);
    }

    /**
     * 按分类统计
     */
    public Result<?> statsByCategory(Long userId, Integer type, String month) {
        LocalDate startDate = LocalDate.parse(month + "-01", DATE_FORMATTER);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        List<Map<String, Object>> result = recordMapper.sumByCategory(
                userId, type, startDate.toString(), endDate.toString());
        return Result.success(result);
    }

    /**
     * 按日统计趋势
     */
    public Result<?> statsByDay(Long userId, Integer type, String month) {
        LocalDate startDate = LocalDate.parse(month + "-01", DATE_FORMATTER);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        List<Map<String, Object>> result = recordMapper.sumByDay(
                userId, type, startDate.toString(), endDate.toString());
        return Result.success(result);
    }
}