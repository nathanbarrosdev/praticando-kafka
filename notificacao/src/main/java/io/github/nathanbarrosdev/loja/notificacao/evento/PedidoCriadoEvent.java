package io.github.nathanbarrosdev.loja.notificacao.evento;

import java.math.BigDecimal;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Tolerant Reader: lemos só o que interessa; os itens do pedido são ignorados.
@JsonIgnoreProperties(ignoreUnknown = true)
public record PedidoCriadoEvent(
        UUID eventoId,
        UUID pedidoId,
        String clienteId,
        BigDecimal valorTotal) {
}
