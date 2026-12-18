# Answers – Kotlin Spring Boot och JPA

## Del 1: Kotlin och Spring Boot

### 1. MainController och Spring MVC

#### 1.1 Förklara syftet med MainController i applikationen. Beskriv hur controllern samverkar med modellen, vyn, TheaterService och BookingService.

`MainController` fungerar som en länk mellan användarens webbläsare och applikationens övriga delar. Den tar emot HTTP-anrop, hanterar användarens inmatning och bestämmer vilken vy som ska visas.

Controllern samverkar med flera delar:

**Model**

`Model` används för att skicka information från controllern till vyn. I projektet används modellen exempelvis för att skicka ett objekt av typen `CheckAvailabilityBackingBean` till Thymeleaf.

```kotlin
model.addAttribute("bean", bean)
```

På så sätt kan HTML-sidan använda informationen från objektet.

**Vyn – Thymeleaf**

Thymeleaf används för att skapa HTML-sidor som visar information för användaren. I projektet används vyn för att visa formuläret där användaren kan välja en plats och kontrollera om den är ledig.

Controllern returnerar namnet på vyn som ska visas:

```kotlin
return "seatBooking"
```

Spring MVC använder då motsvarande Thymeleaf-mall.

**TheaterService**

`TheaterService` ansvarar för informationen om teaterns platser. Den innehåller funktioner för att hitta en plats och hämta information om platserna.

Controllern använder exempelvis `TheaterService` för att hitta den plats som användaren har valt.

**BookingService**

`BookingService` ansvarar för logiken kring bokningar. I den här övningen används den för att kontrollera om en viss plats är ledig.

Controllern anropar:

```kotlin
val isFree = bookingService.isSeatFree(seat)
```

På så sätt behöver controllern inte själv innehålla all logik för bokningshanteringen.

#### 1.2 Vad händer när användaren skickar formuläret för att kontrollera en plats?

När användaren skickar formuläret skickas ett HTTP POST-anrop till `/checkAvailability`.

Spring MVC använder `@ModelAttribute` för att hämta formulärets värden och koppla dem till ett objekt av typen `CheckAvailabilityBackingBean`.

Exempel:

```kotlin
@PostMapping("/checkAvailability")
fun checkAvailability(
    @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
    model: Model
): String {
    val seat = theaterService.find(
        bean.selectedSeatNum,
        bean.selectedSeatRow
    )

    if (seat == null) {
        bean.result = "The selected seat does not exist."
    } else {
        val isFree = bookingService.isSeatFree(seat)

        bean.result = if (isFree) {
            "Seat ${seat.seatRow}-${seat.num} is available."
        } else {
            "Seat ${seat.seatRow}-${seat.num} is already booked."
        }
    }

    model.addAttribute("bean", bean)
    return "seatBooking"
}
```

Först söker `TheaterService` efter den valda platsen. Om platsen finns kontrollerar `BookingService` om den är ledig. Därefter uppdateras resultatet i backing bean.

Slutligen skickas objektet tillbaka till modellen och samma Thymeleaf-vy visas med resultatet.

---

### 2. Kotlin jämfört med Java

Kotlin har flera fördelar jämfört med Java när man utvecklar Spring Boot-applikationer.

**1. Nullsäkerhet**

Kotlin har inbyggt stöd för nullsäkerhet. Det gör det lättare att undvika vanliga fel, till exempel `NullPointerException`.

Man kan ange om en variabel får innehålla null eller inte.

```kotlin
var name: String = "Anna"
var result: String? = null
```

I projektet är detta användbart när en sökning efter en plats inte hittar något resultat. Då kan funktionen returnera `null` i stället för att orsaka ett fel.

**2. Mindre och tydligare kod**

Kotlin kräver ofta mindre kod än Java för att utföra samma sak. Man behöver exempelvis inte skriva semikolon efter varje rad och kan använda typinferens.

```kotlin
val seat = theaterService.find(1, 'A')
```

Här behöver man inte skriva variabelns typ eftersom Kotlin kan förstå vilken typ den har.

Det gör koden lättare att läsa och underhålla.

