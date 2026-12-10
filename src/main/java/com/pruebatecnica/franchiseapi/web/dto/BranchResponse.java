package com.pruebatecnica.franchiseapi.web.dto;

import java.util.List;

import com.pruebatecnica.franchiseapi.domain.model.Branch;

public record BranchResponse(String id, String name, List<ProductResponse> products) {

	public static BranchResponse from(Branch branch) {
		List<ProductResponse> products = branch.products().stream().map(ProductResponse::from).toList();
		return new BranchResponse(branch.id(), branch.name(), products);
	}

}
