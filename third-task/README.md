# Spring Framework #3.8 - Contacts

This is the contact list application written using Thymeleaf + Spring Boot Web + Spring Boot Data JDBC.
In the process, it was used PostgreSQL + Liquibase, Gradle and OpenJDK version 21.
Tests written via JUnit, MockMvc, Mockito and H2 Database Engine.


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
java -jar ./contact-list-$VERSION.jar
```

Powershell:
```powershell
java -jar .\contact-list-${VERSION}.jar
```


## Deploying

### Docker

#### Compose

You <u>should build the application on you host directly</u>. `docker-compose.yml` is not designed for building sources
in container.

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
docker build -t contacts-service .
```

##### Run temp container

Shell:
```shell
docker run \
  --name contacts-service \
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://internal.host:5432/postgres \
  --env SPRING_DATASOURCE_USERNAME=postgres \
  --env SPRING_DATASOURCE_PASSWORD=postgres \
  --publish 8080:8080 \
  --add-host internal.host:host-gateway \
  --detach \
  --rm \
  contacts-service
```

Powershell:
```powershell
docker run `
  --name contacts-service `
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://internal.host:5432/postgres `
  --env SPRING_DATASOURCE_USERNAME=postgres `
  --env SPRING_DATASOURCE_PASSWORD=postgres `
  --publish 8080:8080 `
  --add-host internal.host:host-gateway `
  --detach `
  --rm `
  contacts-service
```

Where `internal.host` is the internal IP address of the `localhost` within a container.

##### Create container and start it

Shell:
```shell
docker create \
  --name contacts-service \
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://internal.host:5432/postgres \
  --env SPRING_DATASOURCE_USERNAME=postgres \
  --env SPRING_DATASOURCE_PASSWORD=postgres \
  --publish 8080:8080 \
  --add-host internal.host:host-gateway \
  contacts-service

docker start contacts-service
```

Powershell:
```powershell
docker create `
  --name contacts-service `
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://internal.host:5432/postgres `
  --env SPRING_DATASOURCE_USERNAME=postgres `
  --env SPRING_DATASOURCE_PASSWORD=postgres `
  --publish 8080:8080 `
  --add-host internal.host:host-gateway `
  contacts-service

docker start contacts-service
```

Where `internal.host` is the internal IP address of the `localhost` within a container.

##### Stop the container

```shell
docker stop contacts-service
```

#### Running a PostgreSQL DBMS container only

You can run only a PostgreSQL container (without docker compose) along with a directly run `.jar` file.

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
  postgres:15-alpine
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
  postgres:15-alpine
```

##### Stop

```shell
docker stop postgres
```

## Usage

You can locate an index page by default address: `http://localhost:8080/`. The contact list management is carried out
using a GUI.

### Contact properties requirements

#### Firstname & Lastname

Both of names must contain at least one character. Acceptable characters: `a-z`, `A-Z`, `0-9`, `_`, `-`.
Length conditionally not limited, but default DB table constraint is 60 chars.
Examples:
* `Anna`
* `Dmitry-4`
* `Alexey-2_old`
* `-`

#### Email

An email address consists of several domain parts. These domain parts accept to use `a-z`, `0-9` and `-` characters,
and separated via dot (`.`) one. The email address must contain at least by one domain part on the left and on the right
beside the `@` symbol, then finish with top-level domain (according to these terms - another domain part). The number
of subdomain parts or address length is not conditionally limited, but default DB table constraint is 60 chars.
Examples:
* `sokolov@examplemail.org`
* `alex.morozoff34@examplemail.com`
* `a.b-4.c2.d.e@mail4life.f.g.h-9.xyz-aaa`

#### Phone number

A phone number must contain 11 digits and optional plus (`+`) character at the start position.
Examples:
* `+79623456789`
* `89298765432`


## Configure

You can use `in-memory` spring profile to force using an in-memory hashmap-based repository.

The default datasource configuration looks like this:
```yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver
```

A DB-table's creation and filling-in is carried out by the liquibase configuration. The table creating looks like:
```yml
changes:
  - createTable:
      tableName: contacts
      columns:
        - column:
            name: id
            type: UUID
            defaultValueComputed: gen_random_uuid()
            constraints:
              primaryKey: true
              nullable: false
        - column:
            name: firstname
            type: VARCHAR(60)
        - column:
            name: lastname
            type: VARCHAR(60)
        - column:
            name: email
            type: VARCHAR(60)
        - column:
            name: phone
            type: VARCHAR(12)
```

The `org.springframework.boot.autoconfigure.web.servlet.error.ErrorMvcAutoConfiguration`, which is responsible to render
errors through an MVC error controller was disabled because it does not provide a correct ModelAndView object when
emulating an endpoint response using MockMvc.

The server always includes path, message, exception and stacktrace on error. The default `server` configuration looks like:
```yml
server:
  error:
    include-path: always
    include-message: always
    include-exception: true
    include-stacktrace: always
  address: 0.0.0.0
  port: 8080
```
