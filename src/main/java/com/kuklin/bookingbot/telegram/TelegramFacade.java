package com.kuklin.bookingbot.telegram;

import com.kuklin.bookingbot.entities.ConversationState;
import com.kuklin.bookingbot.entities.TelegramUser;
import com.kuklin.bookingbot.services.TelegramUserService;
import com.kuklin.bookingbot.services.bookingservices.ConversationStateService;
import com.kuklin.bookingbot.telegram.handlers.UpdateHandler;
import com.kuklin.bookingbot.telegram.utils.Command;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class TelegramFacade {
    @Autowired
    private TelegramUserService telegramUserService;
    @Autowired
    private ConversationStateService conversationStateService;
    private Map<String, UpdateHandler> updateHandlerMap = new ConcurrentHashMap<>();
    public static final String DELIMETER = "&";

    public void register(String command, UpdateHandler updateHandler) {
        if (updateHandlerMap.containsKey(command)) {
            log.error("This command is already exists!");
        }
        updateHandlerMap.put(command, updateHandler);
    }

    public void handleUpdate(Update update) {
        if (!update.hasCallbackQuery() && !update.hasMessage()) return;
        User user = update.getMessage() != null ?
                update.getMessage().getFrom() :
                update.getCallbackQuery().getFrom();

        TelegramUser telegramUser = telegramUserService.createOrGetUserByTelegram(user);

        processInputUpdate(update, telegramUser.getTelegramId()).handle(update, telegramUser);
    }

    public UpdateHandler processInputUpdate(Update update, Long telegramUserId) {
        String request;
        if (update.hasCallbackQuery()) {
            request = update.getCallbackQuery().getData().split(DELIMETER)[0];
        } else {
            request = update.getMessage().getText().split(DELIMETER)[0];
        }

        UpdateHandler updateHandler = updateHandlerMap.get(request);
        if (updateHandler == null) {
            ConversationState state = getUserState(telegramUserId);
            if (state != null && state.getStep().equals(ConversationState.Step.FILL_FORM)) {
                return updateHandlerMap.get(Command.FORM.getCommandText());
            } else {
                return updateHandlerMap.get(Command.NULL.getCommandText());
            }
        } else {
            return updateHandler;
        }


    }

    private ConversationState getUserState(Long telegramUserId) {
        return conversationStateService
                .getConversationStateByTelegramUserIdOrNull(telegramUserId)
                ;
    }
}
