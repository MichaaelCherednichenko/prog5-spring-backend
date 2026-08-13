# Programming 5

| | |
|---|---|
| **Name** | Michael Cherednichenko |
| **Email** | michael.cherednichenko@student.kdg.be |
| **Student ID** | 0172520-54 |
| **Academic year** | 2025–2026 |
| **Class** | ACS 201 |
| **Domain entities** | Astronaut, Mission, Spacecraft, MissionAssignment |

## Build and run instructions

### Start PostgreSQL

From the project root, start the development and test databases:

```shell
docker compose up -d
```

This starts both the development database on port `5434` and the isolated test database on port `5435`.

### Build the application

The embedded frontend is built automatically as part of the Gradle build. After changing `package.json`, install its npm dependencies with:

```shell
./gradlew npmInstall
```

To build only the frontend bundles:

```shell
./gradlew npm_run_build
```

Build the complete application on macOS or Linux:

```shell
./gradlew clean build
```

On Windows:

```powershell
gradlew.bat clean build
```

### Run the tests

The test database must be running. From the project root:

On macOS or Linux:

```shell
./gradlew test
```

On Windows:

```powershell
gradlew.bat test
```

The command runs the entire repository, service, MVC, REST API, and authorization test suite with the `test` profile. The profile is activated by `@ActiveProfiles("test")` in the integration test classes.

### Run the application

On macOS or Linux:

```shell
./gradlew bootRun
```

On Windows:

```powershell
gradlew.bat bootRun
```

