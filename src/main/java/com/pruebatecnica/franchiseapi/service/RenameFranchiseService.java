package com.pruebatecnica.franchiseapi.service;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.domain.exception.DuplicateFranchiseNameException;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class RenameFranchiseService {

	private final FranchiseStore store;

	public RenameFranchiseService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<Franchise> execute(String franchiseId, String name) {
		return StoredFranchise.load(store, franchiseId)
				.flatMap(franchise -> rename(franchise, name));
	}

	private Mono<Franchise> rename(Franchise franchise, String name) {
		Franchise renamed = franchise.rename(name);
		if (renamed.name().equals(franchise.name())) {
			return Mono.just(franchise);
		}
		return store.existsByName(renamed.name())
				.flatMap(exists -> exists
						? Mono.error(new DuplicateFranchiseNameException(renamed.name()))
						: store.save(renamed));
	}

}
