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