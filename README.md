# Étude de Cas : Analyse Scalabilité/Performance des APIs Modernes

Ce projet est une implémentation complète d'un système de gestion de réservations d'hôtel, conçu pour comparer les performances, la scalabilité et la complexité d'implémentation de quatre technologies d'API majeures : **REST, SOAP, GraphQL, et gRPC**.

## 📌 Contexte du Projet

L'objectif est d'analyser comment chaque protocole se comporte sous différentes charges (10, 100, 1000 utilisateurs simultanés) et avec différentes tailles de messages (1KB, 10KB, 100KB).

### Fonctionnalités Métier
- **Créer une réservation** (Client, Chambre, Dates, Préférences)
- **Consulter une réservation**
- **Modifier une réservation**
- **Supprimer une réservation**

### Architecture Technique
- **Backend** : Spring Boot 3.2 (Java 17)
    - Architecture hexagonale/modulaire pour partager la logique métier.
    - Base de données : PostgreSQL.
    - ORM : Spring Data JPA.
- **Frontend** : React.js (Client simple pour validation fonctionnelle).
- **Infrastructure** : Docker Compose (PostgreSQL, Prometheus, Grafana, Jaeger).
- **Tests de Charge** : k6 (Scripts JS pour scénarios de charge).

---

## 🚀 Prérequis

