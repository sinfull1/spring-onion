package com.example.onion.infrastructure.module.events;

import com.example.onion.infrastructure.module.AdditionDocument;

public class AdditionEventMapper {

    public static AdditionEvent toEvent(AdditionDocument document) {
        return new AdditionEvent(
                document.getDocumentId(),
                document.getFeature1(),
                document.getFeature2(),
                document.getResult()
        );
    }
}