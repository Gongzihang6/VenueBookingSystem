package com.gzh.venuebookingsystem.venue.service;

import com.gzh.venuebookingsystem.common.vo.VenueStatusVo;

import java.time.LocalDate;

public interface VenueService {

    VenueStatusVo getVenueStatus(Integer venueId, LocalDate date);
}
