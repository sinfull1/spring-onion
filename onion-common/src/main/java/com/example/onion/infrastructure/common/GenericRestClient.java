package com.example.onion.infrastructure.common;

import com.example.onion.application.common.GenericExternalClient;

public class GenericRestClient<Req, Res> implements GenericExternalClient<Req, Res> {

    @Override
    public Res call(Req request) {
        return null;
    }
}