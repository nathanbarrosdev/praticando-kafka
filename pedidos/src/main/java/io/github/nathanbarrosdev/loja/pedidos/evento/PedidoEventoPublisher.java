package io.github.nathanbarrosdev.loja.pedidos.evento;

import io.github.nathanbarrosdev.loja.pedidos.config.AppKafkaProperties;
import io.github.nathanbarrosdev.loja.pedidos.pedido.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class PedidoEventoPublisher {

    private static final Logger log = LoggerFactory.getLogger(PedidoEventoPublisher.class);

    private final KafkaTemplate<String, PedidoCriadoEvent> kafkaTemplate;
    private final String topico;

    public PedidoEventoPublisher(KafkaTemplate<String, PedidoCriadoEvent> kafkaTemplate, AppKafkaProperties props) {
        this.kafkaTemplate = kafkaTemplate;
        this.topico = props.topicoPedidosCriados();
    }

    public void publicarPedidoCriado(Pedido pedido) {
        var evento = PedidoCriadoEvent.de(pedido);
        var chave = pedido.id().toString(); // Mesma chave -> mesma partição -> Ordem Garantida

        try {

            // Send() é assíncrono. Aqui esperamos a confirmação do broker (acks=all)
            // para só responder "201 Created" quando o evento estiver gravado com segurança.
            // Com virtual threads, bloquear é barato.
            SendResult<String, PedidoCriadoEvent> resultado = kafkaTemplate
                    .send(topico, chave, evento)
                    .get(10, TimeUnit.SECONDS);

            var metadata = resultado.getRecordMetadata();

            log.info("Evento {} publicado | tópico={} partição={} offset={}",
                    evento.eventoId(), metadata.topic(), metadata.partition(), metadata.offset()
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PublicacaoEventoException("Publicação interrompida", e);
        } catch (KafkaException | ExecutionException | TimeoutException e) {
            throw new PublicacaoEventoException(
                    "Falha ao publicar evento do pedido " + pedido.id(), e
            );
        }
    }


}
