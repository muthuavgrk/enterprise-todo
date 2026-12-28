# Enterprise Todo API: Spring Boot + PostgreSQL + Docker + Kubernetes

A runnable learning project: Java 21, Spring Boot 3.5.8, Maven, Spring Data JPA, Flyway, Actuator, PostgreSQL, Docker Compose, and Kind.

## Prerequisites

Java 21, Maven 3.9+, Docker Engine/Desktop, kubectl and Kind. Docker must be running. Commands below assume a Bash-compatible shell. This repository does not bundle a Maven wrapper; use installed `mvn`.

## 1. Build and test

```bash
mvn clean verify
```

## 2. Run with Docker Compose

```bash
docker compose up --build -d
docker compose ps
curl http://localhost:8080/actuator/health
```

Docker Compose persists PostgreSQL data in `postgres_data`. For local learning only, the default database password is `localdevpassword`. Set `DB_PASSWORD` in your shell or an untracked `.env` to change it.

## 3. API calls

```bash
curl -i -X POST http://localhost:8080/api/todos -H 'Content-Type: application/json' -d '{"title":"Learn Kubernetes","description":"Deploy locally","completed":false}'
curl http://localhost:8080/api/todos
curl http://localhost:8080/api/todos/1
curl -X PUT http://localhost:8080/api/todos/1 -H 'Content-Type: application/json' -d '{"title":"Updated","description":"Changed","completed":false}'
curl -X PATCH http://localhost:8080/api/todos/1/complete
curl -i -X DELETE http://localhost:8080/api/todos/1
```

The list endpoint returns a Spring Data Page; use `?page=0&size=10&sort=id,desc` to paginate. Validation errors return HTTP 400; missing todos return HTTP 404.

## 4. Deploy on Kind

Stop Compose first to free local port 8080:

```bash
docker compose down
kind create cluster --name todo-cluster --config kind-config.yaml
mvn clean package
docker build -t todo-service:v1 .
kind load docker-image todo-service:v1 --name todo-cluster
kubectl apply -f k8s/namespace.yaml
```

Create the Kubernetes Secret without storing credentials in Git. Change the password before using any shared environment:

```bash
kubectl -n todo-app create secret generic todo-db-secret \
  --from-literal=username=todouser \
  --from-literal=password=localdevpassword
kubectl apply -f k8s/postgres.yaml
kubectl -n todo-app rollout status statefulset/postgres --timeout=180s
kubectl apply -f k8s/app.yaml
kubectl -n todo-app rollout status deployment/todo-service --timeout=180s
kubectl -n todo-app get pods,svc,pvc
kubectl -n todo-app port-forward svc/todo-service 8080:8080
```

Keep the port-forward command running in its terminal and run API curl commands in another terminal. The database PVC requires a default StorageClass. Kind normally provides local-path storage; check with `kubectl get storageclass`. The single-node database is for local education, not production high availability.

## 5. Operations exercises

```bash
kubectl -n todo-app logs deployment/todo-service --tail=100
kubectl -n todo-app get events --sort-by=.metadata.creationTimestamp
kubectl -n todo-app scale deployment/todo-service --replicas=3
# After editing code:
mvn clean package
docker build -t todo-service:v2 .
kind load docker-image todo-service:v2 --name todo-cluster
kubectl -n todo-app set image deployment/todo-service todo-service=todo-service:v2
kubectl -n todo-app rollout status deployment/todo-service
kubectl -n todo-app rollout undo deployment/todo-service
```

## 6. Cleanup

```bash
kind delete cluster --name todo-cluster
# If Compose was used:
docker compose down -v
```

## Notes and next improvements

- The Maven test suite currently includes unit tests; add Testcontainers PostgreSQL integration tests to validate Flyway and HTTP behavior end-to-end.
- The project is intended for local learning. For production, add authenticated APIs, TLS/Ingress, external secrets management, managed/HA database, backups, CI/CD, vulnerability scanning, PodDisruptionBudget, network policies and observability.
- No credentials are committed in Kubernetes manifests. Kubernetes Secrets are not automatically encrypted at rest unless configured accordingly.
- For safer concurrency control in client-facing APIs, add conditional updates (`If-Match`) in addition to JPA `@Version`.