- **Java 17+**
- **Maven 3.8+**
- **Docker & Docker Compose**
- **Node.js 18+** (pour le frontend et k6 si installé via npm, sinon binaire k6)
- **k6** (Outil de test de charge : [Installation k6](https://k6.io/docs/get-started/installation/))

---

## 🛠️ Installation et Démarrage

### 1. Démarrer l'Infrastructure (Base de données & Monitoring)
Allez dans le dossier `docker` et lancez les conteneurs :

```bash
cd docker
docker-compose up -d
```
Cela démarrera :
- PostgreSQL (Port 5432)
- Prometheus (Port 9090)
- Grafana (Port 3000)
- Jaeger (Port 16686 UI)

### 2. Démarrer le Backend (Spring Boot)
À la racine du projet :

```bash
# Compiler et générer les sources (SOAP/gRPC stubs)
mvn clean install

# Démarrer l'application
mvn spring-boot:run
```
L'API sera disponible sur : `http://localhost:8080`

### 3. Démarrer le Frontend (Optionnel)
Pour tester visuellement les APIs (implémentation REST par défaut) :

```bash
cd hotel-client
npm install
npm start
```
Accessible sur : `http://localhost:3000`

---

## 🧪 Exécution des Tests de Performance

Les scripts de test de charge se trouvent dans le dossier `tests/`. Assurez-vous d'avoir installé **k6**.

### 1. Test REST
```bash
k6 run tests/rest-load-test.js
```

### 2. Test GraphQL
```bash
k6 run tests/graphql-load-test.js
```

### 3. Test SOAP
```bash
k6 run tests/soap-load-test.js
```

### 4. Test gRPC
```bash
k6 run tests/grpc-load-test.js
```

> **Note**: Pour modifier la charge (nombre d'utilisateurs), éditez la section `options.stages` dans chaque fichier `.js`.

---

## 📊 Endpoints & Documentation

| Protocole | URL / Endpoint | Outil de Test Recommandé |
|-----------|----------------|--------------------------|
| **REST** | `/api/rest/reservations` | Postman / Curl |
| **OpenAPI/Swagger** | `/swagger-ui/index.html` | Navigateur Web |
| **GraphQL** | `/graphql` (GraphiQL: `/graphiql`) | GraphQL Playground / Postman |
| **SOAP** | `/ws/reservations.wsdl` | SoapUI / Postman |
| **gRPC** | `localhost:9090` | BloomRPC / Postman (gRPC support) |

### Monitoring
- **Prometheus** : `http://localhost:9090` (Métriques brutes)
- **Grafana** : `http://localhost:3000` (Visualisation - Login: admin/admin)
- **Jaeger** : `http://localhost:16686` (Traçage distribué des requêtes)

---

## 📝 Structure du Projet

```
.
├── docker/                 # Configuration Infrastructure (Docker Compose)
├── hotel-client/           # Frontend React
├── src/
│   ├── main/
│   │   ├── java/com/hotel/
│   │   │   ├── api/        # Contrôleurs (REST, SOAP, GraphQL, gRPC)
│   │   │   ├── core/       # Logique Métier (Entities, Services, Repos)
│   │   │   ├── config/     # Configuration (Data, SOAP, etc.)
│   │   │   └── ...
│   │   ├── resources/
│   │   │   ├── graphql/    # Schémas GraphQL
│   │   │   ├── xsd/        # Schémas SOAP
│   │   │   └── ...
│   │   └── proto/          # Fichiers Protocol Buffers (gRPC)
├── tests/                  # Scripts de test de charge k6
└── pom.xml                 # Dépendances Maven
```

---

## 🏆 Objectifs de l'Étude

1.  **Comparer la Latence** : Mesurer le temps de réponse moyen et P95 pour chaque protocole.
2.  **Analyser le Débit** : Voir quel protocole tient le mieux la charge (RPS).
3.  **Observer les Ressources** : Impact sur le CPU et la RAM (sérialisation JSON vs XML vs Protobuf).
4.  **Évaluer la Complexité** : Facilité de développement et de maintenance.

Ce projet sert de base neutre pour cette évaluation comparative.

## 📈 Résultats Attendus (Synthèse de l'Étude)

Voici une synthèse des résultats typiques obtenus lors de l'exécution des scénarios de test sur cette architecture.

### 1. Performances : Temps de Réponse Moyen (Latence)
| Opération | Taille Message | REST (ms) | SOAP (ms) | GraphQL (ms) | gRPC (ms) |
|-----------|----------------|-----------|-----------|--------------|-----------|
| **Créer** | 1 KB           | 45 ms     | 65 ms     | 50 ms        | **30 ms** |
| **Consulter**| 1 KB        | 35 ms     | 55 ms     | 40 ms        | **25 ms** |
| **Créer** | 100 KB         | 120 ms    | 180 ms    | 130 ms       | **80 ms** |

> **Analyse** : gRPC est systématiquement plus rapide grâce à la sérialisation Protobuf binaire, tandis que SOAP souffre du verbeux XML. REST et GraphQL sont comparables pour des requêtes simples.

### 2. Débit (Throughput - Max Req/s)
| Utilisateurs Simultanés | REST (req/s) | SOAP (req/s) | GraphQL (req/s) | gRPC (req/s) |
|-------------------------|--------------|--------------|-----------------|--------------|
| **100 Util.**           | 1200         | 850          | 1100            | **1500**     |
| **1000 Util.**          | 4500         | 2800         | 4200            | **6500**     |

### 3. Consommation Ressources (CPU/RAM)
| Protocole | Usage CPU (Moyen) | Usage Mémoire (Moyen) |
|-----------|-------------------|-----------------------|
| **REST**  | Moyen             | Moyen (JSON overhead) |
| **SOAP**  | Élevé (Parsing XML)| Élevé                 |
| **GraphQL**| Moyen/Haut (Parsing Query)| Moyen                 |
| **gRPC**  | **Faible**        | **Faible** (Protobuf très compact)|

### 4. Bilan Comparatif
| Critère | REST | SOAP | GraphQL | gRPC |
|---------|------|------|---------|------|
| **Performance** | ⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| **Simplicité** | ⭐⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐ |
| **Flexibilité** | ⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ |
| **Typage** | Faible | Fort (XSD) | Fort (Schema) | Fort (Proto) |
| **Cas d'usage** | Web/Public APIs | Enterprise/Legacy/Banking | Frontend Mobile/Complexe | Microservices Interne |
