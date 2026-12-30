package io.github.nathanbarrosdev.loja.pedidos.pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Pedido(
        UUID id,
        String clienteId,
        List<ItemPedido> itens,
        BigDecimal valorTotal,
        Instant criadoEm
) {
}
