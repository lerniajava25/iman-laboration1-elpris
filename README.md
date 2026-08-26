# ElprisAnalysator

En Java-baserad konsolapplikation för att hämta och analysera aktuella svenska elpriser.

Projektet är utvecklat som Laboration 1 i Systemutveckling Java.

## Funktioner

Programmet kan:

- välja elområde: SE1, SE2, SE3 eller SE4
- hämta dagens elpriser från ett externt API
- omvandla prisdata till timpriser
- visa lägsta, högsta och genomsnittliga elpris
- sortera timpriser från lägst till högst
- hitta de billigaste fyra sammanhängande timmarna
- hantera felaktiga menyval och elområden

## Meny

När programmet startas visas följande meny:

1. Välj elområde (SE1, SE2, SE3, SE4)
2. Min, Max och Medelpris
3. Sortera priser (lägst till högst)
4. Bästa laddningstid (4h sammanhängande)
e. Avsluta

Användaren måste först välja elområde innan analysfunktionerna kan användas.

## Teknik

Projektet använder:

- Java 17
- Maven
- Java HttpClient
- Jackson för JSON-hantering
- Git och GitHub

## API

Programmet hämtar svenska elpriser från ett externt API.

Prisdata innehåller bland annat:

- SEK_per_kWh
- time_start
- time_end

Dagens API-data kan innehålla priser per kvart. Programmet grupperar därför informationen till timpriser innan analyserna genomförs.

## Projektstruktur

```text
src/main/java/
├── ApiService.java
├── HourlyPrice.java
├── Main.java
├── PriceAnalyzer.java
└── PriceEntry.java