package com.pruebatecnica.franchiseapi.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pruebatecnica.franchiseapi.service.CreateFranchiseService;
import com.pruebatecnica.franchiseapi.web.dto.FranchiseResponse;
import com.pruebatecnica.franchiseapi.web.dto.NameRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises")
@Tag(name = "Franquicias")
public class FranchiseController {

	private final CreateFranchiseService createFranchiseService;

	public FranchiseController(CreateFranchiseService createFranchiseService) {
		this.createFranchiseService = createFranchiseService;
	}

	@PostMapping
	@Operation(summary = "Crear una franquicia")
	public Mono<ResponseEntity<FranchiseResponse>> create(@Valid @RequestBody NameRequest request) {
		return createFranchiseService.execute(request.name())
				.map(franchise -> ResponseEntity.status(HttpStatus.CREATED).body(FranchiseResponse.from(franchise)));
	}

}
