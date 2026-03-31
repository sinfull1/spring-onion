package com.example.onion.application.common;

public interface GenericEventPublisher<T> {
    void publish(T event);
}