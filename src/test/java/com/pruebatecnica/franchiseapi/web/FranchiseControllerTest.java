package com.pruebatecnica.franchiseapi.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.pruebatecnica.franchiseapi.domain.exception.DuplicateFranchiseNameException;
import com.pruebatecnica.franchiseapi.domain.exception.FranchiseNotFoundException;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.service.CreateFranchiseService;
import com.pruebatecnica.franchiseapi.domain.model.TopStockProduct;
import com.pruebatecnica.franchiseapi.service.GetFranchiseService;
import com.pruebatecnica.franchiseapi.service.GetTopStockProductsService;
import com.pruebatecnica.franchiseapi.service.RenameFranchiseService;

import reactor.core.publisher.Mono;

@WebFluxTest(controllers = FranchiseController.class)
@Import(GlobalExceptionHandler.class)
class FranchiseControllerTest {

	@Autowired
	private WebTestClient client;

	@MockitoBean
	private CreateFranchiseService createFranchiseService;

	@MockitoBean
	private GetFranchiseService getFranchiseService;

	@MockitoBean
	private GetTopStockProductsService getTopStockProductsService;

	@MockitoBean
	private RenameFranchiseService renameFranchiseService;

	@Test
	void createsAFranchise() {
		Franchise franchise = Franchise.create("Norte");
		when(createFranchiseService.execute("Norte")).thenReturn(Mono.just(franchise));

		client.post().uri("/api/franchises")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"name\":\"Norte\"}")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo(franchise.id())
				.jsonPath("$.name").isEqualTo("Norte")
				.jsonPath("$.branches").isEmpty();
	}

	@Test
	void rejectsABlankName() {
		client.post().uri("/api/franchises")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"name\":\"  \"}")
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.status").isEqualTo(400)
				.jsonPath("$.path").isEqualTo("/api/franchises")
				.jsonPath("$.message").value(containsString("obligatorio"));
	}

	@Test
	void rejectsADuplicateName() {
		when(createFranchiseService.execute("Norte"))
				.thenReturn(Mono.error(new DuplicateFranchiseNameException("Norte")));

		client.post().uri("/api/franchises")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"name\":\"Norte\"}")
				.exchange()
				.expectStatus().isEqualTo(409)
				.expectBody()
				.jsonPath("$.error").isEqualTo("Conflict");
	}

	@Test
	void getsAFranchise() {
		Franchise franchise = Franchise.create("Norte");
		when(getFranchiseService.execute(franchise.id())).thenReturn(Mono.just(franchise));

		client.get().uri("/api/franchises/" + franchise.id())
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.name").isEqualTo("Norte");
	}

	@Test
	void missingFranchiseReturns404() {
		when(getFranchiseService.execute("missing"))
				.thenReturn(Mono.error(new FranchiseNotFoundException("missing")));

		client.get().uri("/api/franchises/missing")
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void listsTheTopStockProductPerBranch() {
		TopStockProduct product = new TopStockProduct("b1", "Centro", "p1", "Cafe", 8);
		when(getTopStockProductsService.execute("f1")).thenReturn(Mono.just(List.of(product)));

		client.get().uri("/api/franchises/f1/top-stock-products")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].branchName").isEqualTo("Centro")
				.jsonPath("$[0].productName").isEqualTo("Cafe")
				.jsonPath("$[0].stock").isEqualTo(8);
	}

	@Test
	void renamesAFranchise() {
		Franchise franchise = Franchise.create("Norte");
		when(renameFranchiseService.execute(franchise.id(), "Sur")).thenReturn(Mono.just(franchise.rename("Sur")));

		client.patch().uri("/api/franchises/" + franchise.id() + "/name")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"name\":\"Sur\"}")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.name").isEqualTo("Sur");
	}

}
