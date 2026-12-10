package com.pruebatecnica.franchiseapi.domain.exception;

public class BranchNotFoundException extends DomainException {

	public BranchNotFoundException(String branchId) {
		super("Sucursal no encontrada: " + branchId);
	}

}
