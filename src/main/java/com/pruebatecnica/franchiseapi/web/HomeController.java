package com.pruebatecnica.franchiseapi.web;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
public class HomeController {

	@GetMapping("/")
	public Mono<ResponseEntity<Void>> home() {
		return Mono.just(ResponseEntity.status(HttpStatus.FOUND)
				.location(URI.create("/swagger-ui.html"))
				.build());
	}

}
