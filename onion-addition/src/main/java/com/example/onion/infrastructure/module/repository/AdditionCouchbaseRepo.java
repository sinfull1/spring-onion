package com.example.onion.infrastructure.module.repository;

import com.example.onion.infrastructure.common.GenericCouchbaseRepo;
import com.example.onion.infrastructure.module.AdditionDocument;
import org.springframework.stereotype.Repository;


@Repository
public class AdditionCouchbaseRepo extends GenericCouchbaseRepo<AdditionDocument> {

}
