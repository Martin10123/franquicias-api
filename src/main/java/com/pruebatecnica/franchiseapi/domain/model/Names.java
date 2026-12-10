package com.pruebatecnica.franchiseapi.domain.model;

import com.pruebatecnica.franchiseapi.domain.exception.InvalidNameException;

final class Names {

	static final int MAX_LENGTH = 100;

	private Names() {
	}

	static String require(String name) {
		if (name == null || name.isBlank()) {
			throw new InvalidNameException("El nombre es obligatorio");
		}
		String trimmed = name.trim();
		if (trimmed.length() > MAX_LENGTH) {
			throw new InvalidNameException("El nombre admite como máximo 100 caracteres");
		}
		return trimmed;
	}

}
