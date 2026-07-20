#!/usr/bin/env bash
set -euo pipefail

BOOTSTRAP_SERVER="${KAFKA_BOOTSTRAP_SERVER:-kafka:9092}"
PARTITIONS="${KAFKA_TOPIC_PARTITIONS:-6}"
REPLICATION_FACTOR="${KAFKA_TOPIC_REPLICATION_FACTOR:-1}"
RETENTION_MS="${KAFKA_TOPIC_RETENTION_MS:-604800000}"

topics=(
  booking-requested
  booking-confirmed
  booking-cancelled
  payment-success
  payment-failed
)

echo "Creating Kafka topics on ${BOOTSTRAP_SERVER}"

for topic in "${topics[@]}"; do
  kafka-topics \
    --bootstrap-server "${BOOTSTRAP_SERVER}" \
    --create \
    --if-not-exists \
    --topic "${topic}" \
    --partitions "${PARTITIONS}" \
    --replication-factor "${REPLICATION_FACTOR}" \
    --config cleanup.policy=delete \
    --config retention.ms="${RETENTION_MS}" \
    --config min.insync.replicas=1
done

kafka-topics --bootstrap-server "${BOOTSTRAP_SERVER}" --list
