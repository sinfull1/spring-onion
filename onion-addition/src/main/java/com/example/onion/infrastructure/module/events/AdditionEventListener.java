package com.example.onion.infrastructure.module.events;

import com.example.onion.infrastructure.common.GenericInMemoryEventListener;
import org.springframework.stereotype.Component;

@Component
public class AdditionEventListener extends GenericInMemoryEventListener<AdditionEvent> {

    public AdditionEventListener(AdditionEventPublisher publisher) {
        super(publisher);
    }

    @Override
    protected void handle(AdditionEvent event) {
        // react to the event here
    }
}