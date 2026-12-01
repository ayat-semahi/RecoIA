# RecoIA - Recommandation de livres

Application full stack de recommandation de livres pour une bibliothèque universitaire (Module Ingénierie Web).
Les étudiants explorent un catalogue, notent des livres, les ajoutent à leurs favoris et reçoivent une liste personnalisée,
qui s'adapte à leur activité et à leurs retours. L'administrateur gère le catalogue et suit l'activité.

## Architecture

![Architecture](docs/architecture.svg)

| Service | Port | Rôle |
|---|---|---|
| discovery-server (Eureka) | 8761 | Annuaire des services (technique) |
| config-server | 8888 | Configuration centralisée (technique) |
| api-gateway | 8080 | Point d'entrée unique, routage, CORS (technique) |
| user-service | 8081 | Inscription, connexion, JWT, profils et centres d'intérêt (métier) |
| catalog-service | 8082 / 9090 | Livres, import CSV, REST, GraphQL, serveur gRPC (métier) |
| interaction-service | 8083 | Notes, favoris, vues, retours, recommandations enregistrées, statistiques (métier) |
| reco-service | 8084 | Calcul des recommandations (métier) |
| frontend (Angular) | 4200 | Interface web |

Chaque service métier possède sa base PostgreSQL (`userdb`, `catalogdb`, `interactiondb`). `reco-service` n'a pas de base :
les recommandations sont calculées à la demande.

## Technologies
- **Backend** : Spring Boot 4.2, Spring Cloud (Eureka, Gateway), Spring Data JPA, PostgreSQL, Java 17
- **REST** : CRUD du catalogue, authentification, interactions, recommandations
- **GraphQL** : recherche de livres (`catalog-service`, endpoint `/graphql`), utilisée par la page catalogue
- **gRPC** : `reco-service` récupère les livres de `catalog-service` (port 9090, contrat `catalog.proto`)
- **Frontend** : Angular (composants standalone, signals), 7 composants : login, book-list, book-detail,
  recommendations, favorites, admin-dashboard, admin-catalog
- **Sécurité** : mots de passe hachés (BCrypt), JWT émis à la connexion, guards Angular (connexion et rôle administrateur)
- **Multimédia** : couvertures de livres (images) dans le catalogue, le détail, les favoris et les recommandations
- **Données de test** : DataFaker (54 livres, 1 administrateur, 30 étudiants, environ 300 interactions)

## Modèle de recommandation (hybride)
Le score d'un livre est la somme de trois composantes :
1. **Filtrage par contenu** : poids par genre selon les notes, favoris et retours de l'étudiant, plus un bonus pour ses centres d'intérêt.
2. **Filtrage collaboratif** : similarité cosinus entre le profil de l'étudiant et celui des autres étudiants (10 voisins les plus proches).
3. **Modèle d'IA (embeddings)** : le modèle pré-entraîné `nomic-embed-text` (via Ollama, en local) transforme le texte de
   chaque livre en vecteur. Le profil de l'étudiant est la somme pondérée des vecteurs des livres avec lesquels il a interagi,
   et le livre est noté par similarité cosinus.

Si Ollama n'est pas lancé, la composante IA est ignorée et les deux autres continuent de fonctionner.
Le retour « me convient / non » est enregistré et pris en compte dès la recommandation suivante : un livre rejeté disparaît,
un livre accepté renforce son genre.

## Prérequis
- Java 17, Node.js, Angular CLI
- PostgreSQL (utilisateur `postgres`, bases `userdb`, `catalogdb`, `interactiondb` à créer)
- Facultatif, pour la composante IA : [Ollama](https://ollama.com/download) puis `ollama pull nomic-embed-text`

## Lancement (dans cet ordre)
1. `discovery-server`, puis `catalog-service`, `user-service`, `interaction-service`, `reco-service`, `api-gateway` :
   `cd <service>` puis `mvnw spring-boot:run`
2. Frontend : `cd frontend`, `npm install`, `ng serve`, puis ouvrir http://localhost:4200

Les données de test sont créées automatiquement au premier démarrage de chaque service.
Vérification : http://localhost:8761 doit afficher les services en statut UP.

## Comptes de test
- Administrateur : `admin@recoia.com` / `admin123`
- Étudiants : `etudiant1@univ.dz` à `etudiant30@univ.dz` / `1234`

## Fonctionnalités

### Étudiant
- Inscription avec centres d'intérêt, connexion, déconnexion
- Catalogue avec images, recherche (GraphQL) et filtre par genre
- Détail d'un livre : note de 1 à 5, ajout aux favoris
- Page « Mes favoris » (consultation et retrait)
- Page « Pour vous » : recommandations personnalisées, boutons « Me convient » / « Non »

### Administrateur
- Gestion du catalogue : ajout, modification, suppression, avec description et image
- Import d'un catalogue complet depuis un fichier CSV (`titre,auteur,genre,description,imageUrl`, exemple : `livres.csv`)
- Tableau de bord : livres les plus consultés, les plus mis en favoris, les plus recommandés,
  recommandations acceptées et rejetées

## Principaux endpoints (via la gateway, port 8080)
| Méthode | URL | Rôle |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | Inscription, connexion (renvoie le JWT) |
| GET | `/api/books`, `/api/books?q=mot`, `/api/books/{id}` | Catalogue, recherche, détail |
| POST, PUT, DELETE | `/api/books`, `/api/books/{id}` | Gestion du catalogue |
| POST | `/api/books/import` | Import CSV (form-data, clé `file`) |
| POST | `/graphql` | Recherche GraphQL |
| POST | `/api/interactions` | Note, favori, vue, retour |
| GET | `/api/interactions/user/{id}`, `/api/interactions/stats` | Historique, statistiques |
| GET | `/api/recommendations/{userId}` | Recommandations personnalisées |

## Limites connues
- Le JWT est émis par `user-service` mais n'est pas encore vérifié côté serveur (la gateway ne filtre pas) :
  la protection des pages repose sur les guards Angular.
- Le Config Server est déployé mais les services gardent leur configuration locale.
- La gateway route vers des adresses fixes (`localhost`) et non via Eureka.
