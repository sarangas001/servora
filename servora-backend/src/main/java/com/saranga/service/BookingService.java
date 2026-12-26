package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.bookingDtos.*;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.*;
import com.saranga.enums.BookingStatus;
import com.saranga.exception.BusinessException;
import com.saranga.exception.UserException;
import com.saranga.repo.*;
import com.saranga.service.impl.IBookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService implements IBookingService {

    private final IBookingRepo repo;
    private final IServiceRepo serviceRepo;
    private final IUserRepo userRepo;
    private final IBranchRepo branchRepo;

    public BookingService(IBookingRepo repo, IServiceRepo serviceRepo, IUserRepo userRepo, IBranchRepo branchRepo) {
        this.repo = repo;
        this.serviceRepo = serviceRepo;
        this.userRepo = userRepo;
        this.branchRepo = branchRepo;
    }

    @Override
    @Transactional
    public String requestTheBooking(BookingRequestDto dto) {
        Integer userId = UserUtils.getUser().getId();

        User user = userRepo.findById(userId).orElseThrow(() -> UserException.userNotFound("User not found"));

        List<BService> serviceList = serviceRepo.findAllById(dto.serviceId());

        Branch branch = branchRepo.findByIdAndBusiness_id(dto.branchId(), dto.businessId()).orElseThrow(() -> new IllegalArgumentException("Invalid Branch"));

        int duration = serviceList.stream().mapToInt(s -> s.getDuration().toSecondOfDay() / 60).sum();
        double totalPrice = serviceList.stream().mapToDouble(BService::getPrice).sum();

        // mapping to Booking
         Booking booking = new Booking("BK-" + UUID.randomUUID(),
                BookingStatus.REQUESTED,
                dto.date(), dto.startTime(), dto.startTime().plusMinutes(duration),
                dto.specialNote(), LocalDateTime.now(),
                 totalPrice , user,
                branch, serviceList
        );

        repo.save(booking);
        return booking.getReference();
    }

    @Override
    public List<BookingNormalDto> getCustomerOwnBookings() {
        Integer id = UserUtils.getUser().getId();
        return repo.findAllByUser(id);
    }

    @Override
    public BookingResponseDto getOwnBookingDetails(Integer id) {
        BookingResponseDto dto = repo.findDetailsById(id).orElseThrow(() -> BusinessException.notFoundException("Booking not found : " + id));
        List<ServiceResponseDto> serviceList =  repo.findServiceDtoById(id);
        dto.setServiceList(serviceList);
        return dto;
    }

    @Override
    public String changeStatusBooking(Integer id, BookingStatus status) {
        repo.updateStatusById(id,status);
        return "Successfully, Booking " + status.name();
    }
}
