package com.cafe.orders.order;

import java.util.UUID;

import com.cafe.orders.order.dto.CreateOrderRequest;
import com.cafe.orders.order.dto.OrderResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

	private final OrderRepository orders;

	public OrderService(OrderRepository orders) {
		this.orders = orders;
	}

	public OrderResponse create(CreateOrderRequest request) {
		// TODO 1: build an Order from the request, save it with the repository,
		// and return OrderResponse.from(saved).
		throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "OrderService.create is not written yet");
	}

	public OrderResponse findById(UUID id) {
		// TODO 2: look the order up and return it as an OrderResponse.
		// If it doesn't exist, throw ResponseStatusException with HttpStatus.NOT_FOUND.
		throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "OrderService.findById is not written yet");
	}

}
