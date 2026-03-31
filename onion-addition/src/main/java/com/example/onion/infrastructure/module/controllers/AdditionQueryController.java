package com.example.onion.infrastructure.module.controllers;

import com.example.onion.application.common.GenericRepo;
import com.example.onion.infrastructure.common.GenericQueryController;
import com.example.onion.infrastructure.module.AdditionDocument;
import com.example.onion.infrastructure.module.repository.AdditionCouchbaseRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequestMapping("/addition")
public class AdditionQueryController extends GenericQueryController<AdditionDocument> {

    private final AdditionCouchbaseRepo additionRepo;

    public AdditionQueryController(AdditionCouchbaseRepo additionRepo) {
        this.additionRepo = additionRepo;
    }

    @Override
    protected GenericRepo<AdditionDocument> getRepo() {
        return additionRepo;
    }

    @Override
    protected String entityName() {
        return "Addition";
    }

    @GetMapping
    public Collection<AdditionDocument> getAll() {
        return findAll();
    }

    @GetMapping("/{id}")
    public AdditionDocument getById(@PathVariable String id) {
        return findById(id);
    }
}