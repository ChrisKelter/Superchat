# SE Lab - Team 2
by Oskar Neuhuber, Christopher Kelter, Lukas Dötlinger, Davide De Sclavis und Manuel Buchauer

## Usage

To build the project, you nedd to have Gradle, as well as JDK 1.8 installed on your system.

In the root directory, run `gradle bootRun` to start the app. This command will:
- install NodeJs 13.1.0 locally
- build the `client` module
- add the static frontend files to the server
- start the *SpringBoot* application

Open [http://localhost:8080/index.html](http://localhost:8080/index.html) in your browser to start using the app.

The following accounts are available:

| username | password | role |
|   ---   |    ---   |    ---     |
| `admin` | `passwd` | `ADMIN`    |
| `user1` | `passwd` | `TEACHER` |
| `user2` | `passwd` | `STUDENT`  |

Alternatively, you can also start an *Angular* development server with `gradle client:npm_start`. This will only start the frontent and serve it at [http://localhost:4200/](http://localhost:4200/).

## Descirption
- The `Java Spring Boot GraphQL` application is a available at [http://localhost:8080/](http://localhost:8080/) and the entry point for the `GraphQL` requests is [http://localhost:8080/graphql](http://localhost:8080/graphql)
- The `Angular` application is available at [http://localhost:8080/index.html](http://localhost:8080/index.html) and connects with Apollo for Angular to the `Spring Boot GraphQL` application. 

## Test Coverage

Use `gradle cloverGenerateReport` to generate a coverage report, which can be found at `./server/build/reports/clover/html/index.html`.

Target coverage is set to 65%, therefore the gradle task might fail, while a report will still be created.

# Technologien und Frameworks
- **Buildprozess**: Gradle
- **Persistenz, Anwendungslogik**: Spring Boot mit Modulen
- **Schnittstelle zwischen Client und Server**: GraphQL
- **Rollen- und Rechteverwaltung**: Spring Security mit JWT
- **UI**: Angular
- **Tests**: Karma
- **Dokumentation**: JavaDoc
- **Deployment**: Docker

## Anforderungen
1. Skeleton-Projekt
    - [x] Persistieren einfacher Datenobjekte (inkl. Assoziationen), Datenbankabfragen, Wahrung der Datenintegrität bei Konflikte
    - [x] Listen- und Tabellenbasierte Ansichten inkl. Such- und Sortiermöglichkeiten
    - [x] Rollen-basierte Rechteverwaltung, Erkennung und Behandlung von nicht autorisierten Handlungen
    - [x] Zentrales Logging relevanter Vorgänge
    - [x] Unmittelbare Updates von UI-Views bei Änderungen von Daten oder bei der Ausführung Hintergrund-Prozessen
2. Softwareprojekt