package com.pruebatecnica.franchiseapi.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.pruebatecnica.franchiseapi.domain.exception.BranchNotFoundException;
import com.pruebatecnica.franchiseapi.domain.exception.InvalidNameException;
import com.pruebatecnica.franchiseapi.domain.exception.InvalidStockException;
import com.pruebatecnica.franchiseapi.domain.exception.ProductNotFoundException;

class FranchiseTest {

	@Test
	void createTrimsTheNameAndStartsWithoutBranches() {
		Franchise franchise = Franchise.create("  Norte  ");

		assertEquals("Norte", franchise.name());
		assertTrue(franchise.branches().isEmpty());
		assertTrue(franchise.id() != null && !franchise.id().isBlank());
	}

	@Test
	void rejectsBlankAndTooLongNames() {
		assertThrows(InvalidNameException.class, () -> Franchise.create("   "));
		assertThrows(InvalidNameException.class, () -> Franchise.create(null));
		assertThrows(InvalidNameException.class, () -> Franchise.create("n".repeat(101)));
		assertEquals(100, Franchise.create("n".repeat(100)).name().length());
	}

	@Test
	void rejectsNegativeStock() {
		Franchise franchise = franchiseWithBranch();
		String branchId = franchise.branches().getFirst().id();

		assertThrows(InvalidStockException.class, () -> franchise.addProduct(branchId, Product.create("Cafe", -1)));
	}

	@Test
	void addsRenamesAndRemovesProducts() {
		Franchise franchise = franchiseWithBranch();
		String branchId = franchise.branches().getFirst().id();
		Product product = Product.create("  Cafe  ", 4);

		Franchise withProduct = franchise.addProduct(branchId, product);
		assertEquals("Cafe", withProduct.findProduct(branchId, product.id()).name());
		assertEquals(4, withProduct.findProduct(branchId, product.id()).stock());

		Franchise renamed = withProduct.rename("Centro").renameBranch(branchId, "Sur").renameProduct(branchId, product.id(), "Te");
		assertEquals("Centro", renamed.name());
		assertEquals("Sur", renamed.findBranch(branchId).name());
		assertEquals("Te", renamed.findProduct(branchId, product.id()).name());

		Franchise restocked = renamed.updateStock(branchId, product.id(), 0);
		assertEquals(0, restocked.findProduct(branchId, product.id()).stock());

		Franchise removed = restocked.removeProduct(branchId, product.id());
		assertTrue(removed.findBranch(branchId).products().isEmpty());
	}

	@Test
	void missingBranchOrProductFails() {
		Franchise franchise = franchiseWithBranch();
		String branchId = franchise.branches().getFirst().id();

		assertThrows(BranchNotFoundException.class, () -> franchise.renameBranch("missing", "Otra"));
		assertThrows(ProductNotFoundException.class, () -> franchise.removeProduct(branchId, "missing"));
	}

	@Test
	void topStockReturnsOneProductPerBranchAndSkipsEmptyBranches() {
		Branch empty = Branch.create("Norte");
		Branch center = Branch.create("Centro");
		Product arepa = new Product("p-arepa", "Arepa", 40);
		Product pizza = new Product("p-pizza", "Pizza", 40);
		Product soda = new Product("p-soda", "Gaseosa", 5);
		center = center.addProduct(pizza).addProduct(arepa);
		Branch south = Branch.create("Sur").addProduct(soda);

		Franchise franchise = Franchise.create("Andina").addBranch(center).addBranch(empty).addBranch(south);

		var top = franchise.topStockProducts();

		assertEquals(2, top.size());
		assertEquals("Arepa", top.get(0).productName());
		assertEquals("Centro", top.get(0).branchName());
		assertEquals(40, top.get(0).stock());
		assertEquals("Gaseosa", top.get(1).productName());
		assertEquals("Sur", top.get(1).branchName());
	}

	@Test
	void topStockBreaksRemainingTiesByProductId() {
		Branch branch = Branch.create("Centro")
				.addProduct(new Product("p2", "Cafe", 7))
				.addProduct(new Product("p1", "Cafe", 7));
		Franchise franchise = Franchise.create("Andina").addBranch(branch);

		assertEquals("p1", franchise.topStockProducts().getFirst().productId());
	}

	private static Franchise franchiseWithBranch() {
		return Franchise.create("Andina").addBranch(Branch.create("Centro"));
	}

}
