package com.pruebatecnica.franchiseapi.service;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class GetFranchiseService {

	private final FranchiseStore store;

	public GetFranchiseService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<Franchise> execute(String franchiseId) {
		return StoredFranchise.load(store, franchiseId);
	}

}
