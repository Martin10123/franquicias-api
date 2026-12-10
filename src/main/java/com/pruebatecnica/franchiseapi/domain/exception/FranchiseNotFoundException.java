package com.pruebatecnica.franchiseapi.domain.exception;

public class FranchiseNotFoundException extends DomainException {

	public FranchiseNotFoundException(String franchiseId) {
		super("Franquicia no encontrada: " + franchiseId);
	}

}
