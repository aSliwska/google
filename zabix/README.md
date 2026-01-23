# Żabix by JKawka and ASliwska

Żabix is an REST API for a card collecting game about frogs that implements a microservice architecture.

Features include:
- Creating an account and logging into the service
- JWT authorization with a role-based permission system
    - USER - player of Żabix 
    - ADMIN - super-user who can do everything
    - AUTOMATION - an account for communication between microservices, has access to some endpoints that are not available to the USER role
- Managing your account
- Adding new frogs to the database and uploading their pictures via the API to an AWS bucket
- Voting for the best frogs and viewing their rankings
- Collecting cards with frogs by generating them daily
- Gifting your cards to other users
- Monitoring system for API administrators

Microservices have been written using Java and Spring with Maven and are deployed as Docker containers. PostgreSQL and AWS S3 are used for data storage. Grafana, Prometheus and Loki are used for monitoring. Postman and OpenAPI Docs have been used for documenting purposes and during API development. Unit, integration and sanity tests have been written using JUnit 5, Mockito, AssertJ and TestContainers.

## Server endpoints (all start with `/api`):

- `/actuator/health` - server health
- `/actuator/httpexchanges` - request trace (last 100)
- `/actuator/prometheus` - information for Prometheus
- `/swagger-ui/index.html` - OpenAPI endpoint docs

### User:
- GET `/user` - Search users.
  - query parameters:
    - page (required) - Page number
      - example: 0
    - nameSubstring - Name substring
      - example: sys
  - authorization: none
  - responses:
    - 200 - Success
      - content: [{'id': 'integer', 'name': 'string', 'email': 'string', 'lastCardGenerationTime': 'string', 'lastVoteTime': 'string', 'userRole': 'string'}]
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
- POST `/user` - Create a user.
  - authorization: none
  - request body (required): {'email': 'string', 'name': 'string', 'password': 'string'}
  - responses:
    - 200 - Success
      - content: {'id': 'integer', 'name': 'string', 'email': 'string', 'lastCardGenerationTime': 'string', 'lastVoteTime': 'string', 'userRole': 'string'}
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 409 - User with given email already exists.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 422 - Username cannot be null or blank and password must not be null and have at least 8 characters.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}

- POST `/user/login` - Login a user.
  - authorization: basic
  - responses:
    - 200 - Success
      - content: {'jwt': 'string', 'user': {'id': 'integer', 'name': 'string', 'email': 'string', 'lastCardGenerationTime': 'string', 'lastVoteTime': 'string', 'userRole': 'string'}}
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 401 - Missing authorization header or bad login credentials.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 404 - User with given email doesn't exist.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}

- GET `/user/{userId}` - Get user by ID.
  - authorization: none
  - responses:
    - 200 - Success
      - content: {'id': 'integer', 'name': 'string', 'email': 'string', 'lastCardGenerationTime': 'string', 'lastVoteTime': 'string', 'userRole': 'string'}
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 404 - User with given ID doesn't exist.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
- DELETE `/user/{userId}` - Remove a user and all their cards.
  - authorization: jwt
  - responses:
    - 200 - Success
      - content: integer
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 401 - Unauthenticated
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 403 - Only resource owners permitted.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 404 - User with given ID doesn't exist.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 504 - Couldn't connect to card service to delete user's cards.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
- PATCH `/user/{userId}` - Change a name of a user.
  - authorization: jwt
  - request body (required): {'newName': 'string'}
  - responses:
    - 200 - Success
      - content: {'id': 'integer', 'name': 'string', 'email': 'string', 'lastCardGenerationTime': 'string', 'lastVoteTime': 'string', 'userRole': 'string'}
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 401 - Unauthenticated
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 403 - Only resource owners permitted.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 404 - User with given ID doesn't exist.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 422 - New username cannot be null or blank.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}

