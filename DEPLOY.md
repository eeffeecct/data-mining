# 🚀 Деплой на сервер

Разворачивается весь стек в Docker: **PostgreSQL + Spring Boot приложение**
(файл `docker-compose.prod.yml`, сборка через `Dockerfile`).

## Что нужно
- Сервер на Linux (Ubuntu/Debian), доступ по SSH под `root`.
- Код запушен в GitHub (`origin/master`) и репозиторий **публичный**
  (сервер забирает код через `git clone`).

## Способ 1 — одной командой (рекомендую)
В Git Bash, находясь в папке проекта:
```bash
bash deploy.sh
```
Когда попросит — введи пароль сервера. Скрипт сам поставит Docker (если нет),
заберёт код и поднимет БД + приложение.

> Другой пользователь/адрес: `SERVER_USER=ubuntu SERVER_IP=1.2.3.4 bash deploy.sh`

## Способ 2 — вручную
```bash
ssh root@130.49.143.205          # ввести пароль
# дальше на сервере:
command -v docker || curl -fsSL https://get.docker.com | sh
git clone https://github.com/eeffeecct/data-mining.git
cd data-mining
docker compose -f docker-compose.prod.yml up -d --build
docker compose -f docker-compose.prod.yml ps
```

## Проверить
- Сайт: **http://130.49.143.205:8090**
- Логи приложения: `docker compose -f docker-compose.prod.yml logs -f app`
- Должна быть строка `>>> БАЗА ДАННЫХ ЗАПОЛНЕНА: 15 товаров, 500 заказов ... <<<`

## Обновить после новых коммитов
Снова `bash deploy.sh` (или на сервере `git pull && docker compose -f docker-compose.prod.yml up -d --build`).

## Заглянуть в БД на сервере
Порт PostgreSQL наружу намеренно **не открыт** (небезопасно с дефолтным паролем).
Это отдельная БД приложения в Docker — с твоей существующей БД на сервере она не пересекается.
Посмотреть данные:
```bash
docker compose -f docker-compose.prod.yml exec db psql -U myuser -d mydatabase -c "SELECT * FROM products;"
```

## ⚠️ Безопасность
- **Смени пароль сервера** — он засветился в переписке.
- Для реального прода поменяй пароль БД (`mypassword`) в `docker-compose.prod.yml`.
- Если репозиторий приватный — сделай его публичным **или** скопируй код через `scp`
  вместо `git clone` (тогда GitHub серверу не нужен).