**3. Data classes**

Kotlin har `data class`, som automatiskt genererar funktioner som `equals()`, `hashCode()` och `toString()`.

Det är användbart när man arbetar med objekt som främst innehåller data, exempelvis DTO-klasser.

**4. Smart casts och when**

Kotlin har funktioner som gör koden enklare att skriva. Exempelvis kan man använda `when` i stället för flera `if`-satser.

I Theater-projektet används `when` för att bestämma priset och beskrivningen för olika platser.

```kotlin
return when {
    row >= 14 -> BigDecimal("14.50")
    num <= 3 || num >= 34 -> BigDecimal("16.50")
    row == 1 -> BigDecimal("21.00")
    else -> BigDecimal("18.00")
}
```

Det gör villkoren tydliga och lätta att förstå.

---

### 3. Förbättra find()-funktionen

#### a. Vilket problem kan uppstå med den ursprungliga implementationen om platsen inte finns?

Om den ursprungliga funktionen använder `first()` för att söka efter en plats kan ett undantag uppstå om ingen plats matchar sökningen.

Exempel:

```kotlin
fun find(num: Int, row: Char): Seat {
    return seats.first {
        it.num == num && it.seatRow == row
    }
}
```

Om platsen inte finns kastar Kotlin ett `NoSuchElementException`.

Det innebär att applikationen kan få ett fel i stället för att hantera situationen på ett kontrollerat sätt.

#### b. Skriv om funktionen så att den kan hantera situationen där platsen inte finns.

Vi kan använda `firstOrNull()` i stället för `first()`.

```kotlin
fun find(num: Int, row: Char): Seat? {
    return seats.firstOrNull {
        it.num == num && it.seatRow == row
    }
}
```

`firstOrNull()` returnerar den första plats som matchar sökningen. Om ingen plats hittas returneras `null`.

Returtypen ändras därför från `Seat` till `Seat?`.

#### c. Vilka andra delar av koden påverkas av att funktionens returtyp ändras?

De delar av applikationen som anropar `find()` påverkas eftersom funktionen nu kan returnera `null`.

Tidigare kunde koden utgå från att ett `Seat`-objekt alltid returnerades. Nu måste man kontrollera om resultatet faktiskt innehåller en plats innan man använder objektets egenskaper eller skickar det vidare till en annan funktion.

Kotlin hjälper till att upptäcka detta genom sin nullsäkerhet.

#### d. Visa hur MainController behöver uppdateras.

Controllern behöver kontrollera om platsen finns innan den anropar `BookingService`.

```kotlin
@PostMapping("/checkAvailability")
fun checkAvailability(
    @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
    model: Model
): String {

    val seat = theaterService.find(
        bean.selectedSeatNum,
        bean.selectedSeatRow
    )

    if (seat == null) {
        bean.result = "The selected seat does not exist."
    } else {
        val isFree = bookingService.isSeatFree(seat)

        bean.result = if (isFree) {
            "Seat ${seat.seatRow}-${seat.num} is available."
        } else {
            "Seat ${seat.seatRow}-${seat.num} is already booked."
        }
    }

    model.addAttribute("bean", bean)
    return "seatBooking"
}
```

På detta sätt kan applikationen hantera både situationen där platsen finns och situationen där den saknas utan att ett undantag behöver uppstå.

---

## Del 2: Kotlin JPA-övningar

### 1. Seat och SeatRepository

#### 1.1 Förklara rollen av Seat-entiteten och SeatRepository i applikationen.

`Seat` är en JPA-entitet som representerar en plats i teatern. Varje objekt motsvarar en rad i databastabellen.

Klassen är markerad med `@Entity`, vilket talar om för JPA att klassen ska hanteras som en entitet och kunna sparas i databasen.

Exempel:

```kotlin
@Entity
@Table(name = "SEATS")
class Seat(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var seatRow: Char = 'A',
    var num: Int = 0,
    var price: BigDecimal = BigDecimal.ZERO,
    var description: String = ""
)
```

`SeatRepository` används för att kommunicera med databasen. Det är ett interface som ärver från `JpaRepository`.

