package io.github.nathanbarrosdev.loja.estoque.evento;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PedidoCriadoEvent(
        UUID eventoId,
        UUID pedidoId,
        String clienteId,
        List<Item> itens,
        BigDecimal valorTotal,
        Instant criadoEm
){
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(String produtoId, int quantidade, BigDecimal precoUnitario){}
}
