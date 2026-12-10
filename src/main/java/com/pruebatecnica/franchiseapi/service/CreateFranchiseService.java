package com.pruebatecnica.franchiseapi.service;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.domain.exception.DuplicateFranchiseNameException;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class CreateFranchiseService {

	private final FranchiseStore store;

	public CreateFranchiseService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<Franchise> execute(String name) {
		Franchise franchise = Franchise.create(name);
		return store.existsByName(franchise.name())
				.flatMap(exists -> exists
						? Mono.error(new DuplicateFranchiseNameException(franchise.name()))
						: store.save(franchise));
	}

}
