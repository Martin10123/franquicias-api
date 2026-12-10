package com.pruebatecnica.franchiseapi.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pruebatecnica.franchiseapi.domain.exception.ProductNotFoundException;
import com.pruebatecnica.franchiseapi.domain.model.Branch;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.domain.model.Product;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class DeleteProductServiceTest {

	@Mock
	private FranchiseStore store;

	@InjectMocks
	private DeleteProductService service;

	@Test
	void deletesAProduct() {
		Product product = Product.create("Cafe", 2);
		Franchise franchise = Franchise.create("Norte").addBranch(Branch.create("Centro").addProduct(product));
		String branchId = franchise.branches().getFirst().id();
		when(store.findById(franchise.id())).thenReturn(Mono.just(franchise));
		when(store.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		StepVerifier.create(service.execute(franchise.id(), branchId, product.id()))
				.verifyComplete();
	}

	@Test
	void missingProductFails() {
		Franchise franchise = Franchise.create("Norte").addBranch(Branch.create("Centro"));
		String branchId = franchise.branches().getFirst().id();
		when(store.findById(franchise.id())).thenReturn(Mono.just(franchise));

		StepVerifier.create(service.execute(franchise.id(), branchId, "missing"))
				.expectError(ProductNotFoundException.class)
				.verify();
	}

}
