package io.github.nathanbarrosdev.loja.estoque.listener;

import io.github.nathanbarrosdev.loja.estoque.estoque.EstoqueService;
import io.github.nathanbarrosdev.loja.estoque.evento.PedidoCriadoEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Component
public class PedidoCriadoListener {

    private static final Logger log = LoggerFactory.getLogger(PedidoCriadoListener.class);

    private final EstoqueService estoqueService;

    public PedidoCriadoListener(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @KafkaListener(topics = "${app.kafka.topico-pedidos-criados}")
    public void onPedidoCriado(ConsumerRecord<String, PedidoCriadoEvent> registro) {
        log.info("Pedido={} | Partição={} | offset={}",
                registro.key(), registro.partition(), registro.offset()
        );

        estoqueService.reservar(registro.value());
    }
}
