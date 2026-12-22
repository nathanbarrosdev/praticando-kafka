package io.github.nathanbarrosdev.loja.notificacao;

import org.springframework.boot.SpringApplication;

public class TestNotificacaoApplication {

	public static void main(String[] args) {
		SpringApplication.from(NotificacaoApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
