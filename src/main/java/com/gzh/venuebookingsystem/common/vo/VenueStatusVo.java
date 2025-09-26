package com.gzh.venuebookingsystem.common.vo;

import lombok.Data;

import java.util.List;

@Data
public class VenueStatusVo {
    private Integer venueId;        // 场馆id，1羽毛球，2乒乓球
    private String venueName;       // 场馆名称
    private String date;            // 预约日期，格式为 2025-09-26
    private String dayOfWeek;
    private List<CourtStatusVo> courtsList;
}
