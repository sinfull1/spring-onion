package com.example.onion.application.module;

import com.example.onion.domain.module.IAdditionDomainActivity;
import com.example.onion.domain.module.AdditionDomain;
import org.springframework.stereotype.Component;

@Component
public class GenericAdditionApplicationActivity implements IAdditionApplicationActivity {

    final IAdditionDomainActivity additionDomainActivity;

    public GenericAdditionApplicationActivity(IAdditionDomainActivity additionDomainActivity) {
        this.additionDomainActivity = additionDomainActivity;
    }

    @Override
    public AdditionContext execute(AdditionContext additionContext) {
        AdditionDomain additionDomain = AdditionDomainMapper.toDomain(additionContext);
        String result = additionDomainActivity.execute(additionDomain);
        AdditionContext resultContext = AdditionDomainMapper.toContext(additionDomain);
        resultContext.setResult(result);
        return resultContext;
    }
}