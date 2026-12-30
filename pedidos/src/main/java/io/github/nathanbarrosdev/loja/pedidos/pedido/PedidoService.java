package io.github.nathanbarrosdev.loja.pedidos.pedido;

import io.github.nathanbarrosdev.loja.pedidos.api.CriarPedidoRequest;
import io.github.nathanbarrosdev.loja.pedidos.evento.PedidoEventoPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class PedidoService {

    private final PedidoRepository repository;
    private final PedidoEventoPublisher publisher;

    public PedidoService(PedidoRepository repository, PedidoEventoPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public Pedido criar(CriarPedidoRequest request) {
        var itens = request.itens()
                .stream()
                .map(i -> new ItemPedido(i.produtoId(), i.quantidade(), i.precoUnitario()))
                .toList();

        var valorTotal = itens
                .stream()
                .map(ItemPedido::subTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var pedido = new Pedido(UUID.randomUUID(), request.clienteId(), itens, valorTotal, Instant.now());

        repository.salvar(pedido);
        publisher.publicarPedidoCriado(pedido);
        return pedido;
    }

    public Optional<Pedido> buscar(UUID id){
        return repository.buscarPorId(id);
    }
}
