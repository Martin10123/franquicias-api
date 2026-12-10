package com.pruebatecnica.franchiseapi.web;

import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.pruebatecnica.franchiseapi.domain.exception.FranchiseNotFoundException;
import com.pruebatecnica.franchiseapi.domain.model.Branch;
import com.pruebatecnica.franchiseapi.service.AddBranchService;

import reactor.core.publisher.Mono;

@WebFluxTest(controllers = BranchController.class)
@Import(GlobalExceptionHandler.class)
class BranchControllerTest {

	@Autowired
	private WebTestClient client;

	@MockitoBean
	private AddBranchService addBranchService;

	@Test
	void addsABranch() {
		Branch branch = Branch.create("Centro");
		when(addBranchService.execute("f1", "Centro")).thenReturn(Mono.just(branch));

		client.post().uri("/api/franchises/f1/branches")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"name\":\"Centro\"}")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo(branch.id())
				.jsonPath("$.name").isEqualTo("Centro");
	}

	@Test
	void missingFranchiseReturns404() {
		when(addBranchService.execute("missing", "Centro"))
				.thenReturn(Mono.error(new FranchiseNotFoundException("missing")));

		client.post().uri("/api/franchises/missing/branches")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"name\":\"Centro\"}")
				.exchange()
				.expectStatus().isNotFound()
				.expectBody()
				.jsonPath("$.status").isEqualTo(404);
	}

}
