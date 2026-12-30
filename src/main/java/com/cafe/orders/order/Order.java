package com.cafe.orders.order;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	private String customerName;

	private String item;

	private int quantity;

	@Enumerated(EnumType.STRING)
	private OrderStatus status;

	private Instant createdAt;

	protected Order() {
		// required by JPA
	}

	public Order(String customerName, String item, int quantity) {
		this.customerName = customerName;
		this.item = item;
		this.quantity = quantity;
		this.status = OrderStatus.PENDING;
		this.createdAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public String getCustomerName() {
		return customerName;
	}

	public String getItem() {
		return item;
	}

	public int getQuantity() {
		return quantity;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
