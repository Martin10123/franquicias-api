package com.pruebatecnica.franchiseapi.web.dto;

import com.pruebatecnica.franchiseapi.domain.model.Product;

public record ProductResponse(String id, String name, int stock) {

	public static ProductResponse from(Product product) {
		return new ProductResponse(product.id(), product.name(), product.stock());
	}

}
