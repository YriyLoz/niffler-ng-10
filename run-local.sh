#!/bin/bash
#
# Локальний запуск усіх сервісів Niffler (профіль local).
#
# Використання:
#   bash run-local.sh [start] [rest|gql]   - запустити все (за замовчуванням: start rest)
#   bash run-local.sh stop                 - зупинити сервіси й фронтенд, запущені цим скриптом
#   bash run-local.sh stop-all             - те саме + зупинити контейнери Postgres/Zookeeper/Kafka
#   bash run-local.sh status               - показати стан сервісів
#
# Змінні оточення:
#   SKIP_BUILD=true    - не перезбирати jar-и (використати вже зібрані)
#   SKIP_FRONT=true    - не запускати фронтенд
#
# Логи:  .local-run/logs/<service>.log
# PID-и: .local-run/pids/<service>.pid

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RUN_DIR="$ROOT_DIR/.local-run"
LOG_DIR="$RUN_DIR/logs"
PID_DIR="$RUN_DIR/pids"
PROFILE="local"

# сервіс:порт (auth стартує першим, інші - після нього)
# niffler-currency не має HTTP-сервера, тому чекаємо його gRPC-порт 8092
AUTH_SERVICE="niffler-auth:9000"
OTHER_SERVICES=("niffler-currency:8092" "niffler-userdata:8089" "niffler-spend:8093" "niffler-gateway:8090")
FRONT_PORT=3000

PG_CONTAINER="niffler-all"
ZK_CONTAINER="zookeeper"
KAFKA_CONTAINER="kafka"

log() { echo -e "\033[1;34m### $* ###\033[0m"; }
err() { echo -e "\033[1;31m!!! $* !!!\033[0m" >&2; }

# перевіряємо і IPv4, і IPv6: на macOS vite з host=localhost слухає лише ::1
port_open() {
  local host
  for host in 127.0.0.1 ::1; do
    if (exec 3<>"/dev/tcp/$host/$1") 2>/dev/null; then
      return 0
    fi
  done
  return 1
}

show_log_tail() {
  local file="$LOG_DIR/$1.log"
  if [ -f "$file" ]; then
    echo "----- останні рядки $file -----" >&2
    tail -n 30 "$file" >&2
    echo "-------------------------------" >&2
  fi
}

wait_for_port() {
  local name=$1 port=$2 timeout=${3:-180} pid=${4:-}
  local elapsed=0
  until port_open "$port"; do
    if [ -n "$pid" ] && ! kill -0 "$pid" 2>/dev/null; then
      err "$name впав під час старту. Дивись лог: $LOG_DIR/$name.log"
      show_log_tail "$name"
      return 1
    fi
    if [ "$elapsed" -ge "$timeout" ]; then
      err "$name не відкрив порт $port за ${timeout}с. Дивись лог: $LOG_DIR/$name.log"
      show_log_tail "$name"
      return 1
    fi
    sleep 2
    elapsed=$((elapsed + 2))
  done
  echo "  $name готовий (порт $port)"
}

container_exists()  { [ -n "$(docker ps -aq -f "name=^/$1$" 2>/dev/null)" ]; }
container_running() { [ -n "$(docker ps -q -f "name=^/$1$" 2>/dev/null)" ]; }

start_container() {
  local name=$1; shift
  if container_running "$name"; then
    echo "  $name вже запущений"
  elif container_exists "$name"; then
    echo "  Стартую наявний контейнер $name"
    docker start "$name" >/dev/null
  else
    echo "  Створюю контейнер $name"
    docker run --name "$name" "$@" >/dev/null
  fi
}

