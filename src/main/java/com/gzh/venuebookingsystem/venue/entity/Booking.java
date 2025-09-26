package com.gzh.venuebookingsystem.venue.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("bookings")
public class Booking {
    private Long id;                // 预约编号
    private String bookingNo;       // 预约订单号
    private String userId;          // 预约者的用户编号
    private Integer venueId;        // 预约的场馆编号  1羽毛球，2乒乓球
    private Integer courtId;         // 预约的场地编号，羽毛球1-20，乒乓球1-36
    private LocalDate bookingDate;      // 预约的日期
    private LocalDateTime startTime;    // 预约的开始时间
    private LocalDateTime endTime;      // 预约的结束时间
    private Integer amount;             // 预约的场地价格
    private CourtStatus status;         // 预约的场馆状态
}


