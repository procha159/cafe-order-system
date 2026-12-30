package com.cafe.orders.order.dto;

import java.time.Instant;
import java.util.UUID;

import com.cafe.orders.order.Order;
import com.cafe.orders.order.OrderStatus;

public record OrderResponse(
		UUID id,
		String customerName,
		String item,
		int quantity,
		OrderStatus status,
		Instant createdAt) {

	public static OrderResponse from(Order order) {
		return new OrderResponse(order.getId(), order.getCustomerName(), order.getItem(), order.getQuantity(),
				order.getStatus(), order.getCreatedAt());
	}

}
