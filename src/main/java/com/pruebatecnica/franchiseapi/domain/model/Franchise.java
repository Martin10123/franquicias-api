package com.pruebatecnica.franchiseapi.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

import com.pruebatecnica.franchiseapi.domain.exception.BranchNotFoundException;

public record Franchise(String id, String name, List<Branch> branches) {

	public Franchise {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("El id de la franquicia es obligatorio");
		}
		name = Names.require(name);
		branches = branches == null ? List.of() : List.copyOf(branches);
	}

	public static Franchise create(String name) {
		return new Franchise(UUID.randomUUID().toString(), name, List.of());
	}

	public Franchise rename(String newName) {
		return new Franchise(id, newName, branches);
	}

	public Franchise addBranch(Branch branch) {
		List<Branch> updated = new ArrayList<>(branches);
		updated.add(branch);
		return new Franchise(id, name, updated);
	}

	public Franchise renameBranch(String branchId, String newName) {
		return updateBranch(branchId, branch -> branch.rename(newName));
	}

	public Franchise addProduct(String branchId, Product product) {
		return updateBranch(branchId, branch -> branch.addProduct(product));
	}

	public Franchise removeProduct(String branchId, String productId) {
		return updateBranch(branchId, branch -> branch.removeProduct(productId));
	}

	public Franchise updateStock(String branchId, String productId, int stock) {
		return updateBranch(branchId, branch -> branch.updateStock(productId, stock));
	}

	public Franchise renameProduct(String branchId, String productId, String newName) {
		return updateBranch(branchId, branch -> branch.renameProduct(productId, newName));
	}

	public Branch findBranch(String branchId) {
		return branches.stream()
				.filter(branch -> branch.id().equals(branchId))
				.findFirst()
				.orElseThrow(() -> new BranchNotFoundException(branchId));
	}

	public Product findProduct(String branchId, String productId) {
		return findBranch(branchId).findProduct(productId);
	}

	public List<TopStockProduct> topStockProducts() {
		return branches.stream()
				.map(Branch::topStockProduct)
				.flatMap(Optional::stream)
				.toList();
	}

	private Franchise updateBranch(String branchId, UnaryOperator<Branch> change) {
		boolean found = false;
		List<Branch> updated = new ArrayList<>();
		for (Branch branch : branches) {
			if (branch.id().equals(branchId)) {
				updated.add(change.apply(branch));
				found = true;
			}
			else {
				updated.add(branch);
			}
		}
		if (!found) {
			throw new BranchNotFoundException(branchId);
		}
		return new Franchise(id, name, updated);
	}

}
