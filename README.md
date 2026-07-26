Programming 5
Name: Michael Cherednichenko
Email: michael.cherednichenko@student.kdg.be
Student ID: 0172520-54
Academic year 2025-2026 ACS 201
Domain entities: Astronaut, Mission, Spacecraft, MissionAssignment

Build and run instructions for the CLI:

Start the PostgreSQL database

From the project root:
docker compose up -d

Build the application

On macOS or Linux:
./gradlew clean build

On Windows:
gradlew.bat clean build

Run the application

On macOS or Linux:
./gradlew bootRun

On Windows:
gradlew.bat bootRun

The application is available at:
http://localhost:8080/astronauts

Stop the application

Stop Spring Boot with Ctrl+C.
Stop the PostgreSQL container with:
docker compose down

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
