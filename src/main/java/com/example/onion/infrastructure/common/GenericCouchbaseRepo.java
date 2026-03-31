package com.example.onion.infrastructure.common;

import com.example.onion.application.common.GenericRepo;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;


public class GenericCouchbaseRepo<T extends BaseDocument> implements GenericRepo<T> {

    @Override
    public T save(T document) {
        return null;
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.empty();
    }

    @Override
    public Collection<T> findAll() {
        return List.of();
    }
}
