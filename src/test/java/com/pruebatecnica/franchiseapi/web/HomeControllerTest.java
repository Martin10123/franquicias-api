package com.pruebatecnica.franchiseapi.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@WebFluxTest(controllers = HomeController.class)
class HomeControllerTest {

	@Autowired
	private WebTestClient client;

	@Test
	void opensTheApiDocumentation() {
		client.get().uri("/")
				.exchange()
				.expectStatus().isFound()
				.expectHeader().location("/swagger-ui.html");
	}

}
