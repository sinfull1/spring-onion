package com.example.onion.infrastructure.module;

import com.example.onion.application.module.AdditionContext;
import com.example.onion.infrastructure.module.controllers.AdditionRequest;

public class AdditionInfraMapper {

    public static AdditionDocument fromRequest(AdditionRequest request) {
        return new AdditionDocument(null, request.feature1(), request.feature2(), null);
    }

    public static AdditionContext toContext(AdditionDocument document) {
        return new AdditionContext(document.getDocumentId(), document.getFeature1(), document.getFeature2());
    }

    public static AdditionDocument toDocument(AdditionContext context) {
        return new AdditionDocument(context.getEntityId(), context.getFeature1(), context.getFeature2(), context.getResult());
    }
}