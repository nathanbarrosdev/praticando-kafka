package io.github.nathanbarrosdev.loja.pedidos.evento;

import io.github.nathanbarrosdev.loja.pedidos.pedido.Pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PedidoCriadoEvent(
        UUID eventoId,
        UUID pedidoId,
        String clienteId,
        List<Item> itens,
        BigDecimal valorTotal,
        Instant criadoEm
) {

    public record Item(String produtoId, int quantidade, BigDecimal precoUnitario){}

    public static PedidoCriadoEvent de(Pedido pedido){

        var itens = pedido.itens()
                .stream()
                .map(i -> new Item(i.produtoId(), i.quantidade(), i.precoUnitario()))
                .toList();

        return new PedidoCriadoEvent(
                UUID.randomUUID(),
                pedido.id(),
                pedido.clienteId(),
                itens,
                pedido.valorTotal(),
                pedido.criadoEm()
        );
    }

}
