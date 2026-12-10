package com.pruebatecnica.franchiseapi.web;

import java.time.Instant;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;

import com.pruebatecnica.franchiseapi.domain.exception.BranchNotFoundException;
import com.pruebatecnica.franchiseapi.domain.exception.DuplicateFranchiseNameException;
import com.pruebatecnica.franchiseapi.domain.exception.FranchiseNotFoundException;
import com.pruebatecnica.franchiseapi.domain.exception.InvalidNameException;
import com.pruebatecnica.franchiseapi.domain.exception.InvalidStockException;
import com.pruebatecnica.franchiseapi.domain.exception.ProductNotFoundException;
import com.pruebatecnica.franchiseapi.web.dto.ErrorResponse;

import reactor.core.publisher.Mono;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler({ InvalidNameException.class, InvalidStockException.class })
	public Mono<ResponseEntity<ErrorResponse>> badRequest(RuntimeException exception, ServerWebExchange exchange) {
		return Mono.just(body(HttpStatus.BAD_REQUEST, exception.getMessage(), exchange));
	}

	@ExceptionHandler(WebExchangeBindException.class)
	public Mono<ResponseEntity<ErrorResponse>> validation(WebExchangeBindException exception, ServerWebExchange exchange) {
		String message = exception.getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.collect(Collectors.joining("; "));
		return Mono.just(body(HttpStatus.BAD_REQUEST, message, exchange));
	}

	@ExceptionHandler(ServerWebInputException.class)
	public Mono<ResponseEntity<ErrorResponse>> unreadable(ServerWebInputException exception, ServerWebExchange exchange) {
		return Mono.just(body(HttpStatus.BAD_REQUEST, "La solicitud no es válida", exchange));
	}

	@ExceptionHandler({
			FranchiseNotFoundException.class,
			BranchNotFoundException.class,
			ProductNotFoundException.class
	})
	public Mono<ResponseEntity<ErrorResponse>> notFound(RuntimeException exception, ServerWebExchange exchange) {
		return Mono.just(body(HttpStatus.NOT_FOUND, exception.getMessage(), exchange));
	}

	@ExceptionHandler(DuplicateFranchiseNameException.class)
	public Mono<ResponseEntity<ErrorResponse>> conflict(DuplicateFranchiseNameException exception, ServerWebExchange exchange) {
		return Mono.just(body(HttpStatus.CONFLICT, exception.getMessage(), exchange));
	}

	@ExceptionHandler(Exception.class)
	public Mono<ResponseEntity<ErrorResponse>> unexpected(Exception exception, ServerWebExchange exchange) {
		return Mono.just(body(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno", exchange));
	}

	private ResponseEntity<ErrorResponse> body(HttpStatus status, String message, ServerWebExchange exchange) {
		ErrorResponse response = new ErrorResponse(
				Instant.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				exchange.getRequest().getPath().value());
		return ResponseEntity.status(status).body(response);
	}

}
