package com.gzh.venuebookingsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gzh.venuebookingsystem.venue.entity.Booking;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BookingMapper extends BaseMapper<Booking> {
}
