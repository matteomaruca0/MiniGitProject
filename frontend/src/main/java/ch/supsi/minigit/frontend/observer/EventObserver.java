package ch.supsi.minigit.frontend.observer;

import ch.supsi.minigit.frontend.event.AbstractEvent;

@FunctionalInterface
public interface EventObserver<E extends AbstractEvent> {
    void onEvent(E event);
}
