package com.pruebatecnica.franchiseapi.persistence;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Repository;

import com.pruebatecnica.franchiseapi.domain.exception.DuplicateFranchiseNameException;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;

import reactor.core.publisher.Mono;

@Repository
public class FranchiseStore {

	private final FranchiseDocumentRepository repository;
	private final FranchiseMapper mapper;
	private final Mono<String> nameIndex;

	public FranchiseStore(
			FranchiseDocumentRepository repository,
			FranchiseMapper mapper,
			ReactiveMongoTemplate template) {
		this.repository = repository;
		this.mapper = mapper;
		this.nameIndex = template.indexOps(FranchiseDocument.class)
				.createIndex(new Index().on("name", Sort.Direction.ASC).unique())
				.cache();
	}

	public Mono<Franchise> save(Franchise franchise) {
		return nameIndex.then(repository.save(mapper.toDocument(franchise)))
				.map(mapper::toDomain)
				.onErrorMap(this::isDuplicateKey, error -> new DuplicateFranchiseNameException(franchise.name()));
	}

	public Mono<Franchise> findById(String id) {
		return repository.findById(id).map(mapper::toDomain);
	}

	public Mono<Boolean> existsByName(String name) {
		return repository.existsByName(name);
	}

	private boolean isDuplicateKey(Throwable error) {
		Throwable current = error;
		while (current != null) {
			if (current instanceof DuplicateKeyException) {
				return true;
			}
			current = current.getCause();
		}
		return false;
	}

}
