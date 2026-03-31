package com.example.onion.application.common;

public interface GenericExternalClient<Req, Res> {
    Res call(Req request);
}