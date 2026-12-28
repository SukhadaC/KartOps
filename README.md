# KartOps

KartOps is a small Kubernetes-based microservice application, built to demonstrate a complete DevOps delivery flow: **Spring Boot → Docker → GitHub Actions → GitHub Container Registry → Helm → Kubernetes (Minikube)**.

The application is intentionally tiny. The delivery pipeline, the packaging and the environment setup are the project.

---

## Architecture

![KartOps architecture](docs/kartops-architecture.png)

Two Spring Boot services run in a Minikube cluster, with one namespace per environment (`dev`, `staging`, `prod`). Each namespace gets its own Helm release of the same chart, with environment-specific values.

| Service | Purpose |
|---|---|
| **product-service** | Lists products and returns a single product by its ID |
| **order-service** | Accepts an order (`productId`, `quantity`), fetches the product and its price from product-service over HTTP, and returns an order summary with the total |

The services have no shared database and no shared code. They communicate only through HTTP calls. Inside the cluster, order-service reaches product-service through its Kubernetes Service DNS name, passed in as the `PRODUCT_SERVICE_URL` environment variable.

---

## The services

Both services use the `/kartops` path prefix.

| Service | Port | Endpoint | Description |
|---|---|---|---|
| product-service | 8081 | `GET /kartops/products` | List all products |
| product-service | 8081 | `GET /kartops/products/{id}` | Get one product |
| order-service | 8082 | `POST /kartops/orders` | Create an order |

Both expose Spring Boot Actuator health endpoints, which Kubernetes uses for liveness and readiness probes.

**Place an order**

```bash
curl -X POST http://localhost:8082/kartops/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 2, "quantity": 3}'
```

Illustrative response (the exact fields come from the code):

```json
{
  "productId": 2,
  "productName": "Wireless Mouse",
  "quantity": 3,
  "unitPrice": 29.50,
  "total": 88.50
}
```

**Failure behaviour**

| Situation | order-service responds |
|---|---|
| Unknown product ID | `404` |
| Invalid quantity or missing product ID | `400` |
| product-service stopped or unreachable | `503` |

---

## CI/CD

![KartOps CI/CD pipeline](docs/kartops-pipeline.svg)

Pipelines are defined with **GitHub Actions** in `.github/workflows/`:

| File | Role |
|---|---|
| `ci.yml` | The entire CI/CD workflow for both the services |
| `commonDeployment.yml` | The action file where the actual deployment pipeline is written and is reused in ci.yml file with env-specific values|


### Stages

