package com.example.onion.domain.common;

public interface IActivity<C, R> {

    R execute(C context);

}
