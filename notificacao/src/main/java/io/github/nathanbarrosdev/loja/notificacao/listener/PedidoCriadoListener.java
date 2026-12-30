package io.github.nathanbarrosdev.loja.notificacao.listener;

import io.github.nathanbarrosdev.loja.notificacao.evento.PedidoCriadoEvent;
import io.github.nathanbarrosdev.loja.notificacao.notificacao.NotificacaoService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PedidoCriadoListener {

    private static final Logger log = LoggerFactory.getLogger(PedidoCriadoListener.class);

    private final NotificacaoService notificacaoService;

    public PedidoCriadoListener(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @KafkaListener(topics = "${app.kafka.topico-pedidos-criados}")
    public void onPedidoCriado(ConsumerRecord<String, PedidoCriadoEvent> registro) {
        log.info("📥 Recebido pedido={} | partição={} offset={}",
                registro.key(), registro.partition(), registro.offset());

        notificacaoService.notificarPedidoRecebido(registro.value());
    }
}