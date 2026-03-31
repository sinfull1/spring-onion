package com.example.onion.infrastructure.module.external;

import com.example.onion.infrastructure.common.GenericRestClient;
import org.springframework.stereotype.Component;

@Component
public class AdditionExternalClient extends GenericRestClient<AdditionExternalRequest, AdditionExternalResponse> {
}