```kotlin
interface SeatRepository : JpaRepository<Seat, Long>
```

Genom att ärva från `JpaRepository` får vi färdiga metoder för att exempelvis spara, hämta, uppdatera och ta bort platser.

#### 1.2 Hur samverkar de med Hibernate och databasen?

JPA är ett API som beskriver hur Java- och Kotlin-objekt kan hanteras i en relationsdatabas. Hibernate är den JPA-implementation som används i projektet.

När applikationen startar läser Hibernate informationen från `Seat`-entiteten och använder den för att skapa eller uppdatera motsvarande databastabell.

När vi exempelvis anropar:

```kotlin
seatRepository.save(seat)
```

hanterar Spring Data JPA anropet och Hibernate utför den nödvändiga SQL-operationen mot databasen.

På samma sätt kan vi använda:

```kotlin
seatRepository.findAll()
```

för att hämta alla platser.

Vi behöver alltså inte skriva SQL-frågor manuellt för de vanligaste databasoperationerna.

---

### 2. Nullsäkerhet i Kotlin och JPA

Kotlin har ett inbyggt system för nullsäkerhet som hjälper utvecklaren att undvika fel som uppstår när man försöker använda ett värde som är `null`.

#### Skillnaden mellan nullable och non-nullable

En non-nullable variabel får inte innehålla `null`.

```kotlin
var name: String = "Anna"
```

En nullable variabel kan innehålla antingen ett värde eller `null`.

```kotlin
var name: String? = null
```

Frågetecknet efter typen betyder att variabeln är nullable.

#### Varför kan ett databasgenererat ID behöva vara nullable?

I `Seat`-entiteten har vi:

```kotlin
var id: Long? = null
```

När vi skapar ett nytt `Seat`-objekt har det ännu inte sparats i databasen. Därför har det inget ID ännu.

När objektet sparas använder databasen `@GeneratedValue` för att skapa ett ID automatiskt.

Därför behöver ID-fältet kunna innehålla `null` innan objektet sparas.

#### Hur hanterar man ett värde som eventuellt är null?

Kotlin erbjuder flera sätt att hantera nullable värden.

**1. Kontrollera om värdet är null**

```kotlin
if (seat == null) {
    println("Seat does not exist")
} else {
    println(seat.seatRow)
}
```

**2. Safe call (`?.`)**

```kotlin
val row = seat?.seatRow
```

Om `seat` är null returneras null i stället för att ett fel uppstår.

**3. Elvis-operator (`?:`)**

```kotlin
val row = seat?.seatRow ?: 'A'
```

Om `seat` eller dess rad saknas används standardvärdet `'A'`.

Dessa funktioner gör det möjligt att hantera värden som kan saknas på ett säkert sätt.

---

### 3. Skapa initial data

Funktionen `createInitialData()` i `MainController` används för att skapa och spara de första platserna i databasen.

Exempel:

```kotlin
@GetMapping("/bootstrap")
fun createInitialData(model: Model): String {
    if (seatRepository.count() == 0L) {
        val seats = theaterService.getSeats()
        seatRepository.saveAll(seats)
    }

    return homePage(model)
}
```

Funktionen fungerar steg för steg på följande sätt:

**1. Kontrollera databasen**

```kotlin
seatRepository.count()
```

Den kontrollerar hur många platser som redan finns i databasen.

Villkoret `== 0L` betyder att platserna bara ska sparas om databasen är tom.

**2. Hämta information om platserna**

```kotlin
val seats = theaterService.getSeats()
```

`TheaterService` skapar och innehåller information om teaterns platser. Informationen består bland annat av rad, platsnummer, pris och beskrivning.

I projektet skapas 15 rader med 36 platser i varje rad, vilket ger totalt 540 platser.

**3. Spara platserna i databasen**

```kotlin
seatRepository.saveAll(seats)
```

`saveAll()` tar emot en lista med platser och sparar dem i databasen.

Spring Data JPA använder Hibernate för att omvandla objekten till SQL-operationer. Hibernate skickar sedan SQL-kommandon till H2-databasen.

**4. Visa startsidan**

