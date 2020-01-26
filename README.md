# SE Lab - Team 2
by Oskar Neuhuber, Christopher Kelter, Lukas Dötlinger, Davide De Sclavis und Manuel Buchauer

## Usage

To build the project, you need to have Gradle, as well as JDK 1.8 installed on your system.

In the root directory, run `gradle bootRun` to start the app. This command will:
- install NodeJs 13.1.0 locally
- build the `client` module
- add the static frontend files to the server
- start the *SpringBoot* application

Open [http://localhost:8080/superchat/](http://localhost:8080/superchat/) in your browser to start using the app.

The following accounts are available:

| username | password | role |
|   ---   |    ---   |    ---     |
| `admin` | `passwd` | `ADMIN`    |
| `user1` | `passwd` | `CHANNEL_EDITOR` |
| `user2` | `passwd` | `USER`  |

Alternatively, you can also start an *Angular* development server with `gradle client:npm_start`. This will only start the frontend and serve it at [http://localhost:4200/](http://localhost:4200/).

## Descirption
- The `Java Spring Boot GraphQL` application is a available at [http://localhost:8080/](http://localhost:8080/) and the entry point for the `GraphQL` requests is [http://localhost:8080/graphql](http://localhost:8080/graphql)
- The `Angular` application is available at [http://localhost:8080/superchat/](http://localhost:8080/superchat/) and connects with Apollo for Angular to the `Spring Boot GraphQL` application. 

## Test Coverage

### Backend
Use `gradle cloverGenerateReport` to generate a coverage report, which can be found at `./server/build/reports/clover/html/index.html`.

Target coverage is set to 65%, therefore the gradle task might fail, while a report will still be created.

### Frontend

Run `ng testCoverage` in the `./client/` folder to test the frontend. A coverage report will be generated at `./client/coverage/graphql-skeleton/src/index.html`
# Docker

To run the application with Docker, use the following commands. Note that the image has to be built first.

| command                                                                    | description                                        |
|----------------------------------------------------------------------------|----------------------------------------------------|
| `docker build -t superchat-image .`                                        | Builds a docker container image.                   |
| `docker run --publish 8080:8080 --detach --name superchat superchat-image` | Launches the container.                            |
| `docker container rm --force superchat`                                    | Remove the container.                              |

# Vagrant

To run the application with Vagrant, *VirtualBox* has to be installed on the system.

| command                             | description                                        |
|-------------------------------------|----------------------------------------------------|
| `vagrant up --provision-with run`   | Starts the VM and runs `gradle bootRun`.           |
| `vagrant up --provision-with build` | Starts the VM and builds the project.              |
| `vagrant ssh`                       | Connect to the VM via `ssh`.                       |
| `vagrant destroy`                   | Destroys the VM.                                   |


# Technologien und Frameworks
- **Buildprozess**: Gradle
- **Persistenz, Anwendungslogik**: Spring Boot mit Modulen
- **Schnittstelle zwischen Client und Server**: GraphQL
- **Rollen- und Rechteverwaltung**: Spring Security mit JWT
- **UI**: Angular
- **Frontend Tests**: Karma
- **Backend Tests**: JUnit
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