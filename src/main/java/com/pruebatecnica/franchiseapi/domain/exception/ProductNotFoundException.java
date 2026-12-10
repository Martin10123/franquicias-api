package com.pruebatecnica.franchiseapi.domain.exception;

public class ProductNotFoundException extends DomainException {

	public ProductNotFoundException(String productId) {
		super("Producto no encontrado: " + productId);
	}

}
