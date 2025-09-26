package com.gzh.venuebookingsystem.venue.controller;



import com.gzh.venuebookingsystem.common.vo.Result;
import com.gzh.venuebookingsystem.venue.service.impl.VenueServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/venue")

public class VenueController {
    @Autowired
    private VenueServiceImpl venueServiceImpl;

    /**
     * 获取场馆当前日期的状态
     *
     * @param venueId 场馆id
     * @param date    日期
     * @return 场馆状态
     */
    @GetMapping("/{venueId}/status")
    public Result getVenueStatus(
            @PathVariable Integer venueId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {

        // R 是一个统一的响应封装类，你可以自己定义
        return Result.success(venueServiceImpl.getVenueStatus(venueId, date));
    }
}
