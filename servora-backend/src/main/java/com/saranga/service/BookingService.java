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
import org.springframework.transaction.annotation.Isolation;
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

        BookingSlot slot = checkSlot(dto.businessId(), dto.branchId(), dto.serviceId(), dto.date(), dto.startTime(), null);

        Integer userId = UserUtils.getUser().getId();

        User user = userRepo.findById(userId).orElseThrow(() -> UserException.userNotFound("User not found"));

        // mapping to Booking
         Booking booking = new Booking("BK-" + UUID.randomUUID().toString(),
                BookingStatus.REQUESTED,
                dto.date(), dto.startTime(), slot.endTime(),
                dto.specialNote(), LocalDateTime.now(),
                 slot.totalPrice() , user,
                slot.branch(), slot.services()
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
    @Transactional
    public String changeStatusBooking(Integer id, BookingStatus status) {
        Booking booking = repo.findWithLockByIdAndBranch_Business_User_Id(id, UserUtils.getUser().getId())
                .orElseThrow(() -> ApiException.notFound("Booking not found"));

        if (!booking.getStatus().canTransitionTo(status))
            throw ApiException.conflict(booking.getStatus() + " -> " + status + "is not allowed");

        booking.setStatus(status);
        return "Successfully, Booking " + status.name();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<BookingNormalDto> getBusinessAllBookings(Integer branchId, String status, LocalDate date, Integer pageNo, Integer size) {
        Integer ownerId = UserUtils.getUser().getId();
        if (!branchRepo.existsByIdAndBusiness_User_Id(branchId, ownerId))
            throw ApiException.notFound("Branch not found");

        PageRequest pageable = PageRequest.of(pageNo, size, Sort.by("date", "startTime", "id").descending());

        Page<BookingNormalDto> page = repo.findAllByBranch(branchId, status, date, pageable);

        return new PageResponseDto<>(page.getContent(), (int) page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional
    public String cancelBooking(Integer id) {
        Booking booking = repo.findWithLockByIdAndCustomer_Id(id, UserUtils.getUser().getId()).orElseThrow(() -> ApiException.notFound("Booking not found"));

        if (booking.getStatus() != BookingStatus.REQUESTED && booking.getStatus() != BookingStatus.ACCEPTED)
            throw ApiException.conflict(booking.getStatus() + " -> CANCELLED  is not allowed");
        booking.setStatus(BookingStatus.CANCELLED);

        repo.save(booking);
        return "Successfully,  canceled the booking";
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public String rescheduleBooking(Integer id, BookingRescheduleDto dto) {

        Booking booking = repo.findWithLockByIdAndCustomer_Id(id, UserUtils.getUser().getId())
                .orElseThrow(() -> ApiException.notFound("Booking not found"));

        if (booking.getStatus() != BookingStatus.REQUESTED)
            throw ApiException.conflict("Only a requested booking can be rescheduled");

        List<Integer> servicesIds = booking.getServiceList().stream().map(BService::getId).toList();

        BookingSlot slot = checkSlot(booking.getBranch().getBusiness().getId(), booking.getBranch().getId(), servicesIds, dto.date(), dto.startTime(), booking.getId());

        booking.setDate(dto.date());
        booking.setStartTime(dto.startTime());
        booking.setEndTime(slot.endTime());

        return "Successfully, Booking rescheduled";
    }

    private BookingSlot checkSlot(Integer businessId, Integer branchId, List<Integer> serviceIds,
                                  LocalDate date, LocalTime startTime, Integer ignoreBookingId) {

        if (LocalDateTime.of(date, startTime).isBefore(LocalDateTime.now()))
            throw ApiException.badRequest("The start time has already passed");

        // Lock the branch, so two bookings can't take the same time together
        Branch branch = branchRepo.findWithLockByIdAndBusiness_Id(branchId, businessId)
                .orElseThrow(() -> ApiException.notFound("Invalid Branch"));

        List<BService> services = serviceRepo.findAllById(serviceIds);

        if (services.size() != new HashSet<>(serviceIds).size()
                || !branch.getServiceList().containsAll(services))
            throw ApiException.badRequest("Some services are not available at this branch");

        if (branch.getBusiness().getStatus().equals(Status.INACTIVE))
            throw ApiException.notFound("Business is Invalid");
        if (branch.getStatus().equals(Status.INACTIVE))
            throw ApiException.notFound("Branch is Invalid");
        if (services.stream().anyMatch(s -> s.getStatus().equals(Status.INACTIVE)))
            throw ApiException.notFound("Some of the services are Invalid");

        int duration = services.stream().mapToInt(s -> s.getDuration().toSecondOfDay() / 60).sum();
        double totalPrice = services.stream().mapToDouble(BService::getPrice).sum();

        int startMinutes = startTime.toSecondOfDay() / 60;
        if (startMinutes + duration >= 24 * 60)
            throw ApiException.badRequest("The booking must end before midnight");

        LocalTime endTime = startTime.plusMinutes(duration);

        if (repo.existsOverlap(branch.getId(), date, startTime, endTime,
                List.of(BookingStatus.REQUESTED, BookingStatus.ACCEPTED), ignoreBookingId))
            throw ApiException.conflict("This time is already booked");

        return new BookingSlot(branch, services, endTime, totalPrice);
    }

}
