package com.pruebatecnica.franchiseapi.domain.exception;

public class DuplicateFranchiseNameException extends DomainException {

	public DuplicateFranchiseNameException(String name) {
		super("Ya existe una franquicia con el nombre: " + name);
	}

}
