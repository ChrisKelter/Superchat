# SE Lab - Team 2
by Oskar Neuhuber, Christopher Kelter, Lukas Dötlinger, Davide De Sclavis und Manuel Buchauer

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

## Usage

To access the application, start the `Java Spring Boot GraphQL` application and the `Angular` application and then connect to [http://localhost:4200/](http://localhost:4200/).

The following accounts are available:

| username | password | role |
|   ---   |    ---   |    ---     |
| `admin` | `passwd` | `ADMIN`    |
| `user1` | `passwd` | `TEACHER` |
| `user2` | `passwd` | `STUDENT`  |


## Descirption
- The `Java Spring Boot GraphQL` application is a available at [http://localhost:8080/](http://localhost:8080/) and the entry point for the `GraphQL` requests is [http://localhost:8080/graphql](http://localhost:8080/graphql)
- The `Angular` application is available at [http://localhost:4200](http://localhost/4200) and connects with Apollo for Angular to the `Spring Boot GraphQL` application