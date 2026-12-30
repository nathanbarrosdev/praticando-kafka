package io.github.nathanbarrosdev.loja.notificacao.notificacao;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import io.github.nathanbarrosdev.loja.notificacao.evento.PedidoCriadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoService {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoService.class);

    private final Set<UUID> eventosProcessados = ConcurrentHashMap.newKeySet();

    public void notificarPedidoRecebido(PedidoCriadoEvent evento) {
        if (eventosProcessados.contains(evento.eventoId())) {
            log.warn("🔁 Evento {} já notificado. Ignorando duplicata.", evento.eventoId());
            return;
        }

        // Aqui entraria a integração real com um serviço de e-mail/SMS/push
        log.info("📧 E-mail para {}: seu pedido {} no valor de R$ {} foi recebido!",
                evento.clienteId(), evento.pedidoId(), evento.valorTotal());

        eventosProcessados.add(evento.eventoId());
    }
}
