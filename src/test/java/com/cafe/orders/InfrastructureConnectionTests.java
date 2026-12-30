package com.cafe.orders;

import static org.assertj.core.api.Assertions.assertThat;

import com.cafe.orders.order.Order;
import com.cafe.orders.order.OrderRepository;
import com.cafe.orders.order.OrderStatus;
import org.junit.jupiter.api.Test;

import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Proves the app can really talk to Postgres and RabbitMQ, using throwaway containers. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class InfrastructureConnectionTests {

	@Autowired
	OrderRepository orders;

	@Autowired
	AmqpAdmin amqpAdmin;

	@Autowired
	RabbitTemplate rabbitTemplate;

	@Test
	void savesAndReadsAnOrderInPostgres() {
		Order saved = orders.save(new Order("Sam", "Flat white", 2));

		Order found = orders.findById(saved.getId()).orElseThrow();

		assertThat(found.getItem()).isEqualTo("Flat white");
		assertThat(found.getStatus()).isEqualTo(OrderStatus.PENDING);
	}

	@Test
	void sendsAndReceivesAMessageThroughRabbitMq() {
		Queue queue = new Queue("connection-test");
		amqpAdmin.declareQueue(queue);

		rabbitTemplate.convertAndSend(queue.getName(), "hello");

		assertThat(rabbitTemplate.receiveAndConvert(queue.getName(), 5000)).isEqualTo("hello");
	}

}
