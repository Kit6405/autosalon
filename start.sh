#!/usr/bin/env bash
# Запуск автосалону для демонстрації.
#   ./start.sh         — запустити (Docker, БД, застосунок) і відкрити в браузері
#   ./start.sh stop    — зупинити
#   ./start.sh reset   — стерти базу і запустити з чистими тестовими даними
#   ./start.sh logs    — показати логи застосунку
set -euo pipefail

cd "$(dirname "$0")"
URL="http://localhost:8080/"

green() { printf '\033[32m%s\033[0m\n' "$*"; }
red()   { printf '\033[31m%s\033[0m\n' "$*" >&2; }
step()  { printf '\033[1m→ %s\033[0m\n' "$*"; }

if ! command -v docker >/dev/null 2>&1; then
  red "Docker не встановлено. Встановіть Docker Desktop: https://www.docker.com/products/docker-desktop/"
  exit 1
fi

ensure_docker() {
  if docker info >/dev/null 2>&1; then return; fi
  step "Запускаю Docker Desktop…"
  if [[ "$(uname)" == "Darwin" ]]; then
    open -a Docker
  else
    red "Docker не запущений. Запустіть його і повторіть."
    exit 1
  fi
  for _ in $(seq 1 60); do
    docker info >/dev/null 2>&1 && return
    sleep 3
  done
  red "Docker не запустився за 3 хвилини. Відкрийте Docker Desktop вручну і повторіть."
  exit 1
}

ensure_env() {
  if [[ -f .env ]]; then return; fi
  step "Створюю .env з випадковими паролями до БД…"
  printf 'DB_ROOT_PASSWORD=%s\nDB_PASSWORD=%s\n' \
    "$(openssl rand -hex 16)" "$(openssl rand -hex 16)" > .env
  chmod 600 .env
}

wait_for_app() {
  step "Чекаю, поки застосунок відповість на $URL …"
  for _ in $(seq 1 90); do
    code=$(curl -s -o /dev/null -w '%{http_code}' "$URL" || true)
    if [[ "$code" == "200" ]]; then return 0; fi
    sleep 2
  done
  red "Застосунок не відповів за 3 хвилини. Логи: ./start.sh logs"
  exit 1
}

print_info() {
  echo
  green "✔ Автосалон працює: $URL"
  cat <<'EOF'

  Тестові облікові записи:
    Адміністратор  admin@autosalon.ua    Admin123!
    Менеджер       manager@autosalon.ua  Manager123!
    Клієнт         client@autosalon.ua   Client123!

  Зупинити:              ./start.sh stop
  Почати з чистою БД:    ./start.sh reset
EOF
}

case "${1:-start}" in
  start)
    ensure_docker
    ensure_env
    step "Збираю і запускаю контейнери (перший раз це кілька хвилин)…"
    docker compose up --build -d
    wait_for_app
    print_info
    [[ "$(uname)" == "Darwin" && -z "${NO_OPEN:-}" ]] && open "$URL" || true
    ;;
  stop)
    ensure_docker
    docker compose down
    green "✔ Зупинено. Дані БД збережено."
    ;;
  reset)
    ensure_docker
    ensure_env
    step "Видаляю контейнери і базу…"
    docker compose down -v
    step "Запускаю з чистими тестовими даними…"
    docker compose up --build -d
    wait_for_app
    print_info
    [[ "$(uname)" == "Darwin" && -z "${NO_OPEN:-}" ]] && open "$URL" || true
    ;;
  logs)
    docker compose logs -f app
    ;;
  *)
    echo "Використання: ./start.sh [start|stop|reset|logs]"
    exit 1
    ;;
esac
