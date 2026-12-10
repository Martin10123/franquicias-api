package com.pruebatecnica.franchiseapi.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.domain.model.TopStockProduct;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class GetTopStockProductsService {

	private final FranchiseStore store;

	public GetTopStockProductsService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<List<TopStockProduct>> execute(String franchiseId) {
		return StoredFranchise.load(store, franchiseId)
				.map(franchise -> franchise.topStockProducts());
	}

}
