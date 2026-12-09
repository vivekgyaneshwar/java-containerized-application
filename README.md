# Northstar Private Wealth

A local-first wealth advisor workspace for organizing client relationships and viewing portfolio summaries. The Java/Spring Boot application stores client records in MongoDB and serves a responsive dashboard from the same origin.

## Run locally

Requirements: Java 21 or later, Maven, and Docker.

Start MongoDB (skip this if your local MongoDB container is already running on port `27017`):

```sh
docker network create wealth-management
docker run -d --name wealth-management-mongodb --restart unless-stopped \
  --network wealth-management \
  -p 127.0.0.1:27017:27017 \
  -v wealth-mongodb-data:/data/db \
  mongo:8
```

If the MongoDB container is already running on Docker's default network, attach it to the application network once:

```sh
docker network create wealth-management
docker network connect wealth-management wealth-management-mongodb
```

Run the application:

```sh
cd wealthmanagement
export WEALTH_USERNAME=advisor
read -s -p "Advisor password (minimum 12 characters): " WEALTH_PASSWORD
printf '\n'
export WEALTH_PASSWORD
mvn spring-boot:run
```

The dashboard and API use the advisor session login. JWT bearer-token validation is disabled for now; sending a bearer token does not authenticate API requests. Open [http://localhost:8080](http://localhost:8080) and sign in with the advisor credentials. The default MongoDB connection is `mongodb://localhost:27017/wealth_management`; override it with `MONGODB_URI` if your MongoDB container uses a different address or credentials.

## Run the application in Docker

From the repository root, build and run the application image:

```sh
docker build -t wealth-management:local ./wealthmanagement
```

Before running Docker, set the advisor credentials in the same shell. The password must be at least 12 characters:

```sh
export WEALTH_USERNAME=advisor
read -s -p "Advisor password (minimum 12 characters): " WEALTH_PASSWORD
printf '\n'
export WEALTH_PASSWORD
```

If an older app container is already running, replace it while leaving MongoDB untouched:

```sh
docker stop wealth-management-app
docker rm wealth-management-app
```

Then start the secured image:

```sh
docker run --rm --name wealth-management-app \
  --network wealth-management \
  -p 8080:8080 \
  -e WEALTH_USERNAME \
  -e WEALTH_PASSWORD \
  -e MONGODB_URI=mongodb://wealth-management-mongodb:27017/wealth_management \
  wealth-management:local
```

Open [http://localhost:8080](http://localhost:8080) and sign in. Stop the application with `Ctrl+C`.

To stop the optional MongoDB container:

```sh
docker network disconnect wealth-management wealth-management-mongodb
docker stop wealth-management-mongodb
docker network rm wealth-management
```

## Run on Minikube

Requirements: Minikube, `kubectl`, and a Minikube profile with at least 2 CPUs and 3 GiB of memory. The Kubernetes deployment runs the application and MongoDB in the `wealth-management` namespace; MongoDB data is stored in a persistent volume claim.

Start Minikube and build the application image directly into its image store:

```sh
minikube start --cpus=2 --memory=3072
minikube image build -t wealth-management:local ./wealthmanagement
kubectl create namespace wealth-management --dry-run=client -o yaml | kubectl apply -f -
```

In the same terminal, create the advisor credentials as a Kubernetes Secret. The password is entered without echo, must be at least 12 characters, and is piped to `kubectl` instead of included in its command-line arguments:

```sh
set -o pipefail
export WEALTH_USERNAME=advisor
printf "Advisor password (minimum 12 characters): "
read -s WEALTH_PASSWORD
printf '\n'
if [ "${#WEALTH_PASSWORD}" -lt 12 ]; then
  echo "Password must be at least 12 characters" >&2
  unset WEALTH_PASSWORD
  exit 1
fi
printf '%s' "$WEALTH_PASSWORD" | kubectl create secret generic wealth-management-credentials \
  --namespace wealth-management \
  --from-literal=username="$WEALTH_USERNAME" \
  --from-file=password=/dev/stdin \
  --dry-run=client -o yaml | kubectl apply -f -
unset WEALTH_PASSWORD
```

Apply the app and database resources:

```sh
kubectl apply -f k8s/minikube.yaml
```

Wait for both deployments, then open the app:

```sh
kubectl rollout status deployment/mongodb -n wealth-management
kubectl rollout status deployment/wealth-management-app -n wealth-management
minikube service wealth-management-app -n wealth-management
```

The last command opens the application URL in your browser. Sign in with the advisor username and password you set above. To check pods and logs:

```sh
kubectl get pods,services,pvc -n wealth-management
kubectl logs deployment/wealth-management-app -n wealth-management
```

Remove the Kubernetes resources when finished (this also removes the MongoDB PVC and its stored data):

```sh
kubectl delete namespace wealth-management
```

Client records are stored in the `clients` collection. The dashboard supports creating, searching, filtering, and removing client records. The API is available at `/api/dashboard` and `/api/clients`.

## Important

This prototype uses one advisor account configured through `WEALTH_USERNAME` and `WEALTH_PASSWORD`. API access uses the authenticated advisor session; JWT bearer-token validation is currently disabled. Session mutations use CSRF protection. It does not provide multi-user identity management, an audit trail, or encryption-at-rest setup. Use HTTPS and a managed secrets store when deploying beyond localhost. Do not enter real client or account information.