start_infra() {
  log "Запуск інфраструктури (Postgres, Zookeeper, Kafka)"
  if ! docker info >/dev/null 2>&1; then
    err "Docker недоступний - запусти Docker daemon"
    exit 1
  fi
  docker volume inspect pgdata >/dev/null 2>&1 || docker volume create pgdata >/dev/null

  start_container "$PG_CONTAINER" -p 5432:5432 \
    -e POSTGRES_PASSWORD=secret \
    -e CREATE_DATABASES=niffler-auth,niffler-currency,niffler-spend,niffler-userdata \
    -e TZ=GMT+3 -e PGTZ=GMT+3 \
    -v pgdata:/var/lib/postgresql/data \
    -v "$ROOT_DIR/postgres/script:/docker-entrypoint-initdb.d" \
    -d postgres:15.1 --max_prepared_transactions=100

  start_container "$ZK_CONTAINER" -e ZOOKEEPER_CLIENT_PORT=2181 -p 2181:2181 -d confluentinc/cp-zookeeper:7.3.2

  if ! container_exists "$KAFKA_CONTAINER"; then
    sleep 3
  fi
  local zk_ip
  zk_ip=$(docker inspect "$ZK_CONTAINER" --format='{{ .NetworkSettings.Networks.bridge.IPAddress }}')
  start_container "$KAFKA_CONTAINER" -e KAFKA_BROKER_ID=1 \
    -e KAFKA_ZOOKEEPER_CONNECT="$zk_ip:2181" \
    -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
    -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
    -e KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1 \
    -e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 \
    -p 9092:9092 -d confluentinc/cp-kafka:7.3.2

  log "Очікування готовності Postgres"
  local i=0
  until docker exec "$PG_CONTAINER" pg_isready -U postgres >/dev/null 2>&1; do
    i=$((i + 1))
    [ "$i" -gt 60 ] && { err "Postgres не піднявся"; exit 1; }
    sleep 2
  done
  echo "  Postgres готовий"
  wait_for_port "kafka" 9092 120
}

build_services() {
  if [ "${SKIP_BUILD:-false}" = "true" ]; then
    log "Пропускаю збірку (SKIP_BUILD=true)"
    return
  fi
  log "Збірка сервісів (bootJar)"
  local tasks=()
  for entry in "$AUTH_SERVICE" "${OTHER_SERVICES[@]}"; do
    tasks+=(":${entry%%:*}:bootJar")
  done
  (cd "$ROOT_DIR" && bash ./gradlew "${tasks[@]}" -x test -Duser.timezone=UTC)
}

find_jar() {
  local service=$1
  # беремо найсвіжіший jar: після зміни версії в build/libs можуть лишатися старі
  local libs="$ROOT_DIR/$service/build/libs"
  [ -d "$libs" ] || return 0
  (cd "$libs" && ls -t -- *.jar 2>/dev/null | grep -v -- '-plain\.jar$' | head -n 1 | sed "s|^|$libs/|")
}

start_service() {
  local service=$1 port=$2
  local pid_file="$PID_DIR/$service.pid"

  if [ -f "$pid_file" ] && kill -0 "$(cat "$pid_file")" 2>/dev/null; then
    echo "  $service вже запущений (PID $(cat "$pid_file"))" >&2
    cat "$pid_file"
    return
  fi
  if port_open "$port"; then
    err "Порт $port вже зайнятий іншим процесом (bash ports.sh звільнить порти)"
    exit 1
  fi

  local jar
  jar=$(find_jar "$service")
  if [ -z "$jar" ]; then
    err "Не знайдено jar для $service. Запусти без SKIP_BUILD"
    exit 1
  fi

  local -a extra_args=()
  if [ "$service" = "niffler-userdata" ]; then
    # у профілі local firebase потребує файл ключа з GOOGLE_APPLICATION_CREDENTIALS;
    # якщо його немає - вимикаємо firebase (працюватиме NoopMessagingService)
    if [ -z "${GOOGLE_APPLICATION_CREDENTIALS:-}" ] || [ ! -f "${GOOGLE_APPLICATION_CREDENTIALS}" ]; then
      echo "  GOOGLE_APPLICATION_CREDENTIALS не задано - запускаю $service з firebase.enabled=false" >&2
      extra_args+=("--firebase.enabled=false" "--firebase.path=")
    fi
  fi

  echo "  Стартую $service на порту $port" >&2
  nohup java -Duser.timezone=UTC -jar "$jar" --spring.profiles.active="$PROFILE" ${extra_args[@]+"${extra_args[@]}"} \
    >"$LOG_DIR/$service.log" 2>&1 &
  local pid=$!
  echo "$pid" >"$pid_file"
  echo "$pid"
}

