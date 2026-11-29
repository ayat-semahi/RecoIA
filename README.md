# RecoIA - Recommandation de livres

Application full stack de recommandation de livres pour une bibliothèque universitaire (Module Ingénierie Web).

## Architecture

![Architecture](docs/architecture.svg)

| Service | Port | Rôle |
|---|---|---|
| discovery-server (Eureka) | 8761 | Annuaire des services (technique) |
| config-server | 8888 | Configuration centralisée (technique) |
| api-gateway | 8080 | Point d'entrée, routage, CORS (technique) |
| user-service | 8081 | Inscription, connexion JWT, profils (métier) |
| catalog-service | 8082 / 9090 | Livres, import CSV, REST, GraphQL, serveur gRPC (métier) |
| interaction-service | 8083 | Notes, favoris, vues, retours, statistiques (métier) |
| reco-service | 8084 | Calcul des recommandations (métier) |
| frontend (Angular) | 4200 | Interface web |

## Technologies
- Backend : Spring Boot 4.2, Spring Cloud (Eureka, Gateway), PostgreSQL
- Services web : REST, GraphQL (recherche de livres), gRPC (reco-service vers catalog-service)
- Frontend : Angular, 5 composants (login, book-list, book-detail, recommendations, admin-dashboard)
- Recommandation : score fondé sur les centres d'intérêt, les notes, les favoris et les retours
- Données de test : DataFaker (54 livres, 30 étudiants, environ 300 interactions)

## Prérequis
Java 17, Node.js, Angular CLI, PostgreSQL (bases `userdb`, `catalogdb`, `interactiondb`, utilisateur `postgres`).

## Lancement (dans cet ordre)
1. `discovery-server`, puis `catalog-service`, `user-service`, `interaction-service`, `reco-service`, `api-gateway` :
   `cd <service>` puis `mvnw spring-boot:run`
2. Frontend : `cd frontend`, `npm install`, `ng serve`, puis ouvrir http://localhost:4200

## Comptes de test
- Administrateur : `admin@recoia.com` / `admin123`
- Étudiants : `etudiant1@univ.dz` à `etudiant30@univ.dz` / `1234`

## Fonctionnalités
- Étudiant : inscription avec centres d'intérêt, catalogue et recherche, notes, favoris, recommandations personnalisées, retour « me convient / non »
- Administrateur : tableau de bord (livres les plus consultés, favoris, retours acceptés et rejetés), import CSV du catalogue