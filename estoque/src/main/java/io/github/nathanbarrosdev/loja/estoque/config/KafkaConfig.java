package io.github.nathanbarrosdev.loja.estoque.config;

import io.github.nathanbarrosdev.loja.estoque.estoque.ProdutoNaoEncontradoException;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    // O Dead Letter Topic precisa de pelo menos tantas partições quanto o tópico original
    @Bean
    NewTopic topicoDlt(AppKafkaProperties props){
        return TopicBuilder
                .name(props.topicoDlt())
                .partitions(props.particoesDlt())
                .replicas(props.replicas())
                .build();
    }

    /**
     * O Spring Boot detecta este bean e o aplica automaticamente
     * a todos os @KafkaListener deste serviço.
     */
    @Bean
    DefaultErrorHandler kafkaErrorHandler(
            KafkaTemplate<Object, Object> kafkaTemplate,
            ProducerFactory<Object, Object> producerFactory,
            AppKafkaProperties props
    ) {

        // Template para mensagens que NEM CONSEGUIRAM ser lidas (JSON inválido):
        // elas são reenviadas para a DLT exatamente como chegaram (bytes crus).
        KafkaTemplate<Object, Object> bytesTemplate = new KafkaTemplate<>(
                producerFactory,
                Map.<String, Object>of(
                        ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                        ByteArraySerializer.class
                )
        );

        Map<Class<?>, KafkaOperations<?, ?>> templates = new LinkedHashMap<>();
        templates.put(byte[].class, bytesTemplate);  // mensagens malformadas
        templates.put(Object.class, kafkaTemplate);  // demais casos (JSON)

        // Para onde vão as mensagens que falharam de vez: DLT própria deste serviço,
        // mesma partição de origem.
        var recoverer = new DeadLetterPublishingRecoverer(
                templates,
                (
                        registro,
                        erro
                ) -> new TopicPartition(
                        props.topicoDlt(),
                        registro.partition()
                )
        );

        // Retentativas com backoff exponencial: espera 1s, 2s, 4s (3 retentativas)
        var backOff = new ExponentialBackOffWithMaxRetries(3);
        backOff.setInitialInterval(1_000L);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(10_000L);

        var errorHandler = new DefaultErrorHandler(recoverer, backOff);

        // Erros permanentes: vão direto para a DLT, sem retentativas inúteis.
        // (Erros de desserialização já são tratados como permanentes por padrão.)
        errorHandler.addNotRetryableExceptions(ProdutoNaoEncontradoException.class);

        return errorHandler;
    }
}