- PATCH `/user/{userId}/voteTime` - Change last vote timestamp of a user.
  - authorization: jwt
  - request body (required): {'newTime': 'string'}
  - responses:
    - 200 - Success
      - content: {'id': 'integer', 'name': 'string', 'email': 'string', 'lastCardGenerationTime': 'string', 'lastVoteTime': 'string', 'userRole': 'string'}
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 401 - Unauthenticated
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 403 - Only AUTOMATION users permitted
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 404 - User with given ID doesn't exist.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}

- PATCH `/user/{userId}/cardGenerationTime` - Change last card generation timestamp of a user.
  - authorization: jwt
  - request body (required): {'newTime': 'string'}
  - responses:
    - 200 - Success
      - content: {'id': 'integer', 'name': 'string', 'email': 'string', 'lastCardGenerationTime': 'string', 'lastVoteTime': 'string', 'userRole': 'string'}
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 401 - Unauthenticated
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 403 - Only AUTOMATION users permitted
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 404 - User with given ID doesn't exist.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}

- GET `/user/throw-error` - Throw an error for a demo.
  - authorization: none
  - responses:
    - 500 - Error for testing purposes.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}

### Card:
- GET `/card` - Search cards.
  - query parameters:
    - page (required) - Page number
      - example: 0
    - frogId - Frog ID
      - example: 1
    - userId - User ID
      - example: 3
  - authorization: none
  - responses:
    - 200 - Success
      - content: [{'id': 'integer', 'frogId': 'integer', 'appuserId': 'integer', 'timeOfCreation': 'string'}]
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
- POST `/card` - Generate cards for a user.
  - authorization: jwt
  - responses:
    - 200 - Success
      - content: [{'id': 'integer', 'frogId': 'integer', 'appuserId': 'integer', 'timeOfCreation': 'string'}]
    - 401 - Unauthenticated
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 429 - Cannot generate cards more than once a day.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 504 - Couldn't connect to another service.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
- DELETE `/card` - Remove all cards that belong to a user.
  - query parameters:
    - userId (required) - User ID whose cards should be deleted
      - example: 3
  - authorization: jwt
  - responses:
    - 200 - Success
      - content: integer
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 401 - Unauthenticated
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 403 - Only AUTOMATION users permitted.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}

- GET `/card/{cardId}` - Get card by ID.
  - authorization: none
  - responses:
    - 200 - Success
      - content: {'id': 'integer', 'frogId': 'integer', 'appuserId': 'integer', 'timeOfCreation': 'string'}
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 404 - Card with given ID doesn't exist.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
- DELETE `/card/{cardId}` - Remove a card.
  - authorization: jwt
  - responses:
    - 200 - Success
      - content: integer
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 401 - Unauthenticated
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 403 - Only resource owners permitted.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 404 - Card with given ID doesn't exist.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
- PATCH `/card/{cardId}` - Change the owner of a card.
  - authorization: jwt
  - request body (required): {'userId': 'integer'}
  - responses:
    - 200 - Success
      - content: {'id': 'integer', 'frogId': 'integer', 'appuserId': 'integer', 'timeOfCreation': 'string'}
    - 400 - Bad input
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 401 - Unauthenticated
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 403 - Only resource owners permitted.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}
    - 404 - User or card with given ID doesn't exist.
      - content: {'type': 'string', 'title': 'string', 'status': 'integer', 'detail': 'string', 'instance': 'string'}


## Useful links:

- /user prometheus endpoint: http://localhost:8221/api/actuator/prometheus (internally via docker: http://zabix-service-user:8443/api/actuator/prometheus)
- /card prometheus endpoint: http://localhost:8222/api/actuator/prometheus (internally: http://zabix-service-card:8443/api/actuator/prometheus)
- /frog prometheus endpoint: http://localhost:8223/api/actuator/prometheus (internally: http://zabix-service-frog:8443/api/actuator/prometheus)
- prometheus UI: http://localhost:9090 (internally: http://zabix-prometheus:9090)
- grafana UI: http://localhost:3000


