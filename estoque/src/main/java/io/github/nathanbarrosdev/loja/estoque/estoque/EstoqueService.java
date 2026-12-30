package io.github.nathanbarrosdev.loja.estoque.estoque;

import io.github.nathanbarrosdev.loja.estoque.evento.PedidoCriadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class EstoqueService {

    private static final Logger log = LoggerFactory.getLogger(EstoqueService.class);

    // Cliente "mágico" usado para simular uma falha temporária nos experimentos.
    private static final String CLIENTE_INSTAVEL = "cliente_instável";

    // Estoque inicial (em memória para manter o foco no Kafka)
    private final Map<String, Integer> estoque = new ConcurrentHashMap<>(Map.of(
       "TECLADO", 10,
       "MOUSE", 25,
       "MONITOR", 5
    ));

    // Registro de eventos já processados -> garante IDEMPOTÊNCIA
    private final Set<UUID> eventosProcessados = ConcurrentHashMap.newKeySet();

    // Contador de tentativas por evento (apenas para a simulação de falha)
    private final Map<UUID, AtomicInteger> tentativas = new ConcurrentHashMap<>();

    /**
     * synchronized: as 3 threads consumidoras (uma por partição) podem mexer no
     * mesmo produto ao mesmo tempo. Desde o Java 24, synchronized não "prende" mais
     * as virtual threads à thread da plataforma.
     */
    public synchronized void reservar(PedidoCriadoEvent evento) {
        // 1) Idempotência: já vi este evento? Então ignoro.
        if (eventosProcessados.contains(evento.eventoId())) {
            log.warn("Evento {} já processado. Ignorando duplicata.", evento.eventoId());
            return;
        }

        simularInstabilidadeSeNecessario(evento);

        // 2) Erro PERMANENTE: produto não existe (não adianta tentar de novo)
        evento.itens().forEach(item -> {
            if(!estoque.containsKey(item.produtoId())){
                throw new ProdutoNaoEncontradoException(item.produtoId());
            }
        });

        // 3) Regra de negócio: há estoque para todos os itens?
        boolean disponivel = evento.itens()
                .stream()
                .allMatch(item -> estoque.get(item.produtoId()) >= item.quantidade());

        if (disponivel) {
            evento.itens().forEach(item ->
                    estoque.merge(item.produtoId(), -item.quantidade(), Integer::sum));
            log.info("Estoque reservado para o pedido {}", evento.pedidoId());
        } else {
            // Estoque insuficiente é um RESULTADO de negócio, não um erro técnico.
            // Em um sistema real, publicaríamos um evento EstoqueRejeitado por exemplo
            log.warn("Estoque insuficiente para o pedido {}", evento.pedidoId());
        }

        // 4) Só marca como processado DEPOIS de concluir com sucesso.
        eventosProcessados.add(evento.eventoId());
        tentativas.remove(evento.eventoId());
    }

    private void simularInstabilidadeSeNecessario(PedidoCriadoEvent evento) {
        if(!CLIENTE_INSTAVEL.equalsIgnoreCase(evento.clienteId())) return;

        int tentativa = tentativas
                .computeIfAbsent(evento.eventoId(), _ -> new AtomicInteger())
                .incrementAndGet();

        if(tentativa < 3) {
            log.warn("Falha temporária simulada (tentativa {}) no pedido {}", tentativa, evento.pedidoId());
            throw new FalhaTemporariaException("Serviço de estoque instável (simulado)");
        }
    }

    public Map<String, Integer> listar() {
        return new TreeMap<>(estoque);
    }

    public int consultar(String produtoId) {
        return estoque.getOrDefault(produtoId, 0);
    }

}
