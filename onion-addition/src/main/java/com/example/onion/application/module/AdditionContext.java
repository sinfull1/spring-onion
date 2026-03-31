package com.example.onion.application.module;

import com.example.onion.application.common.BaseContext;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class AdditionContext implements BaseContext {

    UUID entityId;
    String feature1;
    String feature2;
    String result;

    public AdditionContext(UUID entityId, String feature1, String feature2) {
        this.entityId = entityId;
        this.feature1 = feature1;
        this.feature2 = feature2;
    }
}