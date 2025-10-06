package com.kuklin.bookingbot.telegram.utils;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum Command {
    START("/start"),
    BOOKINGOBJECT("📅 Забронировать"),
    CALENDAR("/calendar"),
    BOOKTIME("/booktime"),
    BOOK("/book"),
    FORM("/form"),
    MYLIST("\uD83D\uDCDA Моя бронь"),
    DELETE_BOOKING("/deletebook"),
    NULL("null")
    ;

    private final String commandText;
}
