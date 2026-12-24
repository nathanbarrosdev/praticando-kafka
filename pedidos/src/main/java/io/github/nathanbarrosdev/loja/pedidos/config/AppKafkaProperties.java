package io.github.nathanbarrosdev.loja.pedidos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.kafka")
public record AppKafkaProperties(
        String topicoPedidosCriados,
        int particoes,
        int replicas,
        int minInsyncReplicas
) {
}
