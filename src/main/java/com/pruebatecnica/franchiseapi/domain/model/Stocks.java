package com.pruebatecnica.franchiseapi.domain.model;

import com.pruebatecnica.franchiseapi.domain.exception.InvalidStockException;

final class Stocks {

	private Stocks() {
	}

	static int require(int stock) {
		if (stock < 0) {
			throw new InvalidStockException("El stock debe ser mayor o igual a 0");
		}
		return stock;
	}

}
