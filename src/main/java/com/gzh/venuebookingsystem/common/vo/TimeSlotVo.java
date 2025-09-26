package com.gzh.venuebookingsystem.common.vo;


import com.gzh.venuebookingsystem.venue.entity.CourtStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

// 表示一片场地在一个最小时间段内的状态
@Data
@AllArgsConstructor
public class TimeSlotVo {
    /**
     * 开始时间, 格式 "HH:mm"
     */
    private String startTime;

    /**
     * 结束时间, 格式 "HH:mm"
     */
    private String endTime;

    /**
     * 场地状态
     * UPCOMING,       // 即将开始
     * ONGOING,        // 进行中
     * COMPLETED,      // 已完成
     * CANCELED;       // 已取消
     * UNORDERED;      // 未预约
     */
    private CourtStatus status;

    /**
     * 该时间段的价格
     */
    private BigDecimal price;
}
