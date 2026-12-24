package io.github.nathanbarrosdev.loja.pedidos.pedido;

import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PedidoRepository {

    private final Map<UUID, Pedido> pedidos = new ConcurrentHashMap<>();

    public void salvar(Pedido pedido){
        pedidos.put(pedido.id(), pedido);
    }

    public Optional<Pedido> buscarPorId(UUID id) {
        return Optional.ofNullable(pedidos.get(id));
    }
}
