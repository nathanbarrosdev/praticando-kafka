package io.github.nathanbarrosdev.loja.pedidos.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record CriarPedidoRequest(
        @NotBlank String clienteId,
        @NotEmpty List<@Valid Item> itens)
{
    public record Item(
            @NotBlank String produtoId,
            @Positive int quantidade,
            @NotNull @Positive BigDecimal precoUnitario
    ){}
}
