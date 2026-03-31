package com.example.onion.infrastructure.module.external;

import lombok.Getter;

@Getter
public class AdditionExternalRequest {

    private final String feature1;
    private final String feature2;

    public AdditionExternalRequest(String feature1, String feature2) {
        this.feature1 = feature1;
        this.feature2 = feature2;
    }
}