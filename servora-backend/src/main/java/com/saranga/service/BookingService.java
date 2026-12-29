package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.PageResponseDto;
import com.saranga.dto.bookingDtos.*;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.*;
import com.saranga.enums.BookingStatus;
import com.saranga.enums.Status;
import com.saranga.exception.ApiException;
import com.saranga.exception.BusinessException;
import com.saranga.exception.UserException;
import com.saranga.repo.*;
import com.saranga.service.impl.IBookingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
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

        if (LocalDateTime.of(dto.date(), dto.startTime()).isBefore(LocalDateTime.now())) {
            throw ApiException.badRequest("The start time has already passed");
        }

        Integer userId = UserUtils.getUser().getId();

        Branch branch = branchRepo.findWithLockByIdAndBusiness_Id(dto.branchId(), dto.businessId()).orElseThrow(() -> ApiException.notFound("Invalid Branch"));

        User user = userRepo.findById(userId).orElseThrow(() -> UserException.userNotFound("User not found"));

        List<BService> serviceList = serviceRepo.findAllById(dto.serviceId());


        if (serviceList.size() != new HashSet<>(
                dto.serviceId()).size() || !branch.getServiceList().containsAll(serviceList)
        ) throw ApiException.badRequest("Some services are not available at this branch");

        // Check whether business and branch are active, and that every service exists, is active and belongs to the branch
        if (branch.getBusiness().getStatus().equals(Status.INACTIVE))
        {
            throw ApiException.notFound("Business is Invalid");
        } else if (branch.getStatus().equals(Status.INACTIVE)) {
            throw ApiException.notFound("Branch is Invalid");
        } else if (serviceList.stream().anyMatch(s -> s.getStatus().equals(Status.INACTIVE))) {
            throw ApiException.notFound("Some of the services are Invalid");
        }

        int duration = serviceList.stream().mapToInt(s -> s.getDuration().toSecondOfDay() / 60).sum();
        double totalPrice = serviceList.stream().mapToDouble(BService::getPrice).sum();
        LocalTime endTime = dto.startTime().plusMinutes(duration);

        // Check whether endTime is an after midnight
        int startMinutes = dto.startTime().toSecondOfDay() / 60;
        if ( startMinutes + duration >= 24 * 60 )
            throw ApiException.badRequest("The booking must end before midnight");

        //load the user and services, do your checks, calculate endTim
        if (repo.existsOverlap(branch.getId(), dto.date(), dto.startTime(), endTime, List.of(BookingStatus.REQUESTED, BookingStatus.ACCEPTED)))
            throw ApiException.conflict("This time is already booked");

        // mapping to Booking
         Booking booking = new Booking("BK-" + UUID.randomUUID().toString(),
                BookingStatus.REQUESTED,
                dto.date(), dto.startTime(), endTime,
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

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<BookingNormalDto> getBusinessAllBookings(Integer branchId, String status, LocalDate date, Integer pgNo, Integer size) {
        Integer ownerId = UserUtils.getUser().getId();
        if (!branchRepo.existsByIdAndBusiness_User_Id(branchId, ownerId))
            throw ApiException.notFound("Branch not found");

        PageRequest pageable = PageRequest.of(pgNo, size, Sort.by("date", "startTime", "id").descending());

        Page<BookingNormalDto> page = repo.findAllByBranch(branchId, status, date, pageable);

        return new PageResponseDto<>(page.getContent(), (int) page.getTotalElements(), page.getTotalPages());
    }
}
