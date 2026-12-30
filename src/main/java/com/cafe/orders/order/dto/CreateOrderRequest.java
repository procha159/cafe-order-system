package com.cafe.orders.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
		@NotBlank @Size(max = 100) String customerName,
		@NotBlank @Size(max = 100) String item,
		@Min(1) @Max(20) int quantity) {
}
