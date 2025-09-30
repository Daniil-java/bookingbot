package com.kuklin.bookingbot.services;

import com.kuklin.bookingbot.processors.BookingStatusScheduleProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {
    private final BookingStatusScheduleProcessor bookingStatusScheduleProcessor;

    @Scheduled(cron = "0 */10 * * * *")
    public void ordersCheckUpdateScheduleProcessor() {
        log.info(bookingStatusScheduleProcessor.getSchedulerName() + " started working!");
        bookingStatusScheduleProcessor.process();
    }


}
