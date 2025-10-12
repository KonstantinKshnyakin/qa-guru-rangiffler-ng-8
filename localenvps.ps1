# Удаляем все контейнеры
docker rm -f $(docker ps -aq)

# Пересоздаём сеть
docker network rm rangiffler-local-nt
docker network create -d bridge rangiffler-local-nt

# Пересоздаём том Postgres (чтобы init-скрипт сработал)
docker volume rm pgdata_rang

# Запуск Postgres
docker run --name niffler-all `
  --network=rangiffler-local-nt `
  -p 5432:5432 `
  -e POSTGRES_USER=postgres `
  -e POSTGRES_PASSWORD=secret `
  -e CREATE_DATABASES="rangiffler-auth,rangiffler-country,rangiffler-photo,rangiffler-userdata" `
  -e TZ=GMT+3 `
  -e PGTZ=GMT+3 `
  -v "${PWD}/postgres/script:/docker-entrypoint-initdb.d" `
  -v pgdata_rang:/var/lib/postgresql/data `
  -d postgres:15.1 `
  --max_prepared_transactions=100

# Запуск ZooKeeper
docker run --name zookeeper `
  --network=rangiffler-local-nt `
  -e ZOOKEEPER_CLIENT_PORT=2181 `
  -p 2181:2181 `
  -d confluentinc/cp-zookeeper:7.3.2

# Запуск Kafka
docker run --name kafka `
  --network=rangiffler-local-nt `
  -e KAFKA_BROKER_ID=1 `
  -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 `
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 `
  -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 `
  -e KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1 `
  -e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 `
  -p 9092:9092 `
  -d confluentinc/cp-kafka:7.3.2