```kotlin
return homePage(model)
```

När platserna har sparats anropas `homePage()`.

Den skapar ett nytt `CheckAvailabilityBackingBean`, lägger till objektet i modellen och returnerar namnet på Thymeleaf-vyn.

På så sätt visas startsidan efter att initialdata har skapats.

---

### 4. Hämta platser från databasen

Vi kan lägga till följande metod i `SeatRepository` för att hämta alla platser på rad A:

```kotlin
interface SeatRepository : JpaRepository<Seat, Long> {

    fun findBySeatRow(seatRow: Char): List<Seat>
}
```

Metoden tar emot en rad, exempelvis `'A'`, och returnerar alla platser som tillhör den raden.

Exempel på användning:

```kotlin
val seatsInRowA = seatRepository.findBySeatRow('A')
```

Spring Data JPA kan skapa databasfrågan automatiskt utifrån metodens namn.

`findBy` betyder att vi vill söka efter poster.

`SeatRow` motsvarar egenskapen `seatRow` i `Seat`-entiteten.

Spring Data JPA använder alltså namnet på metoden och entitetens egenskaper för att skapa rätt fråga.

Vi behöver därför inte skriva SQL manuellt.

---

### 5. Vanlig klass eller data class?

I JPA använder vi en vanlig Kotlin-klass för `Seat` i stället för en `data class`.

En vanlig klass är ofta ett bättre val för JPA-entiteter eftersom en entitet har en egen identitet och sin egen livscykel i databasen.

Det finns flera egenskaper hos `data class` som kan skapa problem när den används som JPA-entitet.

**1. Automatiskt genererad equals() och hashCode()**

En `data class` genererar automatiskt `equals()` och `hashCode()` utifrån egenskaperna i konstruktorn.

För en JPA-entitet kan detta bli problematiskt eftersom vissa egenskaper kan ändras efter att objektet har sparats i databasen. ID:t kan exempelvis vara null när objektet skapas och få ett värde senare.

Det kan påverka hur objektet fungerar i exempelvis en `Set` eller andra samlingar.

**2. Automatiskt genererad copy()**

En `data class` har en `copy()`-funktion som kan skapa en kopia av objektet.

För en JPA-entitet är det viktigt att förstå att varje entitet representerar en specifik identitet i databasen. Att kopiera en entitet kan skapa förvirring kring dess ID och databasidentitet.

**3. Data classes är final som standard**

Kotlin-klasser är final som standard, och det gäller även `data class`.

Hibernate kan behöva använda proxy-klasser för vissa JPA-funktioner. Därför behöver entiteter kunna öppnas och ärvas från när det behövs.

I projektet används därför en vanlig klass för `Seat`, tillsammans med Kotlin JPA-konfigurationen.

---

### 6. Databasgenererade ID:n

I `Seat`-entiteten används två annoteringar för att hantera ID:t:

```kotlin
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
var id: Long? = null
```

**1. Vad gör annoteringarna?**

`@Id` markerar vilken egenskap som är primärnyckel i databastabellen.

`@GeneratedValue` talar om att ID:t ska genereras automatiskt.

`GenerationType.IDENTITY` innebär att databasen ansvarar för att skapa ID-värdet när en ny rad sparas.

**2. När får ID:t sitt värde?**

När ett nytt `Seat`-objekt skapas är ID:t null.

När objektet sparas i databasen genererar databasen ett ID. Hibernate hämtar sedan det genererade värdet och kopplar det till objektet.

**3. Varför deklareras ID som Long? och får startvärdet null?**

`Long?` betyder att ID:t kan innehålla ett långt heltal eller null.

När ett nytt objekt skapas har det ännu inte fått något databasgenererat ID. Därför behöver egenskapen kunna vara null.

Exempel:

```kotlin
val seat = Seat(
    seatRow = 'A',
    num = 1,
    price = BigDecimal("21.00"),
    description = "Best View"
)
```

Här är `seat.id` null eftersom objektet ännu inte har sparats.

När vi sedan anropar:

```kotlin
seatRepository.save(seat)
```

sparas objektet i databasen och får ett automatiskt genererat ID.