1. **Detect Change:** a `paths` filter on the /product, /order and .github/workflows/**, so a change to one component triggers the next jobs.
2. **Test:** `mvn test` on a Self-hosted runner, with the Maven cache and the surefire reports uploaded as artifacts.
3. **Build Image:** `docker build` with a multi-stage Dockerfile.
4. **Scan:** [Trivy](https://github.com/aquasecurity/trivy) scans the built image and fails the run on any CRITICAL vulnerability that has a fix.
5. **Push Image:** pushes to GitHub Container Registry (`ghcr.io`), on pushes to `master` only. Pull requests stop after the scan.
6. **Deploy:** a **self-hosted runner** installed on the server that runs Minikube performs `helm upgrade --install --atomic` into the target namespace. The runner polls GitHub over outbound HTTPS, so the cluster never has to be exposed to the internet.

### Key decisions

| Decision | Reason |
|---|---|
| Image tag = short commit SHA, never `latest` | Every running image traces back to exactly one commit, and rollbacks have a fixed target |
| Scan before push | A vulnerable image never reaches the registry |
| Build, scan and push in one job | GitHub-hosted runners are fresh VMs, so an image built in one job does not exist in the next |
| Reusable workflow | Test, build, scan and push logic is written once and reused by both services |
| Self-hosted runner for deploy | GitHub's runners cannot reach a cluster that lives on a private machine |
| `--atomic` on `helm upgrade` | A failed rollout is rolled back automatically |

---

## Kubernetes and Helm

The `helm/kartops` chart deploys both services:

- a **Deployment** and a **ClusterIP Service** per service
- an optional **Ingress** (NGINX) that routes `<env>.kartops.local` to the right namespace
- **liveness and readiness probes** against the Actuator endpoints
- **resource requests and limits** on every container
- containers that run as a **non-root user**

Defaults live in `values.yaml`. Per-environment overrides live in `values-dev.yaml`, `values-staging.yaml` and `values-prod.yaml` (replicas, log level, resources, ingress host). The image tag is supplied by the pipeline at deploy time.

| | dev | staging | prod |
|---|---|---|---|
| Replicas per service | 1 | 2 | 3 |
| Memory limit | 256Mi | 256Mi | 1Gi |

Replica counts are kept small so all three environments fit on one Minikube node. A real production setup would use its own cluster and more replicas.

---

## Repository layout

```
kartops/
├── .github/workflows/        # GitHub Actions pipelines
│   ├── service-ci.yml
│   ├── product-service.yml
│   └── order-service.yml
├── product-service/          # Spring Boot app, Dockerfile, tests
├── order-service/            # Spring Boot app, Dockerfile, tests
├── helm/kartops/             # Helm chart and per-environment values
├── docs/                     # architecture and pipeline diagrams
├── docker-compose.yml        # local smoke test of both images
└── README.md
```

---

## Run it locally

Requirements: JDK 17, Maven 3.9+, Docker.

### Option 1: with Maven

```bash
# terminal 1
cd product-service && mvn spring-boot:run

# terminal 2
cd order-service && mvn spring-boot:run
```

### Option 2: with Docker Compose

```bash
docker compose up --build
```

Then:

```bash
curl http://localhost:8081/kartops/products
curl -X POST http://localhost:8082/kartops/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 2, "quantity": 3}'
```

To see the failure case, stop product-service and place an order again. You should get a `503`.

### Run the tests

```bash
cd product-service && mvn test
cd ../order-service && mvn test
```

The order-service tests mock the call to product-service, so no running backend is needed.

---

## Deploy to Minikube

Requirements: Minikube, `kubectl`, Helm, and the NGINX ingress addon if you use the Ingress (`minikube addons enable ingress`).

```bash
# render the manifests first and read them
helm template kartops helm/kartops -f helm/kartops/values-dev.yaml

# install into a namespace
helm upgrade --install kartops helm/kartops \
  --namespace dev --create-namespace \
  -f helm/kartops/values-dev.yaml

# check
kubectl get pods,svc -n dev
```

Set the image tag for each service as defined in `values.yaml` (the pipeline passes the commit SHA). Repeat with `--namespace staging` / `prod` and the matching values file for the other environments.

**Reach the app from your machine.** Services are `ClusterIP`, so they are only reachable inside the cluster. Use a port-forward for testing:

```bash
kubectl port-forward -n dev svc/<order-service-name> 8082:8082
curl -X POST http://localhost:8082/kartops/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 2, "quantity": 3}'
```

**Pulling private images.** If the repo and its packages are private, create an image pull secret from a token with `read:packages` and reference it from the chart's `imagePullSecrets`. If the repo and packages are public, no secret is needed.

**Roll back:**

```bash
helm history kartops -n dev
helm rollback kartops <revision> -n dev
```

---

## Troubleshooting notes

Problems hit while building this project, and what they meant.

| Symptom | Cause | Fix |
|---|---|---|
| order-service returns `503` in Docker | `PRODUCT_SERVICE_URL` pointed at `localhost`, which inside a container is the container itself | Use the Compose service name (or the Kubernetes Service name) as the host |
| `curl` to a Service name from WSL fails, but works from inside a pod | A `ClusterIP` Service and cluster DNS exist only inside the cluster | Use `kubectl port-forward`, a NodePort via `minikube service`, or the Ingress |
| Pod restarts in a loop right after deploy | Probe path or timing does not match the app (for example the context path is missing) | Check the real Actuator URL with `curl`, then fix the probe path and `initialDelaySeconds` |
| `ImagePullBackOff` | Private registry without credentials, or a wrong image tag | Create the pull secret and verify the tag exists in `ghcr.io` |
| Trivy fails the pipeline | A CRITICAL CVE with a fix exists in the base image | Move to a newer base image tag |

---

## Tech stack

Java 17 · Spring Boot · Maven · Docker (multi-stage, non-root) · Docker Compose · GitHub Actions · GitHub Container Registry · Trivy · Helm · Kubernetes (Minikube) · NGINX Ingress

---



## Possible next steps

- Move from `helm upgrade` in a pipeline to GitOps with Argo CD
- Replace the self-hosted runner with the GitHub Actions Runner Controller on Kubernetes
