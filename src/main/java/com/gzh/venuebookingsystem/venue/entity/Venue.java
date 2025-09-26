package com.gzh.venuebookingsystem.venue.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("venues")
public class Venue {
    private Integer id;            // 场馆编号，如羽毛球-1，乒乓球-2
    private String name;        // 场馆名称，如羽毛球馆，乒乓球馆
    private BigDecimal price;   // 场馆价格，单位元/小时
}
