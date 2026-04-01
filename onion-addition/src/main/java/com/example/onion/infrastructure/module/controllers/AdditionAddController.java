package com.example.onion.infrastructure.module.controllers;

import com.example.onion.application.module.AdditionContext;
import com.example.onion.application.module.IAdditionApplicationActivity;
import com.example.onion.infrastructure.common.GenericCommandController;
import com.example.onion.infrastructure.module.AdditionInfraMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/addition")
public class AdditionAddController extends GenericCommandController<AdditionRequest, AdditionContext> {

    private final IAdditionApplicationActivity additionActivity;

    public AdditionAddController(IAdditionApplicationActivity additionActivity) {
        this.additionActivity = additionActivity;
    }

    @PostMapping
    public AdditionContext add(@RequestBody AdditionRequest request) {
        return handle(request);
    }

    @Override
    protected AdditionContext toInput(AdditionRequest request) {
        return AdditionInfraMapper.toContext(request);
    }

    @Override
    protected AdditionContext executeActivity(AdditionContext context) {
        return additionActivity.execute(context);
    }
}