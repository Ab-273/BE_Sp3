#!/usr/bin/env bash
set -e

if [ ! -f .env ]; then
  echo "Creating .env from .env.example..."
  cp .env.example .env
fi

# Safely read display ports from .env without sourcing arbitrary lines
get_env() {
  grep -E "^${1}=" .env 2>/dev/null | head -n1 | cut -d'=' -f2- | tr -d '"' || true
}
GATEWAY_PORT="$(get_env GATEWAY_PORT)"
KEYCLOAK_HOST_PORT="$(get_env KEYCLOAK_HOST_PORT)"
RABBITMQ_UI_HOST_PORT="$(get_env RABBITMQ_UI_HOST_PORT)"
MINIO_CONSOLE_HOST_PORT="$(get_env MINIO_CONSOLE_HOST_PORT)"
ES_HOST_PORT="$(get_env ES_HOST_PORT)"
DATA_DIR="$(get_env DATA_DIR)"
DATA_DIR="${DATA_DIR:-./.docker-data}"

# Ensure local bind-mount data directories exist with writable permissions for non-root containers (MinIO/ES/Kafka)
mkdir -p "${DATA_DIR}/mysql" "${DATA_DIR}/redis" "${DATA_DIR}/rabbitmq" \
         "${DATA_DIR}/kafka" "${DATA_DIR}/elasticsearch" "${DATA_DIR}/minio"
chmod 777 "${DATA_DIR}/minio" "${DATA_DIR}/elasticsearch" "${DATA_DIR}/kafka" 2>/dev/null || true
# Clean stale MySQL socket symlink on bind mount (prevents 'chown: mysql.sock: Operation not permitted' on restart)
rm -f "${DATA_DIR}/mysql/mysql.sock" 2>/dev/null || true

case "${1:-}" in
  --build)
    echo "Building and starting BEJ Microservices stack..."
    DOCKER_BUILDKIT=1 docker compose up -d --build
    ;;
  --stop)
    echo "Stopping BEJ Microservices stack..."
    docker compose down
    exit 0
    ;;
  --clean)
    echo "Stopping stack and pruning dangling Docker build cache..."
    docker compose down
    docker builder prune -f
    docker image prune -f
    exit 0
    ;;
  *)
    echo "Starting BEJ Microservices stack (reusing existing images, use './start.sh --build' after code changes)..."
    DOCKER_BUILDKIT=1 docker compose up -d
    ;;
esac

echo ""
echo "====================================================="
echo " BEJ Microservices Stack is starting!"
echo " - API Gateway / Swagger: http://localhost:${GATEWAY_PORT:-8088}/swagger-ui.html"
echo " - Keycloak Admin:        http://localhost:${KEYCLOAK_HOST_PORT:-8180} (admin / admin)"
echo " - RabbitMQ Management:   http://localhost:${RABBITMQ_UI_HOST_PORT:-25673} (guest / guest)"
echo " - MinIO Console:         http://localhost:${MINIO_CONSOLE_HOST_PORT:-19001} (minioadmin / minioadmin)"
echo " - Elasticsearch:         http://localhost:${ES_HOST_PORT:-19200}"
echo "====================================================="
