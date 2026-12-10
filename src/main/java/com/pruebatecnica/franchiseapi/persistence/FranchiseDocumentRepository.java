package com.pruebatecnica.franchiseapi.persistence;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import reactor.core.publisher.Mono;

public interface FranchiseDocumentRepository extends ReactiveMongoRepository<FranchiseDocument, String> {

	Mono<Boolean> existsByName(String name);

}
