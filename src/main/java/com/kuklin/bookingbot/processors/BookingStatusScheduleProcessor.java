package com.kuklin.bookingbot.processors;

import com.kuklin.bookingbot.entities.Booking;
import com.kuklin.bookingbot.entities.TelegramUser;
import com.kuklin.bookingbot.services.TelegramService;
import com.kuklin.bookingbot.services.TelegramUserService;
import com.kuklin.bookingbot.services.bookingservices.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingStatusScheduleProcessor implements ScheduleProcessor{
    private final BookingService bookingService;
    private final TelegramUserService telegramUserService;
    private final TelegramService telegramService;
    private static final String BOOKING_REMOVE = "Время бронирование истекло!";
    @Override
    @Transactional
    public void process() {
        //Забронированные
        List<Booking> bookingsBooked = bookingService.getAllBookingsByStatus(Booking.Status.BOOKED);
        //В процессе бронирования
        List<Booking> bookingsBooking = bookingService.getAllBookingsByStatus(Booking.Status.BOOKING);
        checkAndProcessBooked(bookingsBooked);
        checkAndProcessBooking(bookingsBooking);
    }

    private void checkAndProcessBooked(List<Booking> bookings) {
        LocalDateTime now = LocalDateTime.now();
        for (Booking booking : bookings) {
            if (booking.getEndTime().isBefore(now)) {
                bookingService.updateStatus(booking, Booking.Status.COMPLETED);
            }
        }
    }

    private void checkAndProcessBooking(List<Booking> bookings) {
        int defaultBookingProcessTime = 10;
        LocalDateTime now = LocalDateTime.now();
        for (Booking booking : bookings) {
            if (Duration.between(booking.getUpdatedAt(), now).toMinutes() > defaultBookingProcessTime) {
                bookingService.deleteById(booking.getId());
                TelegramUser telegramUser = telegramUserService.getTelegramUserByIdOrNull(booking.getTelegramUserId());
                telegramService.sendReturnedMessage(telegramUser.getTelegramId(), BOOKING_REMOVE);
            }
        }
    }

    @Override
    public String getSchedulerName() {
        return this.getClass().getSimpleName();
    }
}
