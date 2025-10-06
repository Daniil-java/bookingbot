package com.kuklin.bookingbot.telegram.handlers;

import com.kuklin.bookingbot.entities.TelegramUser;
import com.kuklin.bookingbot.services.TelegramService;
import com.kuklin.bookingbot.telegram.utils.Command;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
@RequiredArgsConstructor
public class StartUpdateHandler implements UpdateHandler {

    private static final String START_MESSAGE =
            """
                    <b>Бот для бронирования (пример)</b>
                    Таблица записей
                    https://docs.google.com/spreadsheets/d/1ew0iEiY6Otvn8jD2l2vmBmxw5hUDMGJ1nW6gXdLqFqk/edit?gid=0#gid=0
                    """;

    private final TelegramService telegramService;

    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        telegramService.sendReturnedMessage(
                update.getMessage().getChatId(),
                START_MESSAGE
        );
    }

    @Override
    public String getHandlerListName() {
        return Command.START.getCommandText();
    }
}
