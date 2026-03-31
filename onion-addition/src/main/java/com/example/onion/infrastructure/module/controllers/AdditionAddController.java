package com.example.onion.infrastructure.module.controllers;

import com.example.onion.infrastructure.common.GenericCommandController;
import com.example.onion.infrastructure.module.AdditionDocument;
import com.example.onion.infrastructure.module.AdditionInfraMapper;
import com.example.onion.infrastructure.module.ports.inbound.IAdditionInfraActivity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/addition")
public class AdditionAddController extends GenericCommandController<AdditionRequest, AdditionDocument> {

    private final IAdditionInfraActivity additionActivity;

    public AdditionAddController(IAdditionInfraActivity additionActivity) {
        this.additionActivity = additionActivity;
    }

    @PostMapping
    public AdditionDocument add(@RequestBody AdditionRequest request) {
        return handle(request);
    }

    @Override
    protected AdditionDocument toDocument(AdditionRequest request) {
        return AdditionInfraMapper.fromRequest(request);
    }

    @Override
    protected AdditionDocument executeActivity(AdditionDocument document) {
        return additionActivity.execute(document);
    }
}