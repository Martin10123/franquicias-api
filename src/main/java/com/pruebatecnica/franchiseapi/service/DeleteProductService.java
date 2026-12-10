package com.pruebatecnica.franchiseapi.service;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class DeleteProductService {

	private final FranchiseStore store;

	public DeleteProductService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<Void> execute(String franchiseId, String branchId, String productId) {
		return StoredFranchise.load(store, franchiseId)
				.map(franchise -> franchise.removeProduct(branchId, productId))
				.flatMap(store::save)
				.then();
	}

}
