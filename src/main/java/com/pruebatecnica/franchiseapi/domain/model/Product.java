package com.pruebatecnica.franchiseapi.domain.model;

public record Product(String id, String name, int stock) {

	public Product {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("El id del producto es obligatorio");
		}
		name = Names.require(name);
		stock = Stocks.require(stock);
	}

	public static Product create(String name, int stock) {
		return new Product(java.util.UUID.randomUUID().toString(), name, stock);
	}

	public Product rename(String newName) {
		return new Product(id, newName, stock);
	}

	public Product changeStock(int newStock) {
		return new Product(id, name, newStock);
	}

}
