package com.example.onion.infrastructure.common;

public abstract class GenericCommandController<Req, T> {

    protected abstract T toInput(Req request);

    protected abstract T executeActivity(T input);

    protected T handle(Req request) {
        T input = toInput(request);
        return executeActivity(input);
    }
}