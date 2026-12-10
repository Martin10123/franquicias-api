package com.pruebatecnica.franchiseapi.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pruebatecnica.franchiseapi.service.AddBranchService;
import com.pruebatecnica.franchiseapi.service.RenameBranchService;
import com.pruebatecnica.franchiseapi.web.dto.BranchResponse;
import com.pruebatecnica.franchiseapi.web.dto.NameRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises/{franchiseId}/branches")
@Tag(name = "Sucursales")
public class BranchController {

	private final AddBranchService addBranchService;
	private final RenameBranchService renameBranchService;

	public BranchController(AddBranchService addBranchService, RenameBranchService renameBranchService) {
		this.addBranchService = addBranchService;
		this.renameBranchService = renameBranchService;
	}

	@PostMapping
	@Operation(summary = "Agregar una sucursal a la franquicia")
	public Mono<ResponseEntity<BranchResponse>> add(
			@PathVariable String franchiseId,
			@Valid @RequestBody NameRequest request) {
		return addBranchService.execute(franchiseId, request.name())
				.map(branch -> ResponseEntity.status(HttpStatus.CREATED).body(BranchResponse.from(branch)));
	}

	@PatchMapping("/{branchId}/name")
	@Operation(summary = "Cambiar el nombre de la sucursal")
	public Mono<ResponseEntity<BranchResponse>> rename(
			@PathVariable String franchiseId,
			@PathVariable String branchId,
			@Valid @RequestBody NameRequest request) {
		return renameBranchService.execute(franchiseId, branchId, request.name())
				.map(branch -> ResponseEntity.ok(BranchResponse.from(branch)));
	}

}
