package com.pruebatecnica.franchiseapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pruebatecnica.franchiseapi.domain.model.Branch;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.domain.model.Product;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GetTopStockProductsServiceTest {

	@Mock
	private FranchiseStore store;

	@InjectMocks
	private GetTopStockProductsService service;

	@Test
	void returnsOneProductPerBranchAndSkipsEmptyBranches() {
		Branch empty = Branch.create("Norte");
		Product low = new Product("p-low", "Te", 1);
		Product high = new Product("p-high", "Cafe", 9);
		Branch center = Branch.create("Centro").addProduct(low).addProduct(high);
		Franchise franchise = Franchise.create("Andina").addBranch(center).addBranch(empty);
		when(store.findById(franchise.id())).thenReturn(Mono.just(franchise));

		StepVerifier.create(service.execute(franchise.id()))
				.assertNext(products -> {
					assertEquals(1, products.size());
					assertEquals("Cafe", products.getFirst().productName());
					assertEquals("Centro", products.getFirst().branchName());
				})
				.verifyComplete();
	}

}
