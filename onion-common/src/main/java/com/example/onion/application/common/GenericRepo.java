package com.example.onion.application.common;

import java.util.Collection;
import java.util.Optional;

public interface GenericRepo<T> {

    T save(T document);

    Optional<T> findById(String id);

    Collection<T> findAll();
}