package edu.whu.minispring.library;

import java.util.ArrayList;
import java.util.List;

/** In-memory synchronous publisher for borrow success events. */
public final class BorrowEventPublisher {

    private final List<BorrowSucceededListener> listeners = new ArrayList<>();

    public void addListener(BorrowSucceededListener listener) {
        listeners.add(listener);
    }

    public void publish(BorrowSucceededEvent event) {
        for (BorrowSucceededListener listener : listeners) {
            listener.onBorrowSucceeded(event);
        }
    }
}
