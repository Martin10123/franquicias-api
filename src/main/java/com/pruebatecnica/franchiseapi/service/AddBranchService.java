package com.pruebatecnica.franchiseapi.service;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.domain.model.Branch;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class AddBranchService {

	private final FranchiseStore store;

	public AddBranchService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<Branch> execute(String franchiseId, String name) {
		Branch branch = Branch.create(name);
		return StoredFranchise.load(store, franchiseId)
				.map(franchise -> franchise.addBranch(branch))
				.flatMap(store::save)
				.thenReturn(branch);
	}

}
