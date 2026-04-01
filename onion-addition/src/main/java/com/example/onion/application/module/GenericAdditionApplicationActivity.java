package com.example.onion.application.module;

import com.example.onion.application.module.ports.outbound.IAdditionContextRepo;
import com.example.onion.application.module.ports.outbound.IAdditionEventPort;
import com.example.onion.domain.module.IAdditionDomainActivity;
import com.example.onion.domain.module.AdditionDomain;
import org.springframework.stereotype.Component;

@Component
public class GenericAdditionApplicationActivity implements IAdditionApplicationActivity {

    private final IAdditionDomainActivity additionDomainActivity;
    private final IAdditionContextRepo additionContextRepo;
    private final IAdditionEventPort additionEventPort;

    public GenericAdditionApplicationActivity(IAdditionDomainActivity additionDomainActivity,
                                              IAdditionContextRepo additionContextRepo,
                                              IAdditionEventPort additionEventPort) {
        this.additionDomainActivity = additionDomainActivity;
        this.additionContextRepo = additionContextRepo;
        this.additionEventPort = additionEventPort;
    }

    @Override
    public AdditionContext execute(AdditionContext additionContext) {
        AdditionDomain additionDomain = AdditionDomainMapper.toDomain(additionContext);
        String result = additionDomainActivity.execute(additionDomain);
        AdditionContext resultContext = AdditionDomainMapper.toContext(additionDomain);
        resultContext.setResult(result);
        AdditionContext savedContext = additionContextRepo.save(resultContext);
        additionEventPort.publish(savedContext);
        return savedContext;
    }
}