package com.example.onion.infrastructure.common;

public abstract class GenericCommandController<Req, Doc extends BaseDocument> {

    protected abstract Doc toDocument(Req request);

    protected abstract Doc executeActivity(Doc document);

    protected Doc handle(Req request) {
        Doc document = toDocument(request);
        return executeActivity(document);
    }
}