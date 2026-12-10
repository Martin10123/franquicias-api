package com.pruebatecnica.franchiseapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
class RenameFranchiseServiceTest {

	@Mock
	private FranchiseStore store;

	@InjectMocks
	private RenameFranchiseService service;

	@Test
	void renamesWhenTheNameIsFree() {
		Franchise franchise = Franchise.create("Norte");
		when(store.findById(franchise.id())).thenReturn(Mono.just(franchise));
		when(store.existsByName("Sur")).thenReturn(Mono.just(false));
		when(store.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		StepVerifier.create(service.execute(franchise.id(), "Sur"))
				.assertNext(renamed -> assertEquals("Sur", renamed.name()))
				.verifyComplete();
	}

	@Test
	void keepsTheSameNameWithoutWriting() {
		Franchise franchise = Franchise.create("Norte");
		when(store.findById(franchise.id())).thenReturn(Mono.just(franchise));

		StepVerifier.create(service.execute(franchise.id(), "Norte"))
				.assertNext(renamed -> assertEquals("Norte", renamed.name()))
				.verifyComplete();

		verify(store, never()).save(any());
	}

	@Test
	void rejectsANameTakenByAnotherFranchise() {
		Franchise franchise = Franchise.create("Norte");
		when(store.findById(franchise.id())).thenReturn(Mono.just(franchise));
		when(store.existsByName("Sur")).thenReturn(Mono.just(true));

		StepVerifier.create(service.execute(franchise.id(), "Sur"))
				.expectError(DuplicateFranchiseNameException.class)
				.verify();
	}

}
