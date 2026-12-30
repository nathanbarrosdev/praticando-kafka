package io.github.nathanbarrosdev.loja.notificacao.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.kafka")
public record AppKafkaProperties(
        String topicoPedidosCriados,
        String topicoDlt,
        int particoesDlt,
        int replicas
) {
}
