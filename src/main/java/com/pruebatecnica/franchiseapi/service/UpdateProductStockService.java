package com.pruebatecnica.franchiseapi.service;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.domain.model.Product;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class UpdateProductStockService {

	private final FranchiseStore store;

	public UpdateProductStockService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<Product> execute(String franchiseId, String branchId, String productId, int stock) {
		return StoredFranchise.load(store, franchiseId)
				.map(franchise -> franchise.updateStock(branchId, productId, stock))
				.flatMap(store::save)
				.map(franchise -> franchise.findProduct(branchId, productId));
	}

}
