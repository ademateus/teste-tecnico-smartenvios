#!/usr/bin/env bash
set -euo pipefail

BOOTSTRAP_SERVER="${BOOTSTRAP_SERVER:-kafka:29092}"
PARTITIONS="${KAFKA_TOPIC_PARTITIONS:-3}"
REPLICATION_FACTOR="${KAFKA_TOPIC_REPLICATION_FACTOR:-1}"

echo "Aguardando Kafka ficar disponível em ${BOOTSTRAP_SERVER}..."

for i in {1..60}; do
  if kafka-topics --bootstrap-server "${BOOTSTRAP_SERVER}" --list >/dev/null 2>&1; then
    echo "Kafka disponível."
    break
  fi

  echo "Kafka ainda não disponível. Tentativa ${i}/60..."
  sleep 2

  if [ "$i" -eq 60 ]; then
    echo "Kafka não ficou disponível após 120 segundos."
    exit 1
  fi
done

create_topic() {
  local topic_name="$1"

  echo "Criando tópico ${topic_name}..."

  kafka-topics \
    --bootstrap-server "${BOOTSTRAP_SERVER}" \
    --create \
    --if-not-exists \
    --topic "${topic_name}" \
    --partitions "${PARTITIONS}" \
    --replication-factor "${REPLICATION_FACTOR}"
}

create_topic "tracking-events"
create_topic "tracking-events-dlq"

echo "Tópicos disponíveis:"
kafka-topics --bootstrap-server "${BOOTSTRAP_SERVER}" --list
