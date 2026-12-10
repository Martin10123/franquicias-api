package com.pruebatecnica.franchiseapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pruebatecnica.franchiseapi.domain.exception.FranchiseNotFoundException;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class AddBranchServiceTest {

	@Mock
	private FranchiseStore store;

	@InjectMocks
	private AddBranchService service;

	@Test
	void addsABranch() {
		Franchise franchise = Franchise.create("Norte");
		when(store.findById(franchise.id())).thenReturn(Mono.just(franchise));
		when(store.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		StepVerifier.create(service.execute(franchise.id(), " Centro "))
				.assertNext(branch -> assertEquals("Centro", branch.name()))
				.verifyComplete();
	}

	@Test
	void missingFranchiseFails() {
		when(store.findById("missing")).thenReturn(Mono.empty());

		StepVerifier.create(service.execute("missing", "Centro"))
				.expectError(FranchiseNotFoundException.class)
				.verify();
	}

}
