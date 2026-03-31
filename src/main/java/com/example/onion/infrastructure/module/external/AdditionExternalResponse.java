package com.example.onion.infrastructure.module.external;

import lombok.Getter;

@Getter
public class AdditionExternalResponse {

    private final String result;

    public AdditionExternalResponse(String result) {
        this.result = result;
    }
}