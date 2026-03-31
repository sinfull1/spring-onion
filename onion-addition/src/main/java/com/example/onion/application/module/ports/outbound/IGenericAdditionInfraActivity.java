package com.example.onion.application.module.ports.outbound;

import com.example.onion.domain.common.IActivity;

public interface IGenericAdditionInfraActivity<C,R> extends IActivity<C,R> {

    R execute(C context);
}
