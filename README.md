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
export JWT_ISSUER_URI='https://your-identity-provider/issuer'
export JWT_AUDIENCE='your-api-audience'
export JWT_REQUIRED_SCOPE=wealth.api
mvn spring-boot:run
```

Set the JWT issuer URI and audience to the exact values from your identity provider; the app fails to start if either is missing. The API accepts the dashboard advisor session or a bearer JWT whose signature, issuer, expiration, audience, and `wealth.api` scope are valid. Open [http://localhost:8080](http://localhost:8080) and sign in with the advisor credentials. The default MongoDB connection is `mongodb://localhost:27017/wealth_management`; override it with `MONGODB_URI` if your MongoDB container uses a different address or credentials.

JWTs are issued by your configured identity provider; this application validates tokens but does not issue them. A client with an access token can call the API with:

```sh
curl -H "Authorization: Bearer $ACCESS_TOKEN" http://localhost:8080/api/dashboard
```

The token's scope must include `wealth.api` (or the value configured by `JWT_REQUIRED_SCOPE`).

## Run the application in Docker

From the repository root, build and run the application image:

```sh
docker build -t wealth-management:local ./wealthmanagement
```

Before running Docker, set the advisor credentials and your identity-provider values in the same shell. Replace the issuer and audience examples with the exact values from your provider; do not leave them as placeholders. The password must be at least 12 characters:

```sh
export WEALTH_USERNAME=advisor
read -s -p "Advisor password (minimum 12 characters): " WEALTH_PASSWORD
printf '\n'
export WEALTH_PASSWORD
export JWT_ISSUER_URI='https://your-identity-provider/issuer'
export JWT_AUDIENCE='your-api-audience'
export JWT_REQUIRED_SCOPE=wealth.api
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
  -e JWT_ISSUER_URI \
  -e JWT_AUDIENCE \
  -e JWT_REQUIRED_SCOPE \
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

Client records are stored in the `clients` collection. The dashboard supports creating, searching, filtering, and removing client records. The API is available at `/api/dashboard` and `/api/clients`.

## Important

This prototype uses one advisor account configured through `WEALTH_USERNAME` and `WEALTH_PASSWORD`, plus OIDC/JWKS-backed JWT validation for API bearer tokens. JWTs must carry the configured issuer, API audience, and required scope. Session requests use CSRF protection; bearer-token requests are validated independently. It does not provide multi-user identity management, an audit trail, or encryption-at-rest setup. Use HTTPS and a managed secrets store when deploying beyond localhost. Do not enter real client or account information.
