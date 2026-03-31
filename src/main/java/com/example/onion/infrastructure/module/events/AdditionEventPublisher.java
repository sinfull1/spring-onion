package com.example.onion.infrastructure.module.events;

import com.example.onion.infrastructure.common.GenericInMemoryEventBus;
import org.springframework.stereotype.Component;

@Component
public class AdditionEventPublisher extends GenericInMemoryEventBus<AdditionEvent> {
}