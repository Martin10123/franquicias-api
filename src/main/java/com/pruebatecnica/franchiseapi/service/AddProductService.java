package com.pruebatecnica.franchiseapi.service;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.domain.model.Product;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class AddProductService {

	private final FranchiseStore store;

	public AddProductService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<Product> execute(String franchiseId, String branchId, String name, int stock) {
		Product product = Product.create(name, stock);
		return StoredFranchise.load(store, franchiseId)
				.map(franchise -> franchise.addProduct(branchId, product))
				.flatMap(store::save)
				.thenReturn(product);
	}

}
