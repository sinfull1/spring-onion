package com.example.onion.domain.module;


import com.example.onion.domain.common.BaseEntity;
import lombok.Getter;

import java.util.UUID;

@Getter

public class AdditionDomain implements BaseEntity {

    UUID id;
    String feature1;
    String feature2;

    public AdditionDomain(UUID id, String feature1, String feature2) {
        this.id = id;
        this.feature1 = feature1;
        this.feature2 = feature2;
    }

    public AdditionDomain(String feature1, String feature2) {
        this(UUID.randomUUID(), feature1, feature2);
    }


}
