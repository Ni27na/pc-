package com.bookkeeper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookkeeper.entity.Record;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 记账记录 Mapper 接口
 */
@Mapper
public interface RecordMapper extends BaseMapper<Record> {

    /**
     * 按分类统计支出/收入金额
     * 返回：categoryName, totalAmount
     */
    @Select("SELECT c.name AS categoryName, COALESCE(SUM(r.amount), 0) AS totalAmount " +
            "FROM record r LEFT JOIN category c ON r.category_id = c.id " +
            "WHERE r.user_id = #{userId} AND r.type = #{type} " +
            "AND r.record_date BETWEEN #{startDate} AND #{endDate} " +
            "AND r.deleted = 0 " +
            "GROUP BY r.category_id, c.name ORDER BY totalAmount DESC")
    List<Map<String, Object>> sumByCategory(Long userId, Integer type, String startDate, String endDate);

    /**
     * 按月统计每日支出/收入总额
     */
    @Select("SELECT DATE_FORMAT(r.record_date, '%Y-%m-%d') AS date, COALESCE(SUM(r.amount), 0) AS totalAmount " +
            "FROM record r " +
            "WHERE r.user_id = #{userId} AND r.type = #{type} " +
            "AND r.record_date BETWEEN #{startDate} AND #{endDate} " +
            "AND r.deleted = 0 " +
            "GROUP BY r.record_date ORDER BY r.record_date")
    List<Map<String, Object>> sumByDay(Long userId, Integer type, String startDate, String endDate);
}