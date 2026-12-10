package com.pruebatecnica.franchiseapi.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pruebatecnica.franchiseapi.service.AddProductService;
import com.pruebatecnica.franchiseapi.web.dto.ProductRequest;
import com.pruebatecnica.franchiseapi.web.dto.ProductResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises/{franchiseId}/branches/{branchId}/products")
@Tag(name = "Productos")
public class ProductController {

	private final AddProductService addProductService;

	public ProductController(AddProductService addProductService) {
		this.addProductService = addProductService;
	}

	@PostMapping
	@Operation(summary = "Agregar un producto a la sucursal")
	public Mono<ResponseEntity<ProductResponse>> add(
			@PathVariable String franchiseId,
			@PathVariable String branchId,
			@Valid @RequestBody ProductRequest request) {
		return addProductService.execute(franchiseId, branchId, request.name(), request.stock())
				.map(product -> ResponseEntity.status(HttpStatus.CREATED).body(ProductResponse.from(product)));
	}

}
