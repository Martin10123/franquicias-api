package com.pruebatecnica.franchiseapi.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pruebatecnica.franchiseapi.service.AddProductService;
import com.pruebatecnica.franchiseapi.service.DeleteProductService;
import com.pruebatecnica.franchiseapi.service.RenameProductService;
import com.pruebatecnica.franchiseapi.service.UpdateProductStockService;
import com.pruebatecnica.franchiseapi.web.dto.NameRequest;
import com.pruebatecnica.franchiseapi.web.dto.ProductRequest;
import com.pruebatecnica.franchiseapi.web.dto.ProductResponse;
import com.pruebatecnica.franchiseapi.web.dto.StockRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises/{franchiseId}/branches/{branchId}/products")
@Tag(name = "Productos")
public class ProductController {

	private final AddProductService addProductService;
	private final DeleteProductService deleteProductService;
	private final UpdateProductStockService updateProductStockService;
	private final RenameProductService renameProductService;

	public ProductController(
			AddProductService addProductService,
			DeleteProductService deleteProductService,
			UpdateProductStockService updateProductStockService,
			RenameProductService renameProductService) {
		this.addProductService = addProductService;
		this.deleteProductService = deleteProductService;
		this.updateProductStockService = updateProductStockService;
		this.renameProductService = renameProductService;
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

	@DeleteMapping("/{productId}")
	@Operation(summary = "Eliminar un producto de la sucursal")
	public Mono<ResponseEntity<Void>> delete(
			@PathVariable String franchiseId,
			@PathVariable String branchId,
			@PathVariable String productId) {
		return deleteProductService.execute(franchiseId, branchId, productId)
				.thenReturn(ResponseEntity.noContent().build());
	}

	@PatchMapping("/{productId}/stock")
	@Operation(summary = "Modificar el stock de un producto")
	public Mono<ResponseEntity<ProductResponse>> updateStock(
			@PathVariable String franchiseId,
			@PathVariable String branchId,
			@PathVariable String productId,
			@Valid @RequestBody StockRequest request) {
		return updateProductStockService.execute(franchiseId, branchId, productId, request.stock())
				.map(product -> ResponseEntity.ok(ProductResponse.from(product)));
	}

	@PatchMapping("/{productId}/name")
	@Operation(summary = "Cambiar el nombre del producto")
	public Mono<ResponseEntity<ProductResponse>> rename(
			@PathVariable String franchiseId,
			@PathVariable String branchId,
			@PathVariable String productId,
			@Valid @RequestBody NameRequest request) {
		return renameProductService.execute(franchiseId, branchId, productId, request.name())
				.map(product -> ResponseEntity.ok(ProductResponse.from(product)));
	}

}
