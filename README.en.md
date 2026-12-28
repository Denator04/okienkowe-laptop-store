# Used Laptop Store Chain

**English** | [Polski](README.md)

A project developed during the **desktop application programming** labs in Java. Each lab builds on the previous one: from a console domain model based on collections, through a Swing desktop application and persistent storage in a database with Hibernate, up to a Spring Boot REST API that works on the same database as the graphical interface.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Maven](https://img.shields.io/badge/Maven-3.9-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)
![Hibernate](https://img.shields.io/badge/Hibernate-7.4-59666C)
![JUnit](https://img.shields.io/badge/JUnit-6-25A162)

---

## Table of contents

- [Domain](#domain)
- [Repository structure](#repository-structure)
- [Technologies](#technologies)
- [Lab 2 – domain model and collections](#lab-2--domain-model-and-collections)
- [Lab 3 – Swing GUI, exceptions and tests](#lab-3--swing-gui-exceptions-and-tests)
- [Lab 4 – database, serialization and CSV](#lab-4--database-serialization-and-csv)
- [Lab 5 – Spring Boot REST API](#lab-5--spring-boot-rest-api)
- [Tests and code coverage](#tests-and-code-coverage)
- [Running the projects](#running-the-projects)

---

## Domain

The application simulates a chain of stores (branches) selling used laptops.

- A **laptop** has a brand, model, condition, production year and price, plus RAM size, processor, battery health and serial number.
- **Laptop condition**: Working, Damaged, In repair, In testing and (since Lab 3) Reserved.
- A **branch** has a unique name and a maximum capacity, and holds a list of laptops.
- The **store chain** manages branches: adding, removing, transferring laptops, statistics.
- A **client** can browse the offer, reserve laptops, request contact and rate branches.
- An **administrator** manages branches, laptops, contact requests and data.

The user interface, messages and sample data are in Polish.

---

## Repository structure

```
.
├── lab2/                  Domain model, collections, Comparable and Comparator (plain Java)
│   └── src/
├── lab3/                  Swing application, custom exceptions, JUnit 6 tests
│   ├── pom.xml
│   ├── screenshots/
│   └── src/{main,test}/java
├── lab4/                  Hibernate + H2, serialization, reflection-based CSV, Rating entity
│   ├── pom.xml
│   ├── screenshots/
│   └── src/{main,test}/{java,resources}
└── lab5/                  Spring Boot REST API, Postman collection
    ├── pom.xml
    ├── postman/
    └── src/{main,test}/{java,resources}
```

Each `labN` directory is a self-contained project that can be opened and run independently.

---

## Technologies

| Area | Technology |
|---|---|
| Language | Java 17+ |
| Build | Apache Maven |
| GUI | Java Swing |
| ORM | Hibernate ORM 7.4 (Jakarta Persistence) |
| Database | H2 (file-based in `AUTO_SERVER` mode; in-memory for tests) |
| REST | Spring Boot 4.2 (Spring MVC, embedded Tomcat, Jackson) |
| Testing | JUnit 6, JUnit Platform Suite, Spring MockMvc, Mockito |
| Code coverage | JaCoCo |
| API testing | Postman |

---

## Lab 2 – domain model and collections

A console version of the model, built on the `java.util` collections.

**Classes**

| Class | Responsibility |
|---|---|
| `LaptopCondition` | enum of conditions, each constant overrides `toString()` with a Polish name |
| `Laptop` | laptop entity, implements `Comparable<Laptop>` (model → brand → year), consistent `equals`/`hashCode` |
| `Branch` | branch: list of laptops with a capacity limit |
| `StoreManager` | chain of branches stored in a map (name → branch) |
| `Main` | demonstration of all operations |

**Implemented features**

- adding a laptop with duplicate detection (`compareTo`) and capacity checks,
- removing, selling and transferring laptops between branches,
- changing condition and production year,
- counting laptops in a given condition,
- sorting by name (`Collections.sort`) and by price (`Comparator.comparingDouble`) on a copy of the list,
- exact search (`Comparator`) and partial search (fragment of model or brand),
- finding the most expensive laptop (`Collections.max`),
- finding empty branches, finishing laptop testing, total chain value and branch fill percentage.

---

## Lab 3 – Swing GUI, exceptions and tests

A role-based desktop application built on the Lab 2 model.

**Architecture**

- `model` – domain logic with no dependency on Swing,
- `facade` – the `StoreFacade` **Facade** as the single entry point from the UI to the model, `Role` type (ADMIN / CLIENT),
- `data` – `DataGenerator` **Singleton** with initial data,
- `exceptions` – hierarchy of custom *checked* exceptions with a common base class `StoreException`,
- `ui` – presentation layer.

**Custom exceptions**: `BranchFullException`, `DuplicateLaptopException`, `LaptopNotFoundException`, `InvalidPriceException`, `InvalidDataException`, `BranchNotFoundException`, `DuplicateBranchException`, `LaptopNotAvailableException`, `AuthenticationException`. The model reports errors through exceptions instead of console messages, and the UI shows them in `JOptionPane` dialogs.

**User interface**

- login module (`LoginDialog`) with two roles,
- **generic table component** `GenericTable<T>` / `GenericTableModel<T>` with column descriptors `Column<T>`, reused for branches, laptops and contact requests,
- shared `StorePanel`: branch and laptop tables, text filter, condition filter (combo box), sorting by price, highlighting the most expensive laptop,
- **administrator panel**: adding and removing branches and laptops, changing condition and price, sorting branches by fill level, handling contact requests,
- **client panel**: reserving a working laptop, contact request form,
- `UserMessages` message abstraction (Swing implementation and a test fake), `InputParser` for form input.

| Login | Administrator | Client |
|---|---|---|
| ![Login](lab3/screenshots/login.png) | ![Administrator](lab3/screenshots/Administrator.png) | ![Client](lab3/screenshots/Klient.png) |

**Tests**: 84 JUnit 6 tests organized into suites (`ModelTestSuite`, `FacadeTestSuite`, `UiTestSuite`, `AllTestsSuite`), 75% line coverage.

---

## Lab 4 – database, serialization and CSV

Application data moved from memory to a relational database.

**Data layer**

- JPA entities: `Branch`, `Laptop`, `Rating`, `ContactRequest`; bidirectional **one-to-many** relation branch – laptops,
- schema generated by Hibernate from annotations (`hbm2ddl.auto=update`), H2 database stored in a file,
- `Database` class managing the `SessionFactory` and transactions, **DAO** pattern (`BranchDao`, `LaptopDao`, `RatingDao`, `ContactRequestDao`),
- `StoreFacade` acts as the controller: opens transactions, calls the DAOs and model logic,
- initial data is inserted only into an empty database, changes survive application restarts.

**Queries**

- branch price list export fetched with **HQL**,
- laptop statistics by condition (count, average price) with the **Criteria API** and `GROUP BY`,
- number and average of branch ratings computed in HQL and shown in the branch table.

**Files**

- saving and loading the whole store state to a **binary file** (serialization with custom `writeObject` / `readObject`),
- RFC 4180 compliant **CSV** export and import, implemented with a **custom annotation** `@CsvColumn` and **reflection** (`CsvMapper<T>`).

**GUI additions**: rating columns in the branch table, branch statistics table, *File* menu (CSV export for both roles; CSV import, save and load state for the administrator), branch rating by clients and rating overview for the administrator. Database errors (`DatabaseException`) and file errors (`DataFileException`) are handled in the UI.

| Login | Administrator | Client |
|---|---|---|
| ![Login](lab4/screenshots/login.png) | ![Administrator](lab4/screenshots/Administrator.png) | ![Client](lab4/screenshots/Klient.png) |

**Tests**: 113 tests on an in-memory H2 database (model, facade, DAO, I/O, UI), 77% line coverage.

---

## Lab 5 – Spring Boot REST API

A REST API is added on top of the same database and logic as Lab 4. The Swing GUI keeps working and can run alongside the API.

**Layered architecture**

```
HTTP ─► Controller ─► StoreService ─► StoreFacade ─► DAO ─► Hibernate ─► H2
           ▲
           └── ApiExceptionHandler (exceptions → ProblemDetail)
```

- **controllers** only map HTTP requests and responses,
- the `StoreService` **service** holds the logic: reading data, mapping entities to DTOs, generating CSV, computing fill level,
- **DTOs** as Java records separate the database model from the JSON format,
- `StoreConfig` registers the Lab 4 objects as Spring beans,
- `ApiExceptionHandler` (`@RestControllerAdvice`) turns exceptions into `application/problem+json` responses.

**Required endpoints**

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/laptop` | add a laptop (201 + `Location`) |
| `DELETE` | `/api/laptop/{id}` | delete a laptop (204) |
| `GET` | `/api/laptop/{id}` | get a laptop |
| `GET` | `/api/branch/{id}/csv` | branch price list as CSV |
| `GET` | `/api/branch/csv` | summary of all branches as CSV |
| `GET` | `/api/storemanager` | list of branches |
| `POST` | `/api/branch` | add a branch (201 + `Location`) |
| `DELETE` | `/api/branch/{id}` | delete a branch (204) |
| `GET` | `/api/branch/{id}/laptop` | laptops in a branch |
| `GET` | `/api/branch/{id}/fill` | branch fill level |
| `POST` | `/api/rating` | add a branch rating (201) |

**Additional endpoints**

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/branch/{id}` | branch details with rating count and average |
| `GET` | `/api/branch/{id}/laptop?q=&condition=&sort=price` | filter by text and condition, sort by price |
| `GET` | `/api/branch/{id}/laptop/max` | most expensive laptop in a branch |
| `GET` | `/api/branch/{id}/stats` | laptop statistics by condition |
| `GET` | `/api/branch/{id}/rating` | branch ratings |
| `PATCH` | `/api/laptop/{id}` | partial update of price and/or condition |
| `POST` | `/api/laptop/{id}/reserve` | reserve a laptop |

**Error handling**

| Situation | HTTP status |
|---|---|
| non-existent branch or laptop, unknown path | 404 Not Found |
| invalid data, negative price, rating outside 0–5, malformed JSON or id | 400 Bad Request |
| duplicate, full branch, reserving an unavailable laptop | 409 Conflict |
| unsupported HTTP method | 405 Method Not Allowed |
| database unavailable | 503 Service Unavailable |

Sample error response:

```json
{"title":"Not Found","status":404,"detail":"Nie ma laptopa o id 999","error":"LaptopNotFoundException"}
```

Sample request:

```http
POST /api/laptop
Content-Type: application/json

{"branchId":1,"brand":"Dell","model":"XPS 13","condition":"WORKING","year":2023,"price":5499,
 "ramGb":16,"processor":"Intel Core Ultra 7","batteryHealth":100,"serialNumber":"DXPS13A"}
```

**Postman**: the `lab5/postman/Lab5.postman_collection.json` collection with *Wymagane* (required), *Własne* (custom) and *Błędy* (errors) folders, ready to run as a whole (*Run collection*) on a fresh database.

**Tests**: 161 tests (113 from Lab 4 plus 48 new ones): `@WebMvcTest` HTTP layer tests with `MockMvc` and a mocked service, service tests on an in-memory database, and a `@SpringBootTest` integration test covering a full API scenario. 79% line coverage.

---

## Tests and code coverage

| Lab | Tests | Result | Line coverage (JaCoCo) |
|---|---:|---|---:|
| Lab 3 | 84 | all passing | 75% |
| Lab 4 | 113 | all passing | 77% |
| Lab 5 | 161 | all passing | 79% |

GUI tests run in `headless` mode, so no display is needed. After `mvn test` the coverage report is in `target/site/jacoco/index.html`.

---

## Running the projects

**Requirements**: JDK 17 or newer, Maven 3.9+ (or an IDE with Maven support, e.g. IntelliJ IDEA).

### Lab 2

```bash
cd lab2/src
javac -encoding UTF-8 *.java
java Main
```

### Lab 3 and Lab 4 (Swing application)

```bash
cd lab4
mvn test
mvn compile exec:java -Dexec.mainClass=Main
```

You can also open the directory containing `pom.xml` in an IDE and run the `Main` class.

Login credentials:

| Role | Login | Password |
|---|---|---|
| Administrator | `admin` | `admin` |
| Client | `klient` | `klient` |

In Lab 4 and Lab 5 the database is created automatically in the `data/` directory on first run. To restore the initial data, close the application and delete that directory.

### Lab 5 (REST API)

```bash
cd lab5
mvn spring-boot:run
```

The API is available at `http://localhost:8080`. Alternatively:

```bash
mvn package
java -jar target/lab5-1.0.jar
```

Quick check:

```bash
curl http://localhost:8080/api/storemanager
```
