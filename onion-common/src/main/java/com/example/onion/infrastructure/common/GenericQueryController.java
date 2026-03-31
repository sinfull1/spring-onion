package com.example.onion.infrastructure.common;

import com.example.onion.application.common.GenericRepo;

import java.util.Collection;

public abstract class GenericQueryController<Doc extends BaseDocument> {

    protected abstract GenericRepo<Doc> getRepo();

    protected Collection<Doc> findAll() {
        return getRepo().findAll();
    }

    protected Doc findById(String id) {
        return getRepo().findById(id)
                .orElseThrow(() -> new RuntimeException(entityName() + " not found: " + id));
    }

    protected abstract String entityName();
}