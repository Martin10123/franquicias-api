package com.pruebatecnica.franchiseapi.web.dto;

import com.pruebatecnica.franchiseapi.domain.model.TopStockProduct;

public record TopStockResponse(
		String branchId,
		String branchName,
		String productId,
		String productName,
		int stock) {

	public static TopStockResponse from(TopStockProduct product) {
		return new TopStockResponse(
				product.branchId(),
				product.branchName(),
				product.productId(),
				product.productName(),
				product.stock());
	}

}
