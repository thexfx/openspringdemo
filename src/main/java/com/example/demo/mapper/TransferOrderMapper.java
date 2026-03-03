package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.TransferOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper
public interface TransferOrderMapper extends BaseMapper<TransferOrder> {
    
    @Select("SELECT COALESCE(SUM(amount), 0) FROM transfer_orders " +
            "WHERE from_account_id = #{accountId} AND status IN (1, 2, 4) " +
            "AND created_at BETWEEN #{startTime} AND #{endTime}")
    BigDecimal sumTodayTransferAmount(@Param("accountId") Long accountId,
                                       @Param("startTime") LocalDateTime startTime,
                                       @Param("endTime") LocalDateTime endTime);
}