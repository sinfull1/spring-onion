package com.example.onion.infrastructure.common;

import java.util.UUID;

public interface BaseEvent {
    UUID getId();
    String getType();
}