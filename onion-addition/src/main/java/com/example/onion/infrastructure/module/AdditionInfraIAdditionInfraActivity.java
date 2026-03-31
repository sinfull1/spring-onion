package com.example.onion.infrastructure.module;

import com.example.onion.application.module.AdditionContext;
import com.example.onion.infrastructure.module.events.AdditionEventMapper;
import com.example.onion.infrastructure.module.events.AdditionEventPublisher;
import com.example.onion.application.module.IAdditionApplicationActivity;
import com.example.onion.infrastructure.module.ports.inbound.IAdditionInfraActivity;
import com.example.onion.infrastructure.module.repository.AdditionCouchbaseRepo;
import org.springframework.stereotype.Component;

@Component
public class AdditionInfraIAdditionInfraActivity implements IAdditionInfraActivity {

    private final AdditionCouchbaseRepo additionRepo;
    private final IAdditionApplicationActivity additionAppActivity;
    private final AdditionEventPublisher additionEventPublisher;

    public AdditionInfraIAdditionInfraActivity(AdditionCouchbaseRepo additionRepo,
                                               IAdditionApplicationActivity additionAppActivity,
                                               AdditionEventPublisher additionEventPublisher) {
        this.additionRepo = additionRepo;
        this.additionAppActivity = additionAppActivity;
        this.additionEventPublisher = additionEventPublisher;
    }

    @Override
    public AdditionDocument execute(AdditionDocument document) {
        AdditionContext context = AdditionInfraMapper.toContext(document);
        AdditionContext resultContext = additionAppActivity.execute(context);
        AdditionDocument resultDocument = AdditionInfraMapper.toDocument(resultContext);
        AdditionDocument savedDocument = additionRepo.save(resultDocument);
        additionEventPublisher.publish(AdditionEventMapper.toEvent(savedDocument));
        return savedDocument;
    }
}