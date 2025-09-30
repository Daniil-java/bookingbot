package com.kuklin.bookingbot.telegram.handlers;

import com.kuklin.bookingbot.entities.Booking;
import com.kuklin.bookingbot.entities.BookingObject;
import com.kuklin.bookingbot.entities.TelegramUser;
import com.kuklin.bookingbot.services.TelegramService;
import com.kuklin.bookingbot.services.bookingservices.BookingObjectService;
import com.kuklin.bookingbot.services.bookingservices.BookingService;
import com.kuklin.bookingbot.telegram.TelegramFacade;
import com.kuklin.bookingbot.telegram.utils.Command;
import com.kuklin.bookingbot.telegram.utils.TelegramKeyboard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import static com.kuklin.bookingbot.telegram.utils.TelegramKeyboard.button;

@Component
@RequiredArgsConstructor
public class BookingListHandler implements UpdateHandler{
    private final TelegramService telegramService;
    private final BookingService bookingService;
    private final BookingObjectService bookingObjectService;
    private final DeleteBookingUpdateHandler deleteBookingUpdateHandler;
    private static final String CANCEL_BTN = "Отменить";
    private static final String RESPONSE_MSG = "У вас нет актуальных записей";
    /*
    Ожидается только message
    Обработчик отвечает за
    Получение списка бронирований пользователя.
    Отдельное сообщения для каждого бронирования, с кнопкой удаления записи
     */
    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        Message message = update.getMessage();
        Long chatId = message.getChatId();

        //Получение списка бронирований пользователя
        List<Booking> bookings = bookingService.findByTelegramUserIdAndStatus(telegramUser.getTelegramId(), Booking.Status.BOOKED);

        //Отправка отдельного сообщения для каждой брони
        for (Booking booking: bookings) {
            telegramService.sendReturnedMessage(
                    chatId,
                    getResponseMessageText(booking),
                    getDeleteKeyboard(booking.getId()),
                    null
            );
        }

        if (bookings.isEmpty()) {
            telegramService.sendReturnedMessage(chatId, RESPONSE_MSG);
        }
    }

    /*
    Создание клавиатуры с кнопкой удаления
     */
    private InlineKeyboardMarkup getDeleteKeyboard(Long bookingId) {
        TelegramKeyboard.TelegramKeyboardBuilder builder = TelegramKeyboard.builder();

        String callback = deleteBookingUpdateHandler.getHandlerListName() + TelegramFacade.DELIMETER + bookingId;
        builder.row(button(CANCEL_BTN, callback));
        return builder.build();
    }

    /*
    Формирование текста ответного сообщения
     */
    private String getResponseMessageText(Booking booking) {
        BookingObject bookingObject = bookingObjectService.getByIdOrNull(booking.getBookingObjectId());

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("ru"));
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("✨ ").append(bookingObject.getName()).append(" ✨").append("\n\n");
        sb.append("📅 ").append(booking.getStartTime().format(dateFormatter)).append("\n");
        sb.append("⏰ ")
                .append(booking.getStartTime().format(timeFormatter))
                .append(" – ")
                .append(booking.getEndTime().format(timeFormatter)).append("\n\n");
        sb.append("✅ Ваша бронь подтверждена!");

        return sb.toString();
    }

    @Override
    public String getHandlerListName() {
        return Command.MYLIST.getCommandText();
    }
}
