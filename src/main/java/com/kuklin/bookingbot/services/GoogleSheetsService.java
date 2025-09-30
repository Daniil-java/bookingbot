package com.kuklin.bookingbot.services;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.*;
import com.kuklin.bookingbot.entities.Booking;
import com.kuklin.bookingbot.entities.BookingObject;
import com.kuklin.bookingbot.entities.FormAnswer;
import com.kuklin.bookingbot.entities.TelegramUser;
import com.kuklin.bookingbot.services.bookingservices.BookingObjectService;
import com.kuklin.bookingbot.services.bookingservices.FormAnswerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GoogleSheetsService {

    private final Sheets sheets;
    private final BookingObjectService bookingObjectService;
    private final FormAnswerService formAnswerService;
    private final TelegramUserService telegramUserService;
    private static final String SPREADSHEET_ID = "1ew0iEiY6Otvn8jD2l2vmBmxw5hUDMGJ1nW6gXdLqFqk";
    private static final String RANGE = "Бронирование"; // Название листа

    public void appendBooking(Booking booking) throws IOException {
        TelegramUser telegramUser = telegramUserService.getTelegramUserByIdOrNull(booking.getTelegramUserId());
        BookingObject bookingObject = bookingObjectService.getByIdOrNull(booking.getBookingObjectId());
        FormAnswer formAnswer = formAnswerService.findByBookingIdOrNull(booking.getId());
        List<Object> row = List.of(
                booking.getId(),
                bookingObject.getName(),
                telegramUser.getFirstname(),
                formAnswer.getAnswer(),
                booking.getStartTime().toString(),
                booking.getEndTime().toString(),
                booking.getStatus().name(),
                booking.getCreatedAt().toString(),
                booking.getUpdatedAt().toString()
        );

        ValueRange body = new ValueRange().setValues(List.of(row));

        sheets.spreadsheets().values()
                .append(SPREADSHEET_ID, RANGE, body)
                .setValueInputOption("RAW")
                .execute();
    }


    public void updateBookingStatus(Long bookingId, Booking.Status newStatus) throws IOException {
        // 1. Читаем все строки
        ValueRange response = sheets.spreadsheets().values()
                .get(SPREADSHEET_ID, RANGE)
                .execute();

        List<List<Object>> values = response.getValues();
        if (values == null || values.isEmpty()) return;

        // 2. Ищем строку по ID (в колонке A)
        int rowIndex = -1;
        for (int i = 1; i < values.size(); i++) { // начинаем с 1, т.к. 0 — заголовки
            if (values.get(i).size() > 0 && values.get(i).get(0).toString().equals(bookingId.toString())) {
                rowIndex = i + 1; // +1, т.к. индексация в A1 начинается с 1
                break;
            }
        }

        if (rowIndex == -1) return; // не нашли

        // 3. Обновляем колонку F (статус)
        String range = RANGE + "!G" + rowIndex;

        ValueRange body = new ValueRange().setValues(List.of(List.of(newStatus.name())));

        sheets.spreadsheets().values()
                .update(SPREADSHEET_ID, range, body)
                .setValueInputOption("RAW")
                .execute();
    }



}
