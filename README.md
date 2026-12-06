# Northstar Private Wealth

A local-first wealth advisor workspace for organizing client relationships and viewing portfolio summaries. The Java/Spring Boot application stores client records in MongoDB and serves a responsive dashboard from the same origin.

## Run locally

Requirements: Java 21 or later, Maven, and Docker.

Start MongoDB (skip this if your local MongoDB container is already running on port `27017`):

```sh
docker run -d --name wealth-management-mongodb --restart unless-stopped \
  -p 127.0.0.1:27017:27017 \
  -v wealth-mongodb-data:/data/db \
  mongo:8
```

Run the application:

```sh
cd wealthmanagement
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). The default connection is `mongodb://localhost:27017/wealth_management`; override it with `MONGODB_URI` if your MongoDB container uses a different address or credentials.

To stop the optional MongoDB container:

```sh
docker stop wealth-management-mongodb
```

Client records are stored in the `clients` collection. The dashboard supports creating, searching, filtering, and removing client records. The API is available at `/api/dashboard` and `/api/clients`.

## Important

This is a local prototype, not a production financial application. It has no authentication, authorization, encryption-at-rest setup, audit trail, or investment/trading integrations. Use fictional data only; do not enter real client or account information.
