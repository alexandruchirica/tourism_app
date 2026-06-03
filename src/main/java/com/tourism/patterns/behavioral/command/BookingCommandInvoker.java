package com.tourism.patterns.behavioral.command;

import com.tourism.domain.model.Booking;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pattern: COMMAND — Invoker
 *
 * Execută comenzi și menține istoricul per user pentru undo.
 * Nu știe nimic despre ce fac comenzile — SRP respectat.
 * Istoricul este izolat per userId pentru thread-safety.
 */
@Slf4j
@Component
public class BookingCommandInvoker {

    private final Map<Long, Deque<BookingCommandInterface>> userHistories =
            new ConcurrentHashMap<>();

    public Booking execute(Long userId, BookingCommandInterface command) {
        Booking result = command.execute();
        userHistories.computeIfAbsent(userId, k -> new ArrayDeque<>()).push(command);
        log.debug("Comandă '{}' executată pentru user {}. Históric: {} comenzi",
                command.getCommandType(), userId,
                userHistories.get(userId).size());
        return result;
    }

    public Booking undoLast(Long userId) {
        Deque<BookingCommandInterface> history = userHistories.get(userId);
        if (history == null || history.isEmpty())
            throw new IllegalStateException("Nu există comenzi de anulat pentru user " + userId);
        BookingCommandInterface last = history.pop();
        log.info("Undo comandă '{}' pentru user {}", last.getCommandType(), userId);
        return last.undo();
    }

    public int getHistorySize(Long userId) {
        Deque<BookingCommandInterface> h = userHistories.get(userId);
        return h == null ? 0 : h.size();
    }
}
