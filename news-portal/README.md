# Spring Framework #4.10 - News Portal

This is the news portal application written using Spring Boot (Web + HATEOAS, Validation, AOP, Data JPA),
OpenAPI Docs and MapStruct.
In the process, it was used PostgreSQL + Liquibase, Gradle and OpenJDK version 21.


## Building

Shell:
```shell
./gradlew build \
&& cd ./build/libs
```

Powershell:
```powershell
.\gradlew.bat build `
&& cd .\build\libs
```


## Running

Shell:
```shell
java -jar ./news-portal-$VERSION.jar
```

Powershell:
```powershell
java -jar .\news-portal-${VERSION}.jar
```


## Deploying

### Docker

#### Compose

You <u>should build the application on you host directly</u>. `docker-compose.yml` is not designed for building sources
into container.

##### Up
```shell
docker-compose up --detach
```

##### Down
```shell
docker-compose down
```

#### Running the application container only

A PostgreSQL DBMS <u>should be run before this</u>.

##### Build image

You <u>should build the application on you host directly</u>. `Dockerfile` is not designed for building sources
in container.

```shell
docker build -t news-portal-service .
```

##### Run temp container

Shell:
```shell
docker run \
  --name news-portal-service \
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://internal.host:5432/postgres \
  --env SPRING_DATASOURCE_USERNAME=postgres \
  --env SPRING_DATASOURCE_PASSWORD=postgres \
  --publish 8080:8080 \
  --add-host internal.host:host-gateway \
  --detach \
  --rm \
  news-portal-service
```

Powershell:
```powershell
docker run `
  --name news-portal-service `
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://internal.host:5432/postgres `
  --env SPRING_DATASOURCE_USERNAME=postgres `
  --env SPRING_DATASOURCE_PASSWORD=postgres `
  --publish 8080:8080 `
  --add-host internal.host:host-gateway `
  --detach `
  --rm `
  news-portal-service
```

Where `internal.host` is the internal IP address of the `localhost` within a container.

##### Create container and start it

Shell:
```shell
docker create \
  --name news-portal-service \
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://internal.host:5432/postgres \
  --env SPRING_DATASOURCE_USERNAME=postgres \
  --env SPRING_DATASOURCE_PASSWORD=postgres \
  --publish 8080:8080 \
  --add-host internal.host:host-gateway \
  news-portal-service

docker start news-portal-service
```

Powershell:
```powershell
docker create `
  --name news-portal-service `
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://internal.host:5432/postgres `
  --env SPRING_DATASOURCE_USERNAME=postgres `
  --env SPRING_DATASOURCE_PASSWORD=postgres `
  --publish 8080:8080 `
  --add-host internal.host:host-gateway `
  news-portal-service

docker start news-portal-service
```

Where `internal.host` is the internal IP address of the `localhost` within a container.

##### Stop the container

```shell
docker stop news-portal-service
```

#### Running a PostgreSQL DBMS container only

You can run only a PostgreSQL container (without docker compose) along with a directly run the application `.jar` file.

##### Run

Shell:
```shell
docker run \
  --name postgres \
  --env POSTGRES_USER=postgres \
  --env POSTGRES_PASSWORD=postgres \
  --publish 5432:5432 \
  --detach \
  --rm \
  postgres:17.4-alpine
```

Powershell:
```powershell
docker run `
  --name postgres `
  --env POSTGRES_USER=postgres `
  --env POSTGRES_PASSWORD=postgres `
  --publish 5432:5432 `
  --detach `
  --rm `
  postgres:17.4-alpine
```

##### Stop

```shell
docker stop postgres
```

## Usage

In accordance with OpenAPI Docs. You can locate it in `http://localhost:8080/swagger-ui/index.html`. Note that, user
auth token assumed to transfer into request body, <u>it is violated the HTTP specification</u>, therefore swagger throws
`TypeError: Failed to execute 'fetch' on 'Window': Request with GET/HEAD method cannot have body`.


## Configure

You can locate the default application config in [`application.yml`](src/main/resources/application.yml). <p />
Relations of DBMS tables:
```
  ┌────────┐
  │comments│
  └┬─┬─────┘
   │┌▽───────────┐
   ││    news    │
   │└┬──────────┬┘
   │┌▽─────────┐│
   ││categories││
   │└──────────┘│
  ┌▽────────────▽─┐
  │     users     │
  └△──────────────┘
  ┌┴───────────────┐
  │user_auth_tokens│
  └────────────────┘
```
Any `─▷` refers to table's primary key.
