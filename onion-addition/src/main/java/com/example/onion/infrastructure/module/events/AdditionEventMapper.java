package com.example.onion.infrastructure.module.events;

import com.example.onion.application.module.AdditionContext;

public class AdditionEventMapper {

    public static AdditionEvent toEvent(AdditionContext context) {
        return new AdditionEvent(
                context.getEntityId(),
                context.getFeature1(),
                context.getFeature2(),
                context.getResult()
        );
    }
}