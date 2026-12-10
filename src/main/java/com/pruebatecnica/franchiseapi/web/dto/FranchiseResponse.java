package com.pruebatecnica.franchiseapi.web.dto;

import java.util.List;

import com.pruebatecnica.franchiseapi.domain.model.Franchise;

public record FranchiseResponse(String id, String name, List<BranchResponse> branches) {

	public static FranchiseResponse from(Franchise franchise) {
		List<BranchResponse> branches = franchise.branches().stream().map(BranchResponse::from).toList();
		return new FranchiseResponse(franchise.id(), franchise.name(), branches);
	}

}
