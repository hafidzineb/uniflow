# UniFlow – Gestion des étudiants et des formations

![CI/CD](https://github.com/hafidzineb/uniflow/actions/workflows/ci.yml/badge.svg)

Application de gestion des **étudiants**, des **formations** et des **inscriptions**, réalisée en binôme dans le cadre du module DevOps (Génie Logiciel, EST Fès). Le projet couvre tout le cycle : besoin, code, tests, conteneurisation, intégration continue, déploiement Kubernetes et supervision.

## Fonctionnalités

- Ajouter, modifier, consulter et supprimer un étudiant.
- Gérer les formations (code unique, capacité) et les inscriptions (statut ACTIVE / ANNULEE).
- Rechercher les étudiants par nom ou par formation.
- Valider les données saisies (messages d'erreur clairs : 400, 404, 409).
- Interface web sur `/`, documentation Swagger sur `/swagger-ui.html`.

## Technologies

Java 21, Spring Boot 3.5.7 (Web, Data JPA, Validation, Actuator), PostgreSQL 16, springdoc OpenAPI, JUnit 5 + MockMvc + H2, Docker, Docker Compose, Kubernetes (Minikube), GitHub Actions, GHCR, Trivy.

## Lancer le projet

**Avec Docker Compose (recommandé)**

```bash
cp .env.example .env        # puis changer le mot de passe
docker compose up --build
```

Ouvrir http://localhost:8080 (interface) et http://localhost:8080/swagger-ui.html (API).

**Tests**

```bash
./mvnw clean verify
```

**Kubernetes** : voir [kubernetes/README.md](kubernetes/README.md).

## API

| Méthode | URL | Rôle |
| --- | --- | --- |
| GET | `/api/etudiants?nom=&formation=` | Lister / rechercher les étudiants |
| GET / POST | `/api/etudiants`, `/api/etudiants/{id}` | Consulter, ajouter |
| PUT / DELETE | `/api/etudiants/{id}` | Modifier, supprimer |
| GET / POST / PUT / DELETE | `/api/formations[/{id}]` | Gérer les formations |
| GET / POST | `/api/inscriptions` | Lister, inscrire |
| PUT / DELETE | `/api/inscriptions/{id}` | Changer le statut, supprimer |
| GET | `/actuator/health` | Santé de l'application |

## Organisation Git

- `main` : versions livrées (tags `v1.0.0`…), protégée.
- `develop` : intégration, protégée.
- `feature/...` : une branche par fonctionnalité, fusionnée par Pull Request après CI verte et relecture.

## Documentation

- [Backlog](docs/backlog.md)
- [Architecture et diagrammes](docs/architecture.md)
