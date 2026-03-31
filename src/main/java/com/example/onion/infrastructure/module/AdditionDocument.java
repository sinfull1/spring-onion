package com.example.onion.infrastructure.module;

import com.example.onion.infrastructure.common.BaseDocument;
import lombok.Getter;

import java.util.UUID;

@Getter
public class AdditionDocument implements BaseDocument {

    UUID documentId;
    String feature1;
    String feature2;
    String result;

    public AdditionDocument(UUID documentId, String feature1, String feature2, String result) {
        this.documentId = documentId;
        this.feature1 = feature1;
        this.feature2 = feature2;
        this.result = result;
    }
}