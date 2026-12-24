package io.github.nathanbarrosdev.loja.pedidos.api;

import io.github.nathanbarrosdev.loja.pedidos.pedido.Pedido;
import io.github.nathanbarrosdev.loja.pedidos.pedido.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<Pedido> criar(@Valid @RequestBody CriarPedidoRequest request){
        var pedido = pedidoService.criar(request);
        return ResponseEntity
                .created(URI.create("/pedidos/" + pedido.id()))
                .body(pedido);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscar(@PathVariable UUID id) {
        return pedidoService.buscar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
