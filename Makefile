.PHONY: test-frontend test certs-install test-api up down down-v restart logs ps db rebuild clean frontend-fmt frontend-install close seed truncate regenerate

ifneq (,$(wildcard ./.env))
include .env
export
endif

COMPOSE := docker compose

up:
	$(COMPOSE) up -d --build

down:
	$(COMPOSE) down

down-v:
	$(COMPOSE) down -v

restart:
	$(COMPOSE) down && $(COMPOSE) up -d --build

logs:
	$(COMPOSE) logs -f

ps:
	$(COMPOSE) ps

db:
	$(COMPOSE) exec -it db psql -h localhost -U privateer -p 5432

rebuild:
	$(COMPOSE) build --no-cache

clean:
	$(COMPOSE) down -v

seed:
	$(COMPOSE) --profile seed run --rm seed seed

truncate:
	$(COMPOSE) --profile seed run --rm seed truncate

regenerate:
	$(COMPOSE) --profile seed run --rm seed regenerate

frontend-fmt:
	docker exec --env-file .env -it frontend npm --prefix /app run -s format

test: test-api test-frontend

test-api:
	cd src/api && mvn test

test-frontend:
	docker exec --env-file .env -it frontend npm --prefix /app run test

frontend-install:
	docker exec --env-file .env -it frontend npm --prefix /app install

certs-install:
	script/install-local-certs.sh

close:
	script/close.sh


