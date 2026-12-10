package com.pruebatecnica.franchiseapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pruebatecnica.franchiseapi.domain.exception.DuplicateFranchiseNameException;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.persistence.FranchiseStore;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class CreateFranchiseServiceTest {

	@Mock
	private FranchiseStore store;

	@InjectMocks
	private CreateFranchiseService service;

	@Test
	void savesATrimmedFranchise() {
		when(store.existsByName("Norte")).thenReturn(Mono.just(false));
		when(store.save(any(Franchise.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		StepVerifier.create(service.execute("  Norte  "))
				.assertNext(franchise -> assertEquals("Norte", franchise.name()))
				.verifyComplete();
	}

	@Test
	void rejectsADuplicateName() {
		when(store.existsByName("Norte")).thenReturn(Mono.just(true));

		StepVerifier.create(service.execute("Norte"))
				.expectError(DuplicateFranchiseNameException.class)
				.verify();
	}

}
