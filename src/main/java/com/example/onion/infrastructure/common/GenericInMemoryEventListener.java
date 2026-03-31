package com.example.onion.infrastructure.common;

import com.example.onion.application.common.GenericEventListener;

public abstract class GenericInMemoryEventListener<T extends BaseEvent> implements GenericEventListener<T> {

    protected GenericInMemoryEventListener(GenericInMemoryEventBus<T> eventBus) {
        eventBus.subscribe(this);
    }

    @Override
    public final void onEvent(T event) {
        handle(event);
    }

    protected abstract void handle(T event);
}