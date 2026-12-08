package ch.supsi.minigit.frontend.observer;

import ch.supsi.minigit.frontend.event.AbstractEvent;

import java.lang.reflect.Modifier;
import java.util.*;

public abstract class Observable implements IObservable {

    private final Map<Class<? extends AbstractEvent>, List<EventObserver<?>>> observers;

    public Observable() {
        this.observers = new HashMap<>();
    }

    public Map<Class<? extends AbstractEvent>, List<EventObserver<?>>> getObservers() {
        return observers;
    }

    public <E extends AbstractEvent> void addObserver(EventObserver<? super E> observer, Class<E> eventClass) {
        if (observer == null || eventClass == null) {
            return;
        }

        if (eventClass.isInterface() || Modifier.isAbstract(eventClass.getModifiers())) {
            throw new IllegalArgumentException("cannot subscribe to a non-concrete event type: " + eventClass.getName());
        }

        List<EventObserver<?>> _observers = this.observers.computeIfAbsent(eventClass, k -> new ArrayList<>());
        if (!_observers.contains(observer)) {
            _observers.add(observer);
        }
    }

    public <E extends AbstractEvent> void removeObserver(EventObserver<? super E> observer, Class<E> eventClass) {
        if (eventClass == null) {
            return;
        }

        List<EventObserver<?>> _observers = this.observers.get(eventClass);
        if (_observers != null && _observers.remove(observer) && _observers.isEmpty()) {
            this.observers.remove(eventClass);
        }
    }

    public <E extends AbstractEvent> void fireEvent(E event) {
        if (event == null) {
            return;
        }

        // the event is forwarded only if old and new values of an actual property differ
        // TODO: this can be, and should be, made more robust
//        if (event.getPropertyName() != null && Objects.equals(event.getOldValue(), event.getNewValue())) {
//            return;
//        }


        List<EventObserver<?>> registered = this.observers.get(event.getClass());
        if (registered != null) {
            for (EventObserver<?> observer : registered) {
                ((EventObserver<E>) observer).onEvent(event);
            }
        }
    }
}
