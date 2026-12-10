package com.pruebatecnica.franchiseapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pruebatecnica.franchiseapi.domain.exception.BranchNotFoundException;
import com.pruebatecnica.franchiseapi.domain.exception.InvalidStockException;
import com.pruebatecnica.franchiseapi.domain.model.Branch;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class AddProductServiceTest {

	@Mock
	private FranchiseStore store;

	@InjectMocks
	private AddProductService service;

	@Test
	void addsAProduct() {
		Franchise franchise = Franchise.create("Norte").addBranch(Branch.create("Centro"));
		String branchId = franchise.branches().getFirst().id();
		when(store.findById(franchise.id())).thenReturn(Mono.just(franchise));
		when(store.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		StepVerifier.create(service.execute(franchise.id(), branchId, "Cafe", 4))
				.assertNext(product -> {
					assertEquals("Cafe", product.name());
					assertEquals(4, product.stock());
				})
				.verifyComplete();
	}

	@Test
	void missingBranchFails() {
		Franchise franchise = Franchise.create("Norte");
		when(store.findById(franchise.id())).thenReturn(Mono.just(franchise));

		StepVerifier.create(service.execute(franchise.id(), "missing", "Cafe", 1))
				.expectError(BranchNotFoundException.class)
				.verify();
	}

	@Test
	void negativeStockFails() {
		Franchise franchise = Franchise.create("Norte").addBranch(Branch.create("Centro"));
		String branchId = franchise.branches().getFirst().id();

		assertThrows(InvalidStockException.class, () -> service.execute(franchise.id(), branchId, "Cafe", -1));
	}

}
