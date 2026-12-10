package com.pruebatecnica.franchiseapi.web;

import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.pruebatecnica.franchiseapi.domain.exception.ProductNotFoundException;
import com.pruebatecnica.franchiseapi.domain.model.Product;
import com.pruebatecnica.franchiseapi.service.AddProductService;
import com.pruebatecnica.franchiseapi.service.DeleteProductService;
import com.pruebatecnica.franchiseapi.service.RenameProductService;
import com.pruebatecnica.franchiseapi.service.UpdateProductStockService;

import reactor.core.publisher.Mono;

@WebFluxTest(controllers = ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

	@Autowired
	private WebTestClient client;

	@MockitoBean
	private AddProductService addProductService;

	@MockitoBean
	private DeleteProductService deleteProductService;

	@MockitoBean
	private UpdateProductStockService updateProductStockService;

	@MockitoBean
	private RenameProductService renameProductService;

	@Test
	void addsAProduct() {
		Product product = Product.create("Cafe", 4);
		when(addProductService.execute("f1", "b1", "Cafe", 4)).thenReturn(Mono.just(product));

		client.post().uri("/api/franchises/f1/branches/b1/products")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"name\":\"Cafe\",\"stock\":4}")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.name").isEqualTo("Cafe")
				.jsonPath("$.stock").isEqualTo(4);
	}

	@Test
	void rejectsNegativeStock() {
		client.post().uri("/api/franchises/f1/branches/b1/products")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"name\":\"Cafe\",\"stock\":-1}")
				.exchange()
				.expectStatus().isBadRequest();
	}

	@Test
	void deletesAProduct() {
		when(deleteProductService.execute("f1", "b1", "p1")).thenReturn(Mono.empty());

		client.delete().uri("/api/franchises/f1/branches/b1/products/p1")
				.exchange()
				.expectStatus().isNoContent();
	}

	@Test
	void missingProductReturns404() {
		when(deleteProductService.execute("f1", "b1", "missing"))
				.thenReturn(Mono.error(new ProductNotFoundException("missing")));

		client.delete().uri("/api/franchises/f1/branches/b1/products/missing")
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void updatesStock() {
		Product product = Product.create("Cafe", 9);
		when(updateProductStockService.execute("f1", "b1", product.id(), 9)).thenReturn(Mono.just(product));

		client.patch().uri("/api/franchises/f1/branches/b1/products/" + product.id() + "/stock")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"stock\":9}")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.stock").isEqualTo(9);
	}

	@Test
	void renamesAProduct() {
		Product product = Product.create("Cafe", 4);
		when(renameProductService.execute("f1", "b1", product.id(), "Te")).thenReturn(Mono.just(product.rename("Te")));

		client.patch().uri("/api/franchises/f1/branches/b1/products/" + product.id() + "/name")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"name\":\"Te\"}")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.name").isEqualTo("Te");
	}

}
