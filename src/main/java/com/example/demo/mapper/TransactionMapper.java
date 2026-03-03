package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Transaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper
public interface TransactionMapper extends BaseMapper<Transaction> {
    
    @Select("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE account_id = #{accountId} AND transaction_type = #{type} " +
            "AND status = 1 AND created_at BETWEEN #{startTime} AND #{endTime}")
    BigDecimal sumAmountByTypeAndTime(@Param("accountId") Long accountId,
                                      @Param("type") String type,
                                      @Param("startTime") LocalDateTime startTime,
                                      @Param("endTime") LocalDateTime endTime);
}