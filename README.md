# Sieć sklepów z używanymi laptopami

[English](README.en.md) | **Polski**

Projekt realizowany w ramach laboratoriów z **programowania aplikacji okienkowych** w Javie. Każde kolejne laboratorium rozwija poprzednie: od konsolowego modelu domeny opartego na kolekcjach, przez aplikację desktopową w Swingu, trwałe przechowywanie danych w bazie z użyciem Hibernate, aż po REST API w Spring Boot działające na tej samej bazie co interfejs graficzny.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Maven](https://img.shields.io/badge/Maven-3.9-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)
![Hibernate](https://img.shields.io/badge/Hibernate-7.4-59666C)
![JUnit](https://img.shields.io/badge/JUnit-6-25A162)

---

## Spis treści

- [Opis domeny](#opis-domeny)
- [Struktura repozytorium](#struktura-repozytorium)
- [Technologie](#technologie)
- [Lab 2 – model domeny i kolekcje](#lab-2--model-domeny-i-kolekcje)
- [Lab 3 – GUI w Swingu, wyjątki i testy](#lab-3--gui-w-swingu-wyjątki-i-testy)
- [Lab 4 – baza danych, serializacja i CSV](#lab-4--baza-danych-serializacja-i-csv)
- [Lab 5 – REST API w Spring Boot](#lab-5--rest-api-w-spring-boot)
- [Testy i pokrycie kodu](#testy-i-pokrycie-kodu)
- [Uruchomienie](#uruchomienie)

---

## Opis domeny

Aplikacja symuluje sieć sklepów (oddziałów) sprzedających używane laptopy.

- **Laptop** ma markę, model, stan techniczny, rok produkcji i cenę, a dodatkowo ilość pamięci RAM, procesor, kondycję baterii i numer seryjny.
- **Stan laptopa**: Sprawny, Uszkodzony, W naprawie, W trakcie testów oraz (od Lab 3) Zarezerwowany.
- **Oddział** ma unikalną nazwę i maksymalną pojemność, przechowuje listę laptopów.
- **Sieć sklepów** zarządza oddziałami: dodawanie, usuwanie, przenoszenie laptopów, statystyki.
- **Klient** może przeglądać ofertę, rezerwować laptopy, prosić o kontakt i oceniać oddziały.
- **Administrator** zarządza oddziałami, laptopami, prośbami o kontakt i danymi.

---

## Struktura repozytorium

```
.
├── lab2/                  Model domeny, kolekcje, Comparable i Comparator (czysta Java)
│   └── src/
├── lab3/                  Aplikacja Swing, własne wyjątki, testy JUnit 6
│   ├── pom.xml
│   ├── screenshots/
│   └── src/{main,test}/java
├── lab4/                  Hibernate + H2, serializacja, CSV z refleksją, encja Rating
│   ├── pom.xml
│   ├── screenshots/
│   └── src/{main,test}/{java,resources}
└── lab5/                  REST API w Spring Boot, kolekcja Postmana
    ├── pom.xml
    ├── postman/
    └── src/{main,test}/{java,resources}
```

Każdy katalog `labN` to samodzielny projekt, który można otworzyć i uruchomić niezależnie od pozostałych.

---

## Technologie

| Obszar | Technologia |
|---|---|
| Język | Java 17+ |
| Budowanie | Apache Maven |
| GUI | Java Swing |
| ORM | Hibernate ORM 7.4 (Jakarta Persistence) |
| Baza danych | H2 (plikowa, w trybie `AUTO_SERVER`; w testach w pamięci) |
| REST | Spring Boot 4.2 (Spring MVC, wbudowany Tomcat, Jackson) |
| Testy | JUnit 6, JUnit Platform Suite, Spring MockMvc, Mockito |
| Pokrycie kodu | JaCoCo |
| Testowanie API | Postman |

---

## Lab 2 – model domeny i kolekcje

Konsolowa wersja modelu, zbudowana na kolekcjach z pakietu `java.util`.

**Klasy**

| Klasa | Odpowiedzialność |
|---|---|
| `LaptopCondition` | typ wyliczeniowy stanów, każda stała nadpisuje `toString()` polską nazwą |
| `Laptop` | encja laptopa, implementuje `Comparable<Laptop>` (model → marka → rok), spójne `equals`/`hashCode` |
| `Branch` | oddział: lista laptopów z limitem pojemności |
| `StoreManager` | sieć oddziałów przechowywana w mapie (nazwa → oddział) |
| `Main` | demonstracja wszystkich operacji |

**Zrealizowane funkcje**

- dodawanie laptopa z kontrolą duplikatów (`compareTo`) i przepełnienia oddziału,
- usuwanie, sprzedaż i przenoszenie laptopów między oddziałami,
- zmiana stanu i roku produkcji,
- zliczanie laptopów w danym stanie,
- sortowanie po nazwie (`Collections.sort`) i po cenie (`Comparator.comparingDouble`) na kopii listy,
- wyszukiwanie dokładne (`Comparator`) i częściowe (fragment modelu lub marki),
- wyszukiwanie najdroższego laptopa (`Collections.max`),
- wyszukiwanie pustych oddziałów, zakończenie testów laptopów, łączna wartość sieci i procent zapełnienia oddziałów.

---

## Lab 3 – GUI w Swingu, wyjątki i testy

Aplikacja desktopowa z podziałem na role, oparta na modelu z Lab 2.

**Architektura**

- `model` – logika domeny bez żadnej zależności od Swinga,
- `facade` – **Fasada** `StoreFacade` jako jedyny punkt dostępu z UI do modelu, typ `Role` (ADMIN / CLIENT),
- `data` – **Singleton** `DataGenerator` z danymi startowymi,
- `exceptions` – hierarchia własnych wyjątków *checked* ze wspólną klasą bazową `StoreException`,
- `ui` – warstwa prezentacji.

**Własne wyjątki**: `BranchFullException`, `DuplicateLaptopException`, `LaptopNotFoundException`, `InvalidPriceException`, `InvalidDataException`, `BranchNotFoundException`, `DuplicateBranchException`, `LaptopNotAvailableException`, `AuthenticationException`. Model zgłasza błędy wyjątkami zamiast komunikatów na konsoli, a UI prezentuje je w oknach `JOptionPane`.

**Interfejs użytkownika**

- moduł logowania (`LoginDialog`) z dwiema rolami,
- **generyczny komponent tabeli** `GenericTable<T>` / `GenericTableModel<T>` z opisem kolumn `Column<T>`, użyty dla oddziałów, laptopów i próśb o kontakt,
- wspólny `StorePanel`: tabela oddziałów i laptopów, filtr tekstowy, filtr stanu (combobox), sortowanie po cenie, wskazanie najdroższego laptopa,
- **panel administratora**: dodawanie i usuwanie oddziałów oraz laptopów, zmiana stanu i ceny, sortowanie oddziałów według zapełnienia, obsługa próśb o kontakt,
- **panel klienta**: rezerwacja sprawnego laptopa, formularz prośby o kontakt,
- abstrakcja komunikatów `UserMessages` (implementacja Swing oraz atrapa do testów), parser danych wejściowych `InputParser`.

| Logowanie | Administrator | Klient |
|---|---|---|
| ![Logowanie](lab3/screenshots/login.png) | ![Administrator](lab3/screenshots/Administrator.png) | ![Klient](lab3/screenshots/Klient.png) |

**Testy**: 84 testy JUnit 6 zorganizowane w suite'y (`ModelTestSuite`, `FacadeTestSuite`, `UiTestSuite`, `AllTestsSuite`), pokrycie linii 75%.

---

## Lab 4 – baza danych, serializacja i CSV

Dane aplikacji przeniesione z pamięci do relacyjnej bazy danych.

**Warstwa danych**

- encje JPA: `Branch`, `Laptop`, `Rating`, `ContactRequest`; dwustronna relacja **1:n** oddział – laptopy,
- schemat generowany przez Hibernate z adnotacji (`hbm2ddl.auto=update`), baza H2 zapisywana do pliku,
- klasa `Database` zarządzająca `SessionFactory` i transakcjami, wzorzec **DAO** (`BranchDao`, `LaptopDao`, `RatingDao`, `ContactRequestDao`),
- `StoreFacade` pełni rolę kontrolera: otwiera transakcje, wywołuje DAO i logikę modelu,
- dane startowe wpisywane wyłącznie do pustej bazy, zmiany przeżywają restart aplikacji.

**Zapytania**

- eksport cennika oddziału pobierany zapytaniem **HQL**,
- statystyka laptopów według stanu (liczba, średnia cena) przez **Criteria API** z `GROUP BY`,
- liczba i średnia ocen oddziału liczona w HQL i wyświetlana w tabeli oddziałów.

**Pliki**

- zapis i odczyt całego stanu sklepu do **pliku binarnego** (serializacja, własne `writeObject` / `readObject`),
- eksport i import **CSV** zgodnego z RFC 4180, realizowany przez **własną adnotację** `@CsvColumn` i **refleksję** (`CsvMapper<T>`).

**Nowości w GUI**: kolumny ocen w tabeli oddziałów, tabela statystyk oddziału, menu *Plik* (eksport CSV dla obu ról; import CSV, zapis i odczyt stanu dla administratora), ocenianie oddziału przez klienta i przegląd ocen przez administratora. Błędy bazy (`DatabaseException`) i plików (`DataFileException`) są obsługiwane w UI.

| Logowanie | Administrator | Klient |
|---|---|---|
| ![Logowanie](lab4/screenshots/login.png) | ![Administrator](lab4/screenshots/Administrator.png) | ![Klient](lab4/screenshots/Klient.png) |

**Testy**: 113 testów na bazie H2 w pamięci (model, fasada, DAO, I/O, UI), pokrycie linii 77%.

---

## Lab 5 – REST API w Spring Boot

Do aplikacji dochodzi REST API korzystające z tej samej bazy i logiki co Lab 4. GUI w Swingu działa nadal i może pracować równolegle z API.

**Architektura warstwowa**

```
HTTP ─► Controller ─► StoreService ─► StoreFacade ─► DAO ─► Hibernate ─► H2
           ▲
           └── ApiExceptionHandler (wyjątki → ProblemDetail)
```

- **kontrolery** odpowiadają wyłącznie za mapowanie żądań i odpowiedzi HTTP,
- **serwis** `StoreService` zawiera logikę: odczyt danych, mapowanie encji na DTO, generowanie CSV, obliczanie zapełnienia,
- **DTO** jako rekordy Javy oddzielają model bazy od formatu JSON,
- `StoreConfig` rejestruje obiekty z Lab 4 jako beany Springa,
- `ApiExceptionHandler` (`@RestControllerAdvice`) zamienia wyjątki na odpowiedzi `application/problem+json`.

**Wymagane endpointy**

| Metoda | Adres | Opis |
|---|---|---|
| `POST` | `/api/laptop` | dodanie laptopa (201 + `Location`) |
| `DELETE` | `/api/laptop/{id}` | usunięcie laptopa (204) |
| `GET` | `/api/laptop/{id}` | pobranie laptopa |
| `GET` | `/api/branch/{id}/csv` | cennik oddziału w formacie CSV |
| `GET` | `/api/branch/csv` | zestawienie wszystkich oddziałów w CSV |
| `GET` | `/api/storemanager` | lista oddziałów |
| `POST` | `/api/branch` | dodanie oddziału (201 + `Location`) |
| `DELETE` | `/api/branch/{id}` | usunięcie oddziału (204) |
| `GET` | `/api/branch/{id}/laptop` | laptopy w oddziale |
| `GET` | `/api/branch/{id}/fill` | zapełnienie oddziału |
| `POST` | `/api/rating` | dodanie oceny oddziału (201) |

**Endpointy dodatkowe**

| Metoda | Adres | Opis |
|---|---|---|
| `GET` | `/api/branch/{id}` | szczegóły oddziału z liczbą i średnią ocen |
| `GET` | `/api/branch/{id}/laptop?q=&condition=&sort=price` | filtrowanie po tekście i stanie, sortowanie po cenie |
| `GET` | `/api/branch/{id}/laptop/max` | najdroższy laptop w oddziale |
| `GET` | `/api/branch/{id}/stats` | statystyka laptopów według stanu |
| `GET` | `/api/branch/{id}/rating` | oceny oddziału |
| `PATCH` | `/api/laptop/{id}` | częściowa zmiana ceny i/lub stanu |
| `POST` | `/api/laptop/{id}/reserve` | rezerwacja laptopa |

**Obsługa błędów**

| Sytuacja | Kod HTTP |
|---|---|
| nieistniejący oddział lub laptop, nieznany adres | 404 Not Found |
| niepoprawne dane, ujemna cena, ocena spoza 0–5, błędny JSON lub identyfikator | 400 Bad Request |
| duplikat, pełny oddział, rezerwacja niedostępnego laptopa | 409 Conflict |
| nieobsługiwana metoda HTTP | 405 Method Not Allowed |
| niedostępna baza danych | 503 Service Unavailable |

Przykładowa odpowiedź błędu:

```json
{"title":"Not Found","status":404,"detail":"Nie ma laptopa o id 999","error":"LaptopNotFoundException"}
```

Przykładowe żądanie:

```http
POST /api/laptop
Content-Type: application/json

{"branchId":1,"brand":"Dell","model":"XPS 13","condition":"WORKING","year":2023,"price":5499,
 "ramGb":16,"processor":"Intel Core Ultra 7","batteryHealth":100,"serialNumber":"DXPS13A"}
```

**Postman**: kolekcja `lab5/postman/Lab5.postman_collection.json` z folderami *Wymagane*, *Własne* i *Błędy*, gotowa do uruchomienia w całości (*Run collection*) na świeżej bazie.

**Testy**: 161 testów (113 z Lab 4 oraz 48 nowych): testy warstwy HTTP `@WebMvcTest` z `MockMvc` i atrapą serwisu, testy serwisu na bazie w pamięci oraz test integracyjny `@SpringBootTest` przechodzący przez cały scenariusz API. Pokrycie linii 79%.

---

## Testy i pokrycie kodu

| Laboratorium | Liczba testów | Wynik | Pokrycie linii (JaCoCo) |
|---|---:|---|---:|
| Lab 3 | 84 | wszystkie zaliczone | 75% |
| Lab 4 | 113 | wszystkie zaliczone | 77% |
| Lab 5 | 161 | wszystkie zaliczone | 79% |

Testy GUI uruchamiają się w trybie `headless`, więc nie wymagają ekranu. Raport pokrycia po `mvn test` znajduje się w `target/site/jacoco/index.html`.

---

## Uruchomienie

**Wymagania**: JDK 17 lub nowszy, Maven 3.9+ (albo IDE z obsługą Mavena, np. IntelliJ IDEA).

### Lab 2

```bash
cd lab2/src
javac -encoding UTF-8 *.java
java Main
```

### Lab 3 i Lab 4 (aplikacja Swing)

```bash
cd lab4
mvn test
mvn compile exec:java -Dexec.mainClass=Main
```

Można też otworzyć katalog z `pom.xml` w IDE i uruchomić klasę `Main`.

Dane logowania:

| Rola | Login | Hasło |
|---|---|---|
| Administrator | `admin` | `admin` |
| Klient | `klient` | `klient` |

W Lab 4 i Lab 5 baza tworzy się automatycznie w katalogu `data/` przy pierwszym uruchomieniu. Aby przywrócić dane startowe, należy zamknąć aplikację i usunąć ten katalog.

### Lab 5 (REST API)

```bash
cd lab5
mvn spring-boot:run
```

API jest dostępne pod adresem `http://localhost:8080`. Alternatywnie:

```bash
mvn package
java -jar target/lab5-1.0.jar
```

Sprawdzenie działania:

```bash
curl http://localhost:8080/api/storemanager
```
