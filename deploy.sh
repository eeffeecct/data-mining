#!/usr/bin/env bash
# Деплой стека (PostgreSQL + Spring Boot) на сервер одной командой.
#
# Запуск из Git Bash в папке проекта:
#     bash deploy.sh
#
# Когда ssh попросит пароль — введи пароль сервера в своём терминале.
# Пароль нигде не сохраняется.
#
# Сменить пользователя/адрес при необходимости:
#     SERVER_USER=ubuntu SERVER_IP=1.2.3.4 bash deploy.sh
set -e

SERVER_USER="${SERVER_USER:-root}"
SERVER_IP="${SERVER_IP:-130.49.143.205}"
REPO="https://github.com/eeffeecct/data-mining.git"

echo ">>> Разворачиваю стек на ${SERVER_USER}@${SERVER_IP} ..."

ssh "${SERVER_USER}@${SERVER_IP}" 'bash -s' <<EOF
set -e
# 1) git и docker, если их ещё нет
command -v git >/dev/null 2>&1 || { apt-get update -y && apt-get install -y git; }
if ! command -v docker >/dev/null 2>&1; then
  echo ">>> Устанавливаю Docker..."
  curl -fsSL https://get.docker.com | sh
fi
# 2) свежий код
if [ -d data-mining/.git ]; then
  cd data-mining && git fetch --all && git reset --hard origin/master
else
  git clone ${REPO} data-mining && cd data-mining
fi
# 3) сборка и запуск (БД + приложение)
docker compose -f docker-compose.prod.yml up -d --build
echo ">>> Статус контейнеров:"
docker compose -f docker-compose.prod.yml ps
EOF

echo ""
echo ">>> Готово. Сайт доступен по адресу:  http://${SERVER_IP}:8080"
