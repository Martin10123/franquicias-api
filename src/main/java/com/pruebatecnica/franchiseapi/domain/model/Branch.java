package com.pruebatecnica.franchiseapi.domain.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.pruebatecnica.franchiseapi.domain.exception.ProductNotFoundException;

public record Branch(String id, String name, List<Product> products) {

	public Branch {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("El id de la sucursal es obligatorio");
		}
		name = Names.require(name);
		products = products == null ? List.of() : List.copyOf(products);
	}

	public static Branch create(String name) {
		return new Branch(UUID.randomUUID().toString(), name, List.of());
	}

	public Branch rename(String newName) {
		return new Branch(id, newName, products);
	}

	public Branch addProduct(Product product) {
		List<Product> updated = new ArrayList<>(products);
		updated.add(product);
		return new Branch(id, name, updated);
	}

	public Branch removeProduct(String productId) {
		findProduct(productId);
		List<Product> updated = products.stream()
				.filter(product -> !product.id().equals(productId))
				.toList();
		return new Branch(id, name, updated);
	}

	public Branch updateStock(String productId, int stock) {
		findProduct(productId);
		List<Product> updated = products.stream()
				.map(product -> product.id().equals(productId) ? product.changeStock(stock) : product)
				.toList();
		return new Branch(id, name, updated);
	}

	public Branch renameProduct(String productId, String newName) {
		findProduct(productId);
		List<Product> updated = products.stream()
				.map(product -> product.id().equals(productId) ? product.rename(newName) : product)
				.toList();
		return new Branch(id, name, updated);
	}

	public Product findProduct(String productId) {
		return products.stream()
				.filter(product -> product.id().equals(productId))
				.findFirst()
				.orElseThrow(() -> new ProductNotFoundException(productId));
	}

	public Optional<TopStockProduct> topStockProduct() {
		return products.stream()
				.min(Comparator.comparingInt(Product::stock).reversed()
						.thenComparing(Product::name)
						.thenComparing(Product::id))
				.map(product -> new TopStockProduct(id, name, product.id(), product.name(), product.stock()));
	}

}
