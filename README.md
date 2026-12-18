# Theater Booking Application – Kotlin Spring Boot och JPA

## 1. Beskrivning

Detta projekt är en enkel teaterbokningsapplikation som utvecklats med Kotlin och Spring Boot.

Applikationen låter användaren välja en plats i teatern och kontrollera om platsen är tillgänglig.

Projektet har vidareutvecklats med Spring Data JPA och Hibernate för att spara information om teaterns platser i en H2-databas.

Teatern består av 15 rader med 36 platser per rad, vilket innebär totalt 540 platser.

## 2. Tekniker och verktyg

Projektet använder följande tekniker:

| Teknik | Version / Beskrivning |
|---|---|
| Kotlin | 2.2.21 |
| Java JDK | 21 |
| Spring Boot | 4.2.0 |
| Spring MVC | Web MVC |
| Thymeleaf | HTML-mallar |
| Spring Data JPA | Databasåtkomst |
| Hibernate | JPA-implementation |
| H2 Database | Relationsdatabas |
| Maven | Byggverktyg |
| IntelliJ IDEA|

## 3. Förutsättningar

För att köra projektet behöver man:

- Java JDK 21.
- Maven.
- IntelliJ IDEA eller en annan IDE som stöder Kotlin.
- Git för att hämta projektet från GitHub.

Kontrollera Java-installationen:

```bash
java -version
```

Kontrollera Maven-installationen:

```bash
mvn -version
```

## 4. Hämta projektet

Klona projektet från GitHub: 

```bash
git clone <DIN-GITHUB-URL>: https://github.com/p-hang/Kotlin_SpringBoot_och_JPA.git
```

Gå till projektmappen:

```bash
cd theater
```

Öppna projektet i IntelliJ IDEA.

## 5. Konfiguration

Applikationen använder H2 som databas.

Databasinställningarna finns i:

`src/main/resources/application.properties`

Databasen sparas som en fil i projektets arbetskatalog. Informationen finns därför kvar när applikationen startas om.

## 6. Starta applikationen

### Alternativ 1: IntelliJ IDEA

1. Öppna projektet i IntelliJ IDEA.
2. Vänta tills Maven har laddat ner alla beroenden.
3. Öppna huvudklassen med `@SpringBootApplication`.
4. Klicka på Run för att starta applikationen.

### Alternativ 2: Terminal

Kör följande kommandon i projektets rotmapp:

```bash
mvn clean
mvn spring-boot:run
```

När applikationen har startat kan den öppnas i webbläsaren.

## 7. Använda applikationen

Öppna:

`http://localhost:8080/`

Startsidan visar formuläret där användaren kan välja:

- Platsnummer.
- Rad.

Skicka formuläret för att kontrollera om den valda platsen är tillgänglig.

Applikationen söker efter platsen och visar resultatet på sidan.

## 8. Skapa initial data

För att skapa teaterns platser i databasen öppnar du:

`http://localhost:8080/bootstrap`

Funktionen `createInitialData()` kontrollerar först om databasen redan innehåller platser.

Om databasen är tom hämtas platserna från `TheaterService` och sparas med `seatRepository.saveAll()`.

Totalt skapas 540 platser.

Om databasen redan innehåller platser skapas inte nya poster.

## 9. Kontrollera databasen

H2 Console finns på:

`http://localhost:8080/h2-console`

Använd följande uppgifter:

| Inställning | Värde |
|---|---|
| JDBC URL | `jdbc:h2:file:./theater` |
| User Name | `sa` |
| Password | Lämnas tomt |

Klicka på Connect.

Kontrollera platserna med SQL:

```sql
SELECT * FROM SEATS;
```

Kontrollera antalet platser:

```sql
SELECT COUNT(*) FROM SEATS;
```

Förväntat resultat:

```text
540
```

## 10. Testa funktionaliteten

Följ dessa steg för att testa applikationen:

1. Starta applikationen.
2. Öppna `/bootstrap` för att skapa initialdata.
3. Kontrollera att 540 platser har sparats i databasen.
4. Öppna startsidan `/`.
5. Välj exempelvis plats A-1.
6. Skicka formuläret.
7. Kontrollera att resultatet visas på sidan.
8. Testa även att välja en plats som inte finns för att kontrollera felhanteringen.

## 11. Avslutning

Projektet visar hur Kotlin, Spring Boot, Spring MVC, Thymeleaf och Spring Data JPA kan användas tillsammans för att skapa en enkel webbapplikation.

Det visar även hur Hibernate hanterar kommunikationen mellan Kotlin-objekt och en relationsdatabas.