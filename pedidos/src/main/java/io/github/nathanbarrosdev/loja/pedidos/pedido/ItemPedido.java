package io.github.nathanbarrosdev.loja.pedidos.pedido;

import java.math.BigDecimal;

public record ItemPedido(
        String produtoId,
        int quantidade,
        BigDecimal precoUnitario
) {
    public BigDecimal subTotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
