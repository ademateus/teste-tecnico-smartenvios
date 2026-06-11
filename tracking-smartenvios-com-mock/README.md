# POC Tracking com MongoDB, Kafka, Avro e Clean Architecture

POC com dois workers e uma api Spring Boot:

- `tracking-scheduler-worker`: Quartz Scheduler consulta API de rastreio, grava MongoDB e publica eventos novos em Kafka Avro.
- `notification-worker`: Consome Kafka, envia notificações simuladas via SNS/Meta/SES, atualiza dashboard chamando uma api para atualização.
- `tracking-mock-api`: Contendo os mock da consulta da api de rastreio e da api para atualização do dashboard interno de pedidos  

## Contrato Kafka

Topic principal:

```text
tracking-events
```

DLQ:

```text
tracking-events-dlq
```

Key:

```text
trackingCode
```

Value:

```text
Avro: br.com.smartenvios.tracking.avro.TrackingEventMessage
```

Schema:

```text
tracking-scheduler-worker/src/main/avro/TrackingEventMessage.avsc
notification-worker/src/main/avro/TrackingEventMessage.avsc
```

## MongoDB

Collection principal:

```text
tracking_orders
```

Documento salvo com `trackingCode` como `_id`:

```json
{
  "_id": "SM82886187440BM",
  "trackingCode": "SM82886187440BM",
  "carrier": "Carriers",
  "events": [
    {
      "timestamp": "2025-01-20T10:30:00Z",
      "status": "Em trânsito",
      "location": "São Paulo, SP"
    }
  ]
}
```

## Subir infraestrutura

Pré-requisitos:

Deverá estar instalados na máquina de desenvolvimento:
- Java 17+
- docker
- docker-compose

```bash
cd docker
docker compose up -d
```

Kafka UI:

```text
http://localhost:8088
```

Schema Registry:

```text
http://localhost:8081
```

Obs.: Aguardar um tempo para que os tópicos sejam criados pois o script fica aguardando o kafka ficar disponive
Para verificar se criou os tópicos rode o seguinte comando para verificar os logs:

```bash
docker logs kafka-init
```

## Rodar aplicações

Na raiz:

```bash
mvn clean package
```

Scheduler:

Notification Worker:

```bash
cd tracking-mock-api
mvn spring-boot:run
```

```bash
cd tracking-scheduler-worker
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-DCARRIERS_API_TOKEN=seu-token"
```

Notification Worker:

```bash
cd notification-worker
mvn spring-boot:run
```

## Configuração de retry até DLQ

No `notification-worker/src/main/resources/application.yml`:

```yaml
tracking:
  kafka:
    retry:
      max-attempts: 3
      backoff-ms: 3000
```

Também pode sobrescrever por variável de ambiente:

```bash
TRACKING_KAFKA_RETRY_MAX_ATTEMPTS=10
TRACKING_KAFKA_RETRY_BACKOFF_MS=10000
```

## Arquitetura

Cada worker segue separação Clean Architecture:

```text
domain
application/usecase
application/port
infrastructure
config
```

Os casos de uso não conhecem MongoDB, Kafka, WebClient, SNS, SES ou Meta. Eles dependem apenas de interfaces.

## Testes unitários

Foram adicionados testes unitários para os dois workers.

### Executar todos os testes

```bash
mvn test
```

### Executar testes somente do scheduler

```bash
mvn -pl tracking-scheduler-worker test
```

### Executar testes somente do worker de notificação

```bash
mvn -pl notification-worker test
```

### Cobertura dos testes adicionados

- `ProcessTrackingUseCaseTest`
  - salva novo documento quando o `trackingCode` ainda não existe;
  - publica todos os eventos na primeira consulta;
  - publica somente eventos novos quando já existe histórico no MongoDB;
  - não grava nem publica quando não há evento novo.

- `KafkaTrackingEventProducerTest`
  - valida envio no tópico configurado usando `trackingCode` como key.

- `TrackingEventTest`
  - valida a chave de negócio do evento.

- `NotifyTrackingEventUseCaseTest`
  - valida envio SMS, WhatsApp, Email e atualização do Dashboard;
  - valida gravação dos logs de sucesso;
  - valida propagação de erro para acionar retry/DLQ do Spring Kafka.

- `TrackingEventConsumerTest`
  - valida delegação do consumer para o use case.

- `KafkaConsumerConfigTest`
  - valida criação do `DefaultErrorHandler` com retry/DLQ configurável.
