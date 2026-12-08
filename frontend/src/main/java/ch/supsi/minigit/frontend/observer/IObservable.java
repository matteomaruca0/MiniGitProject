package ch.supsi.minigit.frontend.observer;

import ch.supsi.minigit.frontend.event.AbstractEvent;

public interface IObservable {
    <E extends AbstractEvent> void addObserver(EventObserver<? super E> observer, Class<E> eventClass);
    <E extends AbstractEvent> void removeObserver(EventObserver<? super E> observer, Class<E> eventClass);
    <E extends AbstractEvent> void fireEvent(E event);
}
