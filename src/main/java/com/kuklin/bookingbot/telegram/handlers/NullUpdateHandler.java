package com.kuklin.bookingbot.telegram.handlers;

import com.kuklin.bookingbot.entities.TelegramUser;
import com.kuklin.bookingbot.telegram.TelegramBot;
import com.kuklin.bookingbot.telegram.utils.Command;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@RequiredArgsConstructor
@Slf4j
public class NullUpdateHandler implements UpdateHandler{
    private final TelegramBot telegramBot;
    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        if (update.hasCallbackQuery()) {
            try {
                telegramBot.execute(AnswerCallbackQuery.builder()
                        .text("")
                        .callbackQueryId(update.getCallbackQuery().getId())
                        .build());
            } catch (TelegramApiException e) {
                log.error("Неправильный формат сообщения");
            }
        }
    }

    @Override
    public String getHandlerListName() {
        return Command.NULL.getCommandText();
    }
}
