package com.pruebatecnica.franchiseapi.service;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.domain.model.Product;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class RenameProductService {

	private final FranchiseStore store;

	public RenameProductService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<Product> execute(String franchiseId, String branchId, String productId, String name) {
		return StoredFranchise.load(store, franchiseId)
				.map(franchise -> franchise.renameProduct(branchId, productId, name))
				.flatMap(store::save)
				.map(franchise -> franchise.findProduct(branchId, productId));
	}

}
