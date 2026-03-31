package com.example.onion.application.module;

import com.example.onion.domain.module.AdditionDomain;

public class AdditionDomainMapper {

    public static AdditionDomain toDomain(AdditionContext context) {
        if (context.getEntityId() != null) {
            return new AdditionDomain(context.getEntityId(), context.getFeature1(), context.getFeature2());
        }
        return new AdditionDomain(context.getFeature1(), context.getFeature2());
    }

    public static AdditionContext toContext(AdditionDomain domain) {
        return new AdditionContext(domain.getId(), domain.getFeature1(), domain.getFeature2());
    }
}