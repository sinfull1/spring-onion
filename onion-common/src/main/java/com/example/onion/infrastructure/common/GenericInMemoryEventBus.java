package com.example.onion.infrastructure.common;

import com.example.onion.application.common.GenericEventListener;
import com.example.onion.application.common.GenericEventPublisher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GenericInMemoryEventBus<T extends BaseEvent> implements GenericEventPublisher<T> {

    private final List<GenericEventListener<T>> listeners = new ArrayList<>();
    private final List<T> publishedEvents = new ArrayList<>();

    public void subscribe(GenericEventListener<T> listener) {
        listeners.add(listener);
    }

    public List<T> getPublishedEvents() {
        return Collections.unmodifiableList(publishedEvents);
    }

    @Override
    public void publish(T event) {
        publishedEvents.add(event);
        listeners.forEach(l -> l.onEvent(event));
    }
}