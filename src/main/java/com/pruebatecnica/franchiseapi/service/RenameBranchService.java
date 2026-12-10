package com.pruebatecnica.franchiseapi.service;

import org.springframework.stereotype.Service;

import com.pruebatecnica.franchiseapi.domain.model.Branch;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;

@Service
public class RenameBranchService {

	private final FranchiseStore store;

	public RenameBranchService(FranchiseStore store) {
		this.store = store;
	}

	public Mono<Branch> execute(String franchiseId, String branchId, String name) {
		return StoredFranchise.load(store, franchiseId)
				.map(franchise -> franchise.renameBranch(branchId, name))
				.flatMap(store::save)
				.map(franchise -> franchise.findBranch(branchId));
	}

}
