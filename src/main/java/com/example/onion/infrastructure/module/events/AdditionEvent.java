package com.example.onion.infrastructure.module.events;

import com.example.onion.infrastructure.common.BaseEvent;
import lombok.Getter;

import java.util.UUID;

@Getter
public class AdditionEvent implements BaseEvent {

    private final UUID id;
    private final String type = "ADDITION_COMPLETED";
    private final String feature1;
    private final String feature2;
    private final String result;

    public AdditionEvent(UUID id, String feature1, String feature2, String result) {
        this.id = id;
        this.feature1 = feature1;
        this.feature2 = feature2;
        this.result = result;
    }
}