package com.saranga.mapper;

import com.saranga.dto.bookingDtos.BookingRequestDto;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.dto.bookingDtos.BookingResponseItemDto;
import com.saranga.entity.*;
import com.saranga.enums.Status;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Component
public class BookingMapper {
    public Booking toBooking(BookingRequestDto b, String status, LocalTime endTime, LocalDateTime createdAt, User user, Business business, Branch branch)
    {
        return new Booking(generateReference(), getStatus(status), b.date(), b.startTime(), endTime, b.specialNote(), createdAt, user, business, branch);
    }

    public BookingResponseDto toBookingResponseDto(Booking book, List<BookingResponseItemDto> bookingResponseItems) {
        return new BookingResponseDto(book.getId(), book.getReference(), book.getBusiness().getId(), book.getBusiness().getName(), book.getBranch().getId(),
                book.getBranch().getName(), book.getDate(), book.getStartTime(), book.getEndTime(), book.getSpecialNote(),
                bookingResponseItems);
    }

    public BookingItem toBookingItem(Double price, Booking booking, BService service)
    {
        return new BookingItem(price, booking, service);
    }

    public BookingResponseItemDto toBookingResponseItemDto(BookingItem saved, BService service) {
        return new BookingResponseItemDto(saved.getId(), service.getId(), service.getName(), service.getPrice(), null, null );
    }

    public BookingResponseItemDto toBookingResponseItemDto(BookingItem saved) {
        return new BookingResponseItemDto(saved.getId(), saved.getService().getId(), saved.getService().getName(), saved.getPrice(), null, null);
    }

    private Status getStatus(String status)
    {
        return status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE;
    }


    private String generateReference()
    {
        String shortId = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0,5)
                .toUpperCase();
        return "BK " + shortId;
    }
}
