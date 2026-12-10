package com.pruebatecnica.franchiseapi.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pruebatecnica.franchiseapi.service.CreateFranchiseService;
import com.pruebatecnica.franchiseapi.service.GetFranchiseService;
import com.pruebatecnica.franchiseapi.service.GetTopStockProductsService;
import com.pruebatecnica.franchiseapi.service.RenameFranchiseService;
import com.pruebatecnica.franchiseapi.web.dto.FranchiseResponse;
import com.pruebatecnica.franchiseapi.web.dto.NameRequest;
import com.pruebatecnica.franchiseapi.web.dto.TopStockResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises")
@Tag(name = "Franquicias")
public class FranchiseController {

	private final CreateFranchiseService createFranchiseService;
	private final GetFranchiseService getFranchiseService;
	private final GetTopStockProductsService getTopStockProductsService;
	private final RenameFranchiseService renameFranchiseService;

	public FranchiseController(
			CreateFranchiseService createFranchiseService,
			GetFranchiseService getFranchiseService,
			GetTopStockProductsService getTopStockProductsService,
			RenameFranchiseService renameFranchiseService) {
		this.createFranchiseService = createFranchiseService;
		this.getFranchiseService = getFranchiseService;
		this.getTopStockProductsService = getTopStockProductsService;
		this.renameFranchiseService = renameFranchiseService;
	}

	@PostMapping
	@Operation(summary = "Crear una franquicia")
	public Mono<ResponseEntity<FranchiseResponse>> create(@Valid @RequestBody NameRequest request) {
		return createFranchiseService.execute(request.name())
				.map(franchise -> ResponseEntity.status(HttpStatus.CREATED).body(FranchiseResponse.from(franchise)));
	}

	@GetMapping("/{franchiseId}")
	@Operation(summary = "Consultar una franquicia")
	public Mono<ResponseEntity<FranchiseResponse>> get(@PathVariable String franchiseId) {
		return getFranchiseService.execute(franchiseId)
				.map(franchise -> ResponseEntity.ok(FranchiseResponse.from(franchise)));
	}

	@GetMapping("/{franchiseId}/top-stock-products")
	@Operation(summary = "Producto con más stock por sucursal")
	public Mono<ResponseEntity<List<TopStockResponse>>> topStock(@PathVariable String franchiseId) {
		return getTopStockProductsService.execute(franchiseId)
				.map(products -> ResponseEntity.ok(products.stream().map(TopStockResponse::from).toList()));
	}

	@PatchMapping("/{franchiseId}/name")
	@Operation(summary = "Cambiar el nombre de la franquicia")
	public Mono<ResponseEntity<FranchiseResponse>> rename(
			@PathVariable String franchiseId,
			@Valid @RequestBody NameRequest request) {
		return renameFranchiseService.execute(franchiseId, request.name())
				.map(franchise -> ResponseEntity.ok(FranchiseResponse.from(franchise)));
	}

}
