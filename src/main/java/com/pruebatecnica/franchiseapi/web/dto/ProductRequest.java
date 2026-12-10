package com.pruebatecnica.franchiseapi.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductRequest(
		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 100, message = "El nombre admite como máximo 100 caracteres")
		String name,
		@NotNull(message = "El stock es obligatorio")
		@Min(value = 0, message = "El stock debe ser mayor o igual a 0")
		Integer stock) {
}
