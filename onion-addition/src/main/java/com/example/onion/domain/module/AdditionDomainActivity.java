package com.example.onion.domain.module;

import org.springframework.stereotype.Component;

@Component
public class AdditionDomainActivity implements IAdditionDomainActivity {

    @Override
    public String execute(AdditionDomain additionDomain) {
        return additionDomain.getFeature1() + additionDomain.getFeature2();
    }
}
