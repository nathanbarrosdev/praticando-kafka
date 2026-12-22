package io.github.nathanbarrosdev.loja.estoque;

import org.springframework.boot.SpringApplication;

public class TestEstoqueApplication {

	public static void main(String[] args) {
		SpringApplication.from(EstoqueApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
