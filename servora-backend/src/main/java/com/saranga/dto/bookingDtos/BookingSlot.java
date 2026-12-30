package com.saranga.dto.bookingDtos;

import com.saranga.entity.BService;
import com.saranga.entity.Branch;

import java.time.LocalTime;
import java.util.List;

public record BookingSlot(Branch branch,
                          List<BService> services,
                          LocalTime endTime,
                          double totalPrice) {}
