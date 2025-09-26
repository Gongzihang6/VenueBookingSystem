package com.gzh.venuebookingsystem.venue.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("courts")
public class Court {
    private Integer id;            // 具体场地编号，如羽毛球1-20，乒乓球1-36
    private Integer venueId;       // 场馆编号，如羽毛球1，乒乓球2
    private String name;        // 场地名称，如羽毛球01，乒乓球01
}