The application is available at [http://localhost:8080/astronauts](http://localhost:8080/astronauts).

### Stop the application

Stop Spring Boot with `Ctrl+C`, then stop PostgreSQL:

```shell
docker compose down
```

## Week 2

### Fetching assignments for an existing mission - OK

Request:

```http
GET http://localhost:8080/api/missions/1/assignments
Accept: application/json
```

Response:

```http
HTTP/1.1 200 OK
Content-Type: application/json

[
  {
    "id": 1,
    "astronautId": 1,
    "astronautName": "Neil Armstrong",
    "role": "COMMANDER",
    "crewPosition": 1
  },
  {
    "id": 2,
    "astronautId": 2,
    "astronautName": "Buzz Aldrin",
    "role": "PILOT",
    "crewPosition": 2
  },
  {
    "id": 3,
    "astronautId": 3,
    "astronautName": "Michael Collins",
    "role": "MISSION_SPECIALIST",
    "crewPosition": 3
  }
]
```

### Fetching assignments for a missing mission - Not Found

Request:

```http
GET http://localhost:8080/api/missions/999/assignments
Accept: application/json
```

Response:

```http
HTTP/1.1 404 Not Found
Content-Length: 0
```


### Deleting an existing mission assignment - No Content

Request:

```http
DELETE http://localhost:8080/api/missions/5/assignments/8
Accept: application/json
```

Response:

```http
HTTP/1.1 204 No Content
```

### Deleting a missing mission assignment - Not Found

This request is made after assignment 8 has already been deleted by the previous request.

Request:

```http
DELETE http://localhost:8080/api/missions/5/assignments/8
Accept: application/json
```

Response:

```http
HTTP/1.1 404 Not Found
Content-Length: 0
```


## Week 3

### Creating a mission assignment - Created

Request:

```http
POST http://localhost:8080/api/missions/2/assignments
Accept: application/json
Content-Type: application/json

{
  "astronautId": 5,
  "role": "Science Officer",
  "crewPosition": 2
}
```

Response:

```http
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 9,
  "astronautId": 5,
  "astronautName": "Sally Ride",
  "role": "Science Officer",
  "crewPosition": 2
}
```

### Creating a mission assignment - Bad Request

Request:

```http
POST http://localhost:8080/api/missions/2/assignments
Accept: application/json
Content-Type: application/json

{
  "role": "Pilot",
  "crewPosition": 0
}
```

Response:

```http
HTTP/1.1 400 Bad Request
Content-Length: 0
```

### Creating an assignment for a missing mission - Not Found

Request:

```http
POST http://localhost:8080/api/missions/999/assignments
Accept: application/json
Content-Type: application/json

{
  "astronautId": 5,
  "role": "Science Officer",
  "crewPosition": 1
}
```

Response:

```http
HTTP/1.1 404 Not Found
Content-Length: 0
```

### Creating a duplicate mission assignment - Conflict

Request:

```http
POST http://localhost:8080/api/missions/1/assignments
Accept: application/json
Content-Type: application/json

{
  "astronautId": 1,
  "role": "Commander",
  "crewPosition": 1
}
```

Response:

```http
HTTP/1.1 409 Conflict
Content-Length: 0
```

### Updating a mission assignment - OK

Request:

```http
PATCH http://localhost:8080/api/missions/2/assignments/4
Accept: application/json
Content-Type: application/merge-patch+json

{
  "role": "Flight Engineer",
  "crewPosition": 2
}
```

Response:

```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": 4,
  "astronautId": 4,
  "astronautName": "Chris Hadfield",
  "role": "Flight Engineer",
  "crewPosition": 2
}
```

### Updating a mission assignment - Bad Request

Request:

```http
PATCH http://localhost:8080/api/missions/2/assignments/4
Accept: application/json
Content-Type: application/merge-patch+json

{
  "crewPosition": 0
}
```

Response:

```http
HTTP/1.1 400 Bad Request
Content-Length: 0
```

### Updating a missing mission assignment - Not Found

Request:

```http
PATCH http://localhost:8080/api/missions/2/assignments/999
Accept: application/json
Content-Type: application/merge-patch+json

{
  "role": "Pilot"
}
```

Response:

```http
HTTP/1.1 404 Not Found
Content-Length: 0
```

## Week 4

The following users are created by the seeding routine:

- Login: `KingOfThisApplication` — Password: `yesking`
- Login: `MerePeasant` — Password: `iamworthnothing`

[Public page — astronauts](http://localhost:8080/astronauts)

[Authentication required — add an astronaut](http://localhost:8080/astronauts/add)

The public mission detail pages show general mission information to everyone. Logged-in users additionally see the astronaut assignments, crew roles, and crew positions.

## Week 5

Seeded users:

- `KingOfThisApplication` / `yesking` — **ADMIN**
- `MerePeasant` / `iamworthnothing` — **USER**

Access overview:

- **Unauthenticated users:** can browse astronauts, missions, spacecraft information, and the sea-lion page. They cannot view mission assignments or create, update, or delete records.
- **USER (Peasant):** has the public permissions, can view all mission assignments, create new assignments owned by their account, and update or delete only their own assignments.
- **ADMIN (King):** can manage every mission assignment, regardless of its owner, and can also create and delete missions and astronauts.

Mission assignments have a persisted owner association with `ApplicationUser`. New assignments are automatically connected to the signed-in user. The backend permits updates and deletions only when that user owns the assignment or has the ADMIN role. Seeded assignments are divided between King and Peasant so this can be tested immediately.

[Mission detail with information hidden from unauthenticated users](http://localhost:8080/missions/1)

[Mission assignments and ownership controls](http://localhost:8080/missions/1)

## Week 6

The application uses the default profile for normal development and the `test` profile for integration tests.

- The default profile connects to the development PostgreSQL database at `localhost:5434/app`, executes `src/main/resources/sql/data.sql`, and runs `ApplicationUserSeeder`.
- The test profile is activated with `@ActiveProfiles("test")` and connects to the separate PostgreSQL database at `localhost:5435/app_test`.
- `src/test/resources/application-test.properties` disables SQL seeding and recreates the test schema for the test run.
- `ApplicationUserSeeder` is annotated with `@Profile("!test")`, so development users and assignment ownership are not inserted during tests.
- Every test creates its own predictable Arrange data in `@BeforeEach` and removes data left by the preceding test.

## Week 8

All presentation-layer integration tests run with Spring Security enabled and use the isolated `test` PostgreSQL database.

- MVC integration tests: `MissionControllerTest`
- REST API integration tests: `MissionRestControllerTest`
- Role verification tests: `MissionAssignmentAuthorizationTest`

`MissionAssignmentAuthorizationTest` verifies PATCH and DELETE for an anonymous user, the assignment owner, another regular user, and an administrator. All modifying MockMvc requests include a valid CSRF token.

Code coverage screenshot:
![img.png](week_8_test_coverage.png)

## Week 9

The full test suite is still executed locally with `./gradlew test`.

- Mocking tests: `MissionRestControllerUnitTest` and `MissionAssignmentServiceUnitTest`
- `verify` tests: `MissionRestControllerUnitTest` and `MissionAssignmentServiceUnitTest`

`MissionRestControllerUnitTest` tests the POST assignment endpoint with mocked service and mapper dependencies. `MissionAssignmentServiceUnitTest` tests `addAssignment` and `updateAssignment` with mocked repository and service dependencies.

[Recent GitLab pipeline and test report](https://gitlab.com/kdg-ti/programming-5/projects-25-26/acs201/michael.cherednichenko/spring-backend/-/pipelines/2734510198/test_report?job_name=test-job)

## Week 11

### Bootstrap icon

The **person-plus-fill** icon appears in the heading and submit button of the [Add astronaut page](http://localhost:8080/astronauts/add).

- Source: `src/main/resources/templates/addAstronaut.html`

### Custom client-side validation

The [Add astronaut form](http://localhost:8080/astronauts/add) is validated with Joi before it is submitted. Submit invalid data to see field-specific feedback while the server-side validation remains available as a second layer.

- Source: `src/main/js/add-astronaut.js`

### Additional JavaScript dependencies

- **Day.js:** on the [Add astronaut page](http://localhost:8080/astronauts/add), choose a birth date to display the astronaut's current age. Source: `src/main/js/add-astronaut.js`.
- **Anime.js:** open the [Add astronaut page](http://localhost:8080/astronauts/add) to see the form enter smoothly, or submit invalid data to see the form shake. Source: `src/main/js/add-astronaut.js`.
