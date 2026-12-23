package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.PageResponseDto;
import com.saranga.dto.bookingDtos.*;
import com.saranga.entity.*;
import com.saranga.enums.Status;
import com.saranga.exception.ServiceException;
import com.saranga.mapper.BookingMapper;
import com.saranga.mapper.PageResponseMapper;
import com.saranga.repo.*;
import com.saranga.service.impl.IBookingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookingService implements IBookingService {
    private final IBookingRepo repo;
    private final IBusinessRepo businessRepo;
    private final IUserRepo userRepo;
    private final IBranchRepo branchRepo;
    private final IServiceRepo serviceRepo;
    private final IBookingItemRepo bookingItemRepo;

    private final BookingMapper mapper;
    private final PageResponseMapper<BookingResponseDto> pageResponseMapper;

    public BookingService(IBookingRepo repo, IBusinessRepo businessRepo, IUserRepo userRepo, IBranchRepo branchRepo, IServiceRepo serviceRepo, IBookingItemRepo bookingItemRepo, BookingMapper mapper, PageResponseMapper<BookingResponseDto> pageResponseMapper) {
        this.repo = repo;
        this.businessRepo = businessRepo;
        this.userRepo = userRepo;
        this.branchRepo = branchRepo;
        this.serviceRepo = serviceRepo;
        this.bookingItemRepo = bookingItemRepo;
        this.mapper = mapper;
        this.pageResponseMapper = pageResponseMapper;
    }

    @Override
    public BookingResponseDto createBooking(BookingRequestDto bookingRequestDto) {
        // Collect all the business, user , branch details
        Business business = businessRepo.findById(bookingRequestDto.businessId()).get();
        User user = UserUtils.getUser();
        Branch branch = branchRepo.findById(bookingRequestDto.branchId()).get();

        // Calculate the end Time
        List<Integer> servicesIds = bookingRequestDto.bookingItem().stream().map(BookingRequestItemDto::ServiceId).distinct().toList();
        LocalTime endTime = calculateEndTime(bookingRequestDto.startTime(), servicesIds);


        // Mapping to the booking
        Booking booking = mapper.toBooking(bookingRequestDto, "Active", endTime, LocalDateTime.now(), user, business, branch);

        // Get booking items
        List<BookingItem> bookingItemList = serviceRepo.findAllById(servicesIds).stream()
                .map(service -> mapper.toBookingItem(service.getPrice(), booking, service)).toList();

        booking.setBookingItems(bookingItemList);

        // Saved to the booking
        Booking savedBook = repo.save(booking);

        List<BookingResponseItemDto> list = bookingItemList.stream().map(mapper::toBookingResponseItemDto).toList();

        return mapper.toBookingResponseDto(savedBook, list);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponseDto getBooking(Integer id) {
        Booking booking = repo.findById(id).get();
        List<BookingResponseItemDto> list = booking.getBookingItems().stream().map(mapper::toBookingResponseItemDto).toList();
        return mapper.toBookingResponseDto(booking, list);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<BookingResponseDto> getMyBookings(Integer pageNo, Integer size) {
        PageRequest pageable = PageRequest.of(pageNo, size);
        User user = UserUtils.getUser();
        Page<Booking> page = repo.findAllByUser(user, pageable);
        List<Booking> content = page.getContent();
        Map<Integer, List<BookingResponseItemDto>> collect = content.stream().collect(Collectors.toMap(
                Booking::getId,
                b -> b.getBookingItems().stream().map(mapper::toBookingResponseItemDto).toList()
        ));
        List<BookingResponseDto> list = content.stream().map(item -> mapper.toBookingResponseDto(item, collect.get(item.getId()))).toList();
        return pageResponseMapper.toPageResponse(list, (int) page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public String changeStatus(Integer id, String status) {
        Booking booking = repo.findById(id).get();
        booking.setStatus(status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
        repo.save(booking);
        return "Successfully change Status of Booking No : " + booking.getId();
    }

    @Override
    public String resheduleBookings(RescheduleBookingRequestDto requestDto) {
        repo.updateByIdToDateTime(requestDto.id(), requestDto.date(), requestDto.startTime());
        return "Successfully, Reschedule the  date and time";
    }


    private LocalTime calculateEndTime(LocalTime startTime ,List<Integer> servicesId) {
        // 1. Load the services with duration
        Map<Integer, Duration> durationById = serviceRepo.findAllById(servicesId).stream()
                .collect(Collectors.toMap(
                        BService::getId,
                        s -> Duration.between(LocalTime.MIDNIGHT, s.getDuration())
                ));

        // 2. calculate
        Duration total = Duration.ZERO;
        for (Integer service: servicesId  )
        {
            Duration d = durationById.get(service);
            if (d == null)
            {
                throw ServiceException.DurationNotFound("Service not found");
            }
            total = total.plus(d);
        }
        return startTime.plus(total);
    }
}
