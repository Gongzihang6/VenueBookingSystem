package com.gzh.venuebookingsystem.common.vo;

import lombok.Data;

import java.util.List;

@Data
public class CourtStatusVo {

    private Integer courtId;                // 具体场地编号，如羽毛球1-20，乒乓球1-36
    private String courtName;               // 场地名称，如羽毛球01，乒乓球01
    private List<TimeSlotVo> timeSlotsList;     // 该场地在指定日期的所有时间段列表
}
