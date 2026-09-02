[![pipeline status](https://gitlab.info.uqam.ca/gagnon.dany/inm5151-pp-a2025-equipe1/badges/develop/pipeline.svg)](https://gitlab.info.uqam.ca/gagnon.dany/inm5151-pp-a2025-equipe1/-/commits/develop)
[![coverage report](https://gitlab.info.uqam.ca/gagnon.dany/inm5151-pp-a2025-equipe1/badges/develop/coverage.svg)](https://gitlab.info.uqam.ca/gagnon.dany/inm5151-pp-a2025-equipe1/-/commits/develop)

# Privateer

Privateer est une application de gestion d'évènements CTF réalisée dans le cadre du projet pilote en réalisation conjointe pour les cours INFM5151 et INF6150 à l'UQAM, session Automne 2025. Cette version du projet implémente le backend en **Java**.

Le but de l'application est d'offrir simultanément une interface web moderne pour la gestion de l'évènement et pour les participants, tout en proposant des conventions permettant de gérer les instances des challenges.

## Backend

Le backend est conçu en **Java 21** avec [Spring Boot 3](https://spring.io/projects/spring-boot) et [Maven](https://maven.apache.org/) (Spring Web, Spring Data JPA, Spring Data Redis, WebSocket et Docker Java SDK), avec une base de données [PostgreSQL (v18)](https://www.postgresql.org/docs/18/release-18.html) et [Redis](https://redis.io/) pour la gestion des sessions.

## Frontend

Le frontend est conçu comme une application SPA avec [Vue.js](https://vuejs.org/guide/quick-start.html) en TypeScript et Tailwind.

## Rouler l'application localement (Docker)

Prérequis : une installation Docker et `docker compose` + support `host.docker.internal` (ainsi que Java 21 et Maven si vous souhaitez lancer les tests backend localement).

1. Variables d'environnement (optionnel)

Il faut d'abord créer un fichier `.env` avec les variables d'environnement nécessaires. (voir le fichier `.env.example`)

2. Gestion des certificats SSL

Privateer est configuré pour fonctionner avec SSL même en développement. Pour générer les certificats SSL racine locaux Privateer utilise mkcert. Un script est fourni dans [script/install-local-certs.sh](script/install-local-certs.sh) ou `make certs-install` permet d'installer les certificats.

Il faut ensuite installer le certificat racine dans ton navigateur de développement. Les instructions diffèrent par navigateur, et parfois par système d'exploitation.

2.b) Initialisation des données

Un outil en Java (`script/seed/Seed.java`) permet de générer un jeu de données minimales pour démo ou développement local. Les commandes dans le Makefile permettent de :

- `make seed` : insertion simple sans validation des données. Attention, des doublons pourraient être créés
- `make truncate` : destruction simple de toutes les données dans la base de données, via TRUNCATE TABLE
- `make regenerate` : truncate + seed

3. Démarrer l'application — deux options

Option A — Avec le Makefile (recommandé)

Depuis la racine du projet, le `Makefile` propose des cibles pratiques :

```bash
# Démarrer les services en arrière-plan et reconstruire si nécessaire
make up

# Arrêter les services
make down

# Voir les logs
make logs

# Lancer les tests backend (Java / Maven)
make test-api

# Lancer les tests frontend via compose
make test-frontend
```

Option B — Utiliser directement docker compose

Si tu préfères lancer docker compose directement :

```bash
docker compose -f compose.yaml up -d --build

# Arrêter
docker compose -f compose.yaml down
```

Pour lancer le backend Java directement avec Maven en dehors de Docker (depuis `src/api`) :

```bash
cd src/api
mvn spring-boot:run
```

4. Accès

- Frontend : https://privateer.localhost
- API : https://privateer.localhost/api

# Auteurs

- Andres Sanabria
- Arthure Gelinas
- Dany Gagnon
- Louis Vanier
- Sublime Tshimpangila

# License

Privateer est dévelopé et distribué sous la license [GPLv3](https://www.gnu.org/licenses/gpl-3.0.en.html)
