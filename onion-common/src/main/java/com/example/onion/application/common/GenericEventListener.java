package com.example.onion.application.common;

public interface GenericEventListener<T> {
    void onEvent(T event);
}