start_front() {
  local front=$1
  local dir
  case "$front" in
    rest) dir="niffler-ng-client" ;;
    gql)  dir="niffler-ng-gql-client" ;;
    *) err "Невідомий фронтенд '$front' (rest|gql)"; exit 1 ;;
  esac

  if port_open "$FRONT_PORT"; then
    echo "  Порт $FRONT_PORT вже зайнятий - фронтенд не запускаю"
    return
  fi

  log "Запуск фронтенду $dir (npm run dev)"
  (
    cd "$ROOT_DIR/$dir"
    [ -d node_modules ] || npm i
    nohup npm run dev >"$LOG_DIR/frontend.log" 2>&1 &
    echo $! >"$PID_DIR/frontend.pid"
  )
  wait_for_port "frontend" "$FRONT_PORT" 120 "$(cat "$PID_DIR/frontend.pid")"
}

start_all() {
  local front=${1:-rest}
  mkdir -p "$LOG_DIR" "$PID_DIR"

  start_infra
  build_services

  log "Запуск niffler-auth"
  local pid
  pid=$(start_service "${AUTH_SERVICE%%:*}" "${AUTH_SERVICE##*:}")
  wait_for_port "${AUTH_SERVICE%%:*}" "${AUTH_SERVICE##*:}" 180 "$pid"

  log "Запуск решти сервісів"
  local -a pids=()
  for entry in "${OTHER_SERVICES[@]}"; do
    pids+=("$(start_service "${entry%%:*}" "${entry##*:}")")
  done
  local idx=0
  for entry in "${OTHER_SERVICES[@]}"; do
    wait_for_port "${entry%%:*}" "${entry##*:}" 180 "${pids[$idx]}"
    idx=$((idx + 1))
  done

  if [ "${SKIP_FRONT:-false}" != "true" ]; then
    start_front "$front"
  fi

  log "Niffler запущено"
  cat <<EOF
  Frontend:        http://localhost:$FRONT_PORT/
  Auth:            http://localhost:9000/
  Gateway Swagger: http://localhost:8090/swagger-ui/index.html
  GraphiQL:        http://localhost:8090/graphiql
  Userdata WSDL:   http://localhost:8089/ws/userdata.wsdl
  Логи:            $LOG_DIR
  Зупинка:         bash run-local.sh stop
EOF
}

kill_tree() {
  local pid=$1 child
  if command -v pgrep >/dev/null 2>&1; then
    for child in $(pgrep -P "$pid" 2>/dev/null); do
      kill_tree "$child"
    done
  fi
  kill -TERM "$pid" 2>/dev/null || true
}

stop_pid_file() {
  local pid_file=$1
  local name pid
  name=$(basename "$pid_file" .pid)
  pid=$(cat "$pid_file")
  if kill -0 "$pid" 2>/dev/null; then
    echo "  Зупиняю $name (PID $pid)"
    # зупиняємо процес разом з усіма нащадками (npm -> sh -> node vite)
    kill_tree "$pid"
  fi
  rm -f "$pid_file"
}

stop_all() {
  log "Зупинка сервісів"
  if [ -d "$PID_DIR" ]; then
    shopt -s nullglob
    for f in "$PID_DIR"/*.pid; do
      stop_pid_file "$f"
    done
    shopt -u nullglob
  fi
  if [ "${1:-}" = "infra" ]; then
    log "Зупинка інфраструктури"
    docker stop "$KAFKA_CONTAINER" "$ZK_CONTAINER" "$PG_CONTAINER" 2>/dev/null || true
  fi
}

status() {
  for entry in "$AUTH_SERVICE" "${OTHER_SERVICES[@]}" "frontend:$FRONT_PORT"; do
    local name=${entry%%:*} port=${entry##*:}
    if port_open "$port"; then
      printf "  %-18s UP   (порт %s)\n" "$name" "$port"
    else
      printf "  %-18s DOWN (порт %s)\n" "$name" "$port"
    fi
  done
  for c in "$PG_CONTAINER" "$ZK_CONTAINER" "$KAFKA_CONTAINER"; do
    if container_running "$c"; then
      printf "  %-18s UP   (docker)\n" "$c"
    else
      printf "  %-18s DOWN (docker)\n" "$c"
    fi
  done
}

case "${1:-start}" in
  start)    start_all "${2:-rest}" ;;
  rest|gql) start_all "$1" ;;
  stop)     stop_all ;;
  stop-all) stop_all infra ;;
  status)   status ;;
  *) echo "Використання: bash run-local.sh [start [rest|gql]|stop|stop-all|status]"; exit 1 ;;
esac