## Commands:

### Run all databases:
```sh
cd microservices
docker compose -f databases-compose.local.yml up
```

### Run observability stack
```sh
cd microservices
```
```sh
docker compose -f observability-compose.yml up
```

### Run a microservice (dev environment):
```sh
cd microservices/$MICROSERVICE_NAME
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=development" -Dmaven.test.skip
```

### Run a microservice (production environment):
```sh
cd microservices/$MICROSERVICE_NAME
docker compose -f docker-compose.yml up --build
```

### Run tests:
```sh
cd microservices/$MICROSERVICE_NAME
mvn test -Dtest=com.allegro.zabix.**.*Tests
```

___

### Default ports:
- database: 5432 -> 555x
- local server: 822x
- deployed server: 8443 -> 822x
- adminer: 8080 -> 8888
- wiremock: 833x (x is of the emulated microservice)

### Microservice port endings (x):
- user: 1
- card: 2
- frog: 3

### List of configurable environment variables:

`microservices` folder .env:
```
ZABIX_USER_POSTGRES_PASSWORD="****"
ZABIX_CARD_POSTGRES_PASSWORD="****"
ZABIX_FROG_POSTGRES_PASSWORD="****"
ZABIX_USER_DATABASE_PORT=5551
ZABIX_CARD_DATABASE_PORT=5552
ZABIX_FROG_DATABASE_PORT=5553
ZABIX_ADMINER_PORT=8888
ZABIX_USER_SERVICE_PORT=8221
ZABIX_CARD_SERVICE_PORT=8222
ZABIX_FROG_SERVICE_PORT=8223

ZABIX_GRAFANA_PASSWORD="****"
ZABIX_PROMETHEUS_PORT=9090
ZABIX_LOKI_PORT=3100
ZABIX_GRAFANA_PORT=3000
```

`microservices/user` folder .env:
```
HOSTNAME=http://localhost:8221
ZABIX_CARD_SERVICE_URL=http://zabix-microservice-card:8443
ZABIX_USER_SERVICE_PORT=8221
ZABIX_CARD_SERVICE_PORT=8222
ZABIX_USER_DATABASE_PORT=5551

ZABIX_USER_POSTGRES_PASSWORD="****"
ZABIX_JWT_SECRET="****"
ZABIX_ADMIN_PASSWORD="****"
ZABIX_AUTOMATION_PASSWORD="****"
ZABIX_LOKI_URL="http://zabix-loki:3100"
```

`microservices/card` folder .env:
```
HOSTNAME=http://localhost:8222
ZABIX_USER_SERVICE_URL=http://zabix-microservice-user:8443
ZABIX_FROG_SERVICE_URL=http://zabix-microservice-frog:8443
ZABIX_USER_SERVICE_PORT=8221
ZABIX_CARD_SERVICE_PORT=8222
ZABIX_FROG_SERVICE_PORT=8223
ZABIX_CARD_DATABASE_PORT=5552

ZABIX_CARD_POSTGRES_PASSWORD="****"
ZABIX_AUTOMATION_PASSWORD="****"
ZABIX_JWT_SECRET="****"
ZABIX_LOKI_URL="http://zabix-loki:3100"
```

`microservices/frog` folder .env:
```
HOSTNAME=http://localhost:8223
ZABIX_USER_SERVICE_URL=http://zabix-microservice-user:8443
ZABIX_USER_SERVICE_PORT=8221
ZABIX_CARD_SERVICE_PORT=8222
ZABIX_FROG_SERVICE_PORT=8223
ZABIX_FROG_DATABASE_PORT=5553

ZABIX_FROG_POSTGRES_PASSWORD="****"
ZABIX_AUTOMATION_PASSWORD="****"
ZABIX_JWT_SECRET="****"
ZABIX_LOKI_URL="http://zabix-loki:3100"
```
