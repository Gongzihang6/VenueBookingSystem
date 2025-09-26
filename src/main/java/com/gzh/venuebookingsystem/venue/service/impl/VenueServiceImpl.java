package com.gzh.venuebookingsystem.venue.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gzh.venuebookingsystem.common.vo.CourtStatusVo;
import com.gzh.venuebookingsystem.common.vo.TimeSlotVo;
import com.gzh.venuebookingsystem.common.vo.VenueStatusVo;
import com.gzh.venuebookingsystem.mapper.BookingMapper;
import com.gzh.venuebookingsystem.mapper.CourtMapper;
import com.gzh.venuebookingsystem.mapper.VenueMapper;
import com.gzh.venuebookingsystem.venue.entity.Booking;
import com.gzh.venuebookingsystem.venue.entity.Court;
import com.gzh.venuebookingsystem.venue.entity.CourtStatus;
import com.gzh.venuebookingsystem.venue.entity.Venue;
import com.gzh.venuebookingsystem.venue.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class VenueServiceImpl implements VenueService {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private CourtMapper courtMapper;
    @Autowired
    private VenueMapper venueMapper;
    @Autowired
    private BookingMapper bookingMapper;


    public VenueStatusVo getVenueStatus(Integer venueId, LocalDate date) {
        String cacheKey = "venue:status:" + venueId + ":" + date.toString();

        // 尝试从Redis缓存获取
        VenueStatusVo cachedData = (VenueStatusVo) redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            return cachedData;
        }


        // 如果Redis缓存中不存在，则从数据库中获取数据

        // 首先根据场馆id获取场馆信息
        Venue venue = venueMapper.selectById(venueId);
        if (venue == null) {
            // 如果场馆不存在，可以抛出一个自定义异常或返回null
            throw new RuntimeException("场馆不存在");
        }
        // 获取该场馆下的所有场地
        List<Court> courts = courtMapper.selectList(
                new QueryWrapper<Court>().eq("venue_id", venueId)
        );
        if (courts == null || courts.isEmpty()) {
            // 该场馆下没有任何场地，直接返回一个空列表的VO
            // (此处的处理可以根据业务需求调整)
            return new VenueStatusVo();
        }
        // 获取所有场地的ID列表
        List<Integer> courtIds = courts.stream().map(Court::getId).collect(Collectors.toList());

        List<Booking> bookings = new ArrayList<>();

        // 如果从该场馆下获取的场地ID列表不为空，则根据当前日期和场地ID即court_id查询这些场地的预约状态
        if(!courtIds.isEmpty()){
            bookings = bookingMapper.selectList(
                    new QueryWrapper<Booking>()
                            .in("court_id", courtIds)   // 查询当前日期下courtIds中所有场地id的预约状态信息
                            .eq("booking_date", date)
            );
        }

        if(bookings.isEmpty()){
            return new VenueStatusVo();
        }

        // 将查询到的预订记录转换为一个快速查找的数据结构
        // 用一个 Set 来存储所有 "场地ID:开始时间" 的组合，这样后续判断一个时间段是否被预订时，时间复杂度是 O(1)，非常高效。
        Map<String, Booking> bookingMap = bookings.stream()
                .collect(Collectors.toMap(
                        // 生成Key的Lambda表达式
                        booking -> booking.getCourtId() + ":" + booking.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                        // Value就是Booking对象本身
                        booking -> booking,
                        // 如果万一有重复的Key，保留后一个（理论上不应该发生）
                        (existing, replacement) -> replacement
                ));

        // 组装最终的 VenueStatusVo 对象
        VenueStatusVo dbVo = new VenueStatusVo();
        dbVo.setVenueId(venue.getId());
        dbVo.setVenueName(venue.getName());
        dbVo.setDate(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        dbVo.setDayOfWeek("周" + date.getDayOfWeek().getDisplayName(TextStyle.NARROW, Locale.CHINA));

        // 遍历所有场地，为每个场地生成其一天的时间段状态列表
        List<CourtStatusVo> courtStatusVoList = new ArrayList<>();
        for (Court court : courts) {
            CourtStatusVo courtStatusVo = new CourtStatusVo();
            courtStatusVo.setCourtId(court.getId());
            courtStatusVo.setCourtName(court.getName());

            List<TimeSlotVo> timeSlotVoList = new ArrayList<>();
            // 从早上8点开始，到晚上21点结束，步长为1小时，生成所有时间段
            for (int hour = 8; hour < 22; hour++) {
                LocalTime startTime = LocalTime.of(hour, 0);
                LocalTime endTime = LocalTime.of(hour + 1, 0);

                String startTimeStr = startTime.format(DateTimeFormatter.ofPattern("HH:mm"));
                String endTimeStr = endTime.format(DateTimeFormatter.ofPattern("HH:mm"));

                // 创建用于在Set中查找的key
                String lookupKey = court.getId() + ":" + startTimeStr;

                // 判断该时间段是否在 "bookedSlots" 这个Set中
                Booking booking = bookingMap.get(lookupKey);

                // 创建并填充TimeSlotVo
                TimeSlotVo timeSlotVo = new TimeSlotVo(
                        startTimeStr,
                        endTimeStr,
                        booking==null? CourtStatus.UNORDERED:booking.getStatus(),
                        venue.getPrice()
                ); // 根据场馆ID获取价格

                timeSlotVoList.add(timeSlotVo);
            }
            courtStatusVo.setTimeSlotsList(timeSlotVoList);
            courtStatusVoList.add(courtStatusVo);
        }
        dbVo.setCourtsList(courtStatusVoList);

        // 3. 将数据存入Redis缓存，并设置过期时间（比如24小时）
        redisTemplate.opsForValue().set(cacheKey, dbVo, 24, TimeUnit.HOURS);

        return dbVo;
    }
}
