package com.pruebatecnica.franchiseapi.service;

import com.pruebatecnica.franchiseapi.domain.exception.FranchiseNotFoundException;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

final class StoredFranchise {

	private StoredFranchise() {
	}

	static Mono<Franchise> load(FranchiseStore store, String franchiseId) {
		return store.findById(franchiseId)
				.switchIfEmpty(Mono.error(new FranchiseNotFoundException(franchiseId)));
	}

}
