# Loja Kafka

Projeto de estudo de **Spring Boot com Apache Kafka**, com foco em boas práticas de desenvolvimento. Ele simula o back-end de uma loja: ao receber um pedido, um serviço publica um evento no Kafka, e outros dois serviços reagem a esse evento de forma independente.

## Sumário

- [Visão geral](#visão-geral)
- [Como funciona](#como-funciona)
- [Boas práticas aplicadas](#boas-práticas-aplicadas)
- [Como rodar](#como-rodar)
- [Cenários para testar](#cenários-para-testar)
- [Testes automatizados](#testes-automatizados)
- [Limitações conhecidas](#limitações-conhecidas)

## Visão geral

| Serviço | Porta | Papel | Responsabilidade |
|---|---|---|---|
| `pedidos` | 8081 | Produtor | Recebe pedidos via API REST e publica o evento `PedidoCriado` |
| `estoque` | 8082 | Consumidor | Reserva os produtos do pedido |
| `notificacao` | 8083 | Consumidor | Simula o envio de um e-mail ao cliente (apenas log) |

**Tecnologias:** Java 25, Spring Boot 4.2, Spring for Apache Kafka, Apache Kafka 4.1 (modo KRaft, sem ZooKeeper), Kafka UI, Testcontainers, Maven e Docker Compose.

### Estrutura do repositório

```text
.
├── docker-compose.yml   # Kafka e Kafka UI
├── pedidos/             # API REST e produtor
├── estoque/             # consumidor
└── notificacao/         # consumidor
```

Cada serviço é um projeto Maven independente, com seu próprio Maven Wrapper (`mvnw`).

## Como funciona

```mermaid
flowchart LR
    C([Cliente]) -->|POST /pedidos| P[pedidos]
    P -->|PedidoCriado| T[[pedidos.criados.v1]]
    T -->|grupo estoque-service| E[estoque]
    T -->|grupo notificacao| N[notificacao]
    E -.->|falha definitiva| DE[[pedidos.criados.v1.estoque.dlt]]
    N -.->|falha definitiva| DN[[pedidos.criados.v1.notificacao.dlt]]
```

1. O cliente envia um `POST /pedidos`. O serviço valida os dados, calcula o valor total e salva o pedido em memória.
2. O `pedidos` publica o evento `PedidoCriado` e aguarda a confirmação do broker antes de responder `201 Created`.
3. `estoque` e `notificacao` recebem cada um a sua cópia do evento, pois usam **grupos de consumidores diferentes**.
4. Se o processamento falhar, o consumidor tenta novamente. Se a falha persistir, a mensagem vai para o Dead Letter Topic (DLT) daquele serviço.

### Tópicos

| Tópico | Partições | Finalidade |
|---|---|---|
| `pedidos.criados.v1` | 3 | Eventos de pedidos criados (retenção de 7 dias) |
| `pedidos.criados.v1.estoque.dlt` | 3 | Mensagens que o `estoque` não conseguiu processar |
| `pedidos.criados.v1.notificacao.dlt` | 3 | Mensagens que o `notificacao` não conseguiu processar |

### Evento `PedidoCriado`

A chave da mensagem é o `pedidoId`, e o valor é um JSON:

```json
{
  "eventoId": "2799cf89-33cd-4e8f-8d0c-c0d42ef562c3",
  "pedidoId": "54ee5d1f-adc7-406c-8b79-e92b87d18b3f",
  "clienteId": "maria",
  "itens": [
    { "produtoId": "TECLADO", "quantidade": 2, "precoUnitario": 150.00 }
  ],
  "valorTotal": 300.00,
  "criadoEm": "2026-12-30T19:09:42.398154479Z"
}
```

### Tratamento de falhas

| Situação | Comportamento |
|---|---|
| Erro temporário | Até 3 novas tentativas, com espera de 1s, 2s e 4s; depois, DLT |
| Produto inexistente (`estoque`) | Direto para a DLT, pois tentar de novo não resolveria |
| Mensagem malformada (JSON inválido) | Direto para a DLT, com o conteúdo original preservado |
| Estoque insuficiente | Não é erro técnico: o resultado é registrado em log e o evento é concluído |

### Endpoints

| Método | URL | Descrição |
|---|---|---|
| `POST` | `http://localhost:8081/pedidos` | Cria um pedido |
| `GET` | `http://localhost:8081/pedidos/{id}` | Busca um pedido |
| `GET` | `http://localhost:8082/estoque` | Lista o saldo dos produtos |

Os três serviços também expõem `/actuator/health`, `/actuator/info` e `/actuator/metrics`.

## Boas práticas aplicadas

**Produtor**

- **Durabilidade:** `acks=all` e espera pela confirmação do broker.
- **Produtor idempotente:** evita duplicatas causadas por reenvios automáticos.
- **Ordem por pedido:** eventos com a mesma chave vão para a mesma partição.
- **Desempenho:** compressão `lz4` e agrupamento de mensagens em lotes.

**Consumidores**

- **Idempotência:** cada consumidor guarda os `eventoId` já processados e ignora duplicatas.
- **Retentativas com backoff exponencial** e uma **DLT por serviço**.
- **`ErrorHandlingDeserializer`:** uma mensagem inválida não trava o consumidor.
- **Paralelismo:** até 3 threads por instância, uma por partição.

**Arquitetura e configuração**

- **Contrato em JSON:** os serviços não compartilham classes Java; cada um tem sua versão do evento.
- **Tolerant Reader:** os consumidores ignoram campos que não conhecem.
- **Tópicos explícitos e versionados:** criados pelas aplicações, com a criação automática do broker desligada.
- **Configuração tipada:** `@ConfigurationProperties` com records.
- **Erros da API padronizados:** formato Problem Details (RFC 9457) para erros de validação.
- **Virtual threads** e **observabilidade** com Actuator e Micrometer.

## Como rodar

### Pré-requisitos

- JDK 25
- Docker com Docker Compose
- Portas livres: 8081, 8082, 8083, 8090 e 9092

Não é preciso instalar o Maven. No Windows, use `mvnw.cmd` no lugar de `./mvnw`.

### 1. Clone o repositório

```bash
git clone https://github.com/nathanbarrosdev/praticando-kafka.git
cd praticando-kafka
```

### 2. Suba o Kafka

```bash
docker compose up -d
docker compose ps
```

Aguarde o container `kafka` aparecer como `healthy`.

### 3. Inicie os serviços

Use um terminal para cada serviço, a partir da raiz do repositório. Comece pelo `pedidos`, que cria o tópico principal.

```bash
cd pedidos && ./mvnw spring-boot:run
```

```bash
cd estoque && ./mvnw spring-boot:run
```

```bash
cd notificacao && ./mvnw spring-boot:run
```

Por padrão, os serviços usam o Kafka em `localhost:9092`. Para usar outro endereço, defina a variável de ambiente `KAFKA_BOOTSTRAP_SERVERS`.

### 4. Crie um pedido

```bash
curl -i -X POST http://localhost:8081/pedidos \
  -H "Content-Type: application/json" \
  -d '{"clienteId":"maria","itens":[{"produtoId":"TECLADO","quantidade":2,"precoUnitario":150.00}]}'
```

A resposta deve ser `201 Created`. Em seguida, consulte o estoque:

```bash
curl http://localhost:8082/estoque
```

```json
{"MONITOR":5,"MOUSE":25,"TECLADO":8}
```

No terminal do `notificacao`, aparece o log do e-mail simulado. As mensagens, partições e grupos de consumidores podem ser vistos no **Kafka UI**: <http://localhost:8090>.

### 5. Encerre o ambiente

Pare cada serviço com `Ctrl+C` e remova os containers:

```bash
docker compose down
```

## Cenários para testar

O estoque inicial é: `TECLADO` 10, `MOUSE` 25 e `MONITOR` 5. Altere o corpo do `POST /pedidos` para provocar cada situação:

| Cenário | O que enviar | Resultado esperado |
|---|---|---|
| Dados inválidos | `"clienteId": ""` | `400 Bad Request`; nenhum evento é publicado |
| Estoque insuficiente | `MONITOR` com quantidade 50 | Aviso no log do `estoque`; saldo não muda |
| Produto inexistente | `"produtoId": "CADEIRA"` | Mensagem na DLT do `estoque`, sem retentativas |
| Falha temporária | `"clienteId": "cliente_instável"` (com acento) | Duas falhas simuladas e sucesso na terceira tentativa |

Nos três últimos casos, a API responde `201` e o `notificacao` processa o evento normalmente: a falha de um consumidor não afeta o outro.

Para testar uma **mensagem malformada**, publique um texto qualquer direto no tópico. Ele deve aparecer nas duas DLTs:

```bash
echo 'isto nao e json' | docker exec -i kafka /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 --topic pedidos.criados.v1
```

## Testes automatizados

Com o Docker em execução, rode dentro da pasta de cada serviço:

```bash
./mvnw test
```

Os testes atuais verificam se o contexto do Spring sobe corretamente, usando um Kafka real via Testcontainers.

## Limitações conhecidas

Algumas simplificações são intencionais, para manter o foco no Kafka:

- **Dados em memória:** pedidos, estoque e eventos processados são perdidos ao reiniciar os serviços. O Kafka mantém os offsets, então eventos já consumidos não são relidos.
- **Sem transação entre salvar e publicar:** se a publicação falhar, o pedido continua salvo no `pedidos`. Em produção, o padrão Transactional Outbox resolveria isso.
- **Broker único:** o ambiente usa 1 réplica por tópico. Em produção, o recomendado seriam 3 réplicas com `min.insync.replicas=2`.
- **DLTs sem reprocessamento:** as mensagens ficam disponíveis para inspeção, mas nenhum serviço as consome.
