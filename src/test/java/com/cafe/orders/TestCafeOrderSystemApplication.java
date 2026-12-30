package com.cafe.orders;

import org.springframework.boot.SpringApplication;

public class TestCafeOrderSystemApplication {

	public static void main(String[] args) {
		SpringApplication.from(CafeOrderSystemApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
