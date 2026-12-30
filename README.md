# tasks-api

API REST de gestion de tâches en Java Spring Boot.
Elle peut simuler une panne, et Kubernetes la redémarre automatiquement (self-healing).

Projet réalisé par Roudeyna Bouznif et Mouna Bensmida.

## Prérequis
JDK 17, Maven, Docker Desktop, minikube et kubectl.

## Lancer en local
```bash
mvn spring-boot:run
```
API : http://localhost:8089/api/tasks

## Lancer les tests
```bash
mvn test
```

## Docker
```bash
docker run --rm -p 8089:8080 mounasmida/tasks-api:1.0
```

## Monitoring avec Docker Compose
```bash
docker compose up --build
```
| Outil | Adresse |
| --- | --- |
| Prometheus | http://localhost:9090 |
| Grafana (admin / admin) | http://localhost:3000 |
| Jaeger | http://localhost:16686 |

Dans Grafana, ajouter la source Prometheus `http://prometheus:9090`, puis importer `monitoring/dashboard.json`.

## Kubernetes
```bash
minikube start --driver=docker
docker build -t tasks-api:1.0 .
minikube image load tasks-api:1.0
kubectl apply -f k8s/
kubectl port-forward service/tasks-api 8089:8080
```

## Démo self-healing
```bash
kubectl get pods -w
curl -X POST http://localhost:8089/chaos/crash
```
La colonne RESTARTS passe à 1.

## Exemples d'API (Git Bash)
```bash
curl http://localhost:8089/api/tasks
curl -X POST http://localhost:8089/api/tasks -H "Content-Type: application/json" -d '{"title":"test","done":false}'
curl -X PUT http://localhost:8089/api/tasks/1 -H "Content-Type: application/json" -d '{"title":"test","done":true}'
curl -X DELETE http://localhost:8089/api/tasks/1
```

## Limite
Les tâches sont en mémoire : elles sont perdues au redémarrage.