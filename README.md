# DeHet – teller en lidwoordcontrole voor Nederlandse tekst

Schoolproject voor het vak Java Advanced (EHB). Short-Burst Project - **Spring Boot**.

## Wat doet de app?

De gebruiker plakt een Nederlandse tekst in een formulier. De app doet drie dingen:

1. **Tellen:** hoe vaak "de" en "het" als los woord voorkomen, en welk lidwoord wint (of gelijkspel).
   "hetzelfde" en "deur" tellen niet mee.
2. **Eigen lidwoordcontrole:** bij elk lidwoord wordt het volgende woord opgezocht in de woordenlijst
   `gender.tsv`. "de huis" wordt gemeld met de juiste vorm "het huis".
3. **Controle met LanguageTool:** de tekst gaat door de lokale LanguageTool-bibliotheek, die foute
   lidwoorden vindt en uitlegt waarom.

De resultaten van beide controles staan naast elkaar, zodat je ze kunt vergelijken.

![Screenshot van DeHet](docs/screenshot.png)

## Installeren en starten

### 1. Vereisten

- **JDK 21 of nieuwer.** Controleer je versie in een terminal:
  ```bash
  java -version
  ```
  Het getal achter `version` moet 21 of hoger zijn.
- **Maven hoeft niet apart geïnstalleerd te worden:** de Maven Wrapper (`mvnw` / `mvnw.cmd`) zit in het project.
- **Internet bij de eerste build:** Maven downloadt dan Spring Boot en LanguageTool (± 110 MB).
  Dat kan enkele minuten duren. Daarna werkt alles offline; LanguageTool draait lokaal.
- Optioneel: **IntelliJ IDEA** en **Git**.

### 2. De code ophalen

Met Git:

```bash
git clone https://github.com/mohammad-shexo/dehet.git
```

Of: pak de zip uit. In beide gevallen heb je een map `dehet` met daarin het bestand `pom.xml`.

### 3a. Starten in IntelliJ IDEA

1. **File → Open…** en kies de map `dehet` (de map met `pom.xml`). Kies **Trust Project** als dat gevraagd wordt.
2. Wacht tot IntelliJ klaar is met het laden van het Maven-project (voortgangsbalk rechtsonder).
3. Controleer de JDK: **File → Project Structure… → Project → SDK** moet 21 of hoger zijn.
   Staat er niets, kies dan een geïnstalleerde JDK of via **Download JDK…**.
4. Open `src/main/java/ms/dev/dehet/DehetApplication.java` en klik op de groene **▶** naast `main`
   → **Run 'DehetApplication'**.
5. Wacht tot onderaan in het Run-venster `Started DehetApplication in … seconds` staat.
6. Open **http://localhost:8080** in je browser.
7. Stoppen: de rode **■** knop in het Run-venster.

### 3b. Starten vanuit de terminal

Ga eerst naar de projectmap:

```bash
cd dehet
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

Windows:

```bat
mvnw.cmd spring-boot:run
```

Wacht tot `Started DehetApplication in … seconds` verschijnt en open **http://localhost:8080**.
Stoppen: **Ctrl + C** in de terminal.

Of als jar:

```bash
./mvnw clean package
java -jar target/dehet-0.0.1-SNAPSHOT.jar
```

### Problemen oplossen

| Probleem | Oplossing |
|---|---|
| `Port 8080 was already in use` | Stop het andere programma op poort 8080, of start op een andere poort: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` (of `java -jar target/dehet-0.0.1-SNAPSHOT.jar --server.port=8081`) en open http://localhost:8081 |
| `release version 21 not supported` of een andere fout over de Java-versie | De JDK is te oud. In IntelliJ: stap 3 hierboven. In de terminal: installeer JDK 21+ en controleer met `java -version` |
| `permission denied: ./mvnw` (macOS / Linux) | Maak het script uitvoerbaar: `chmod +x mvnw` |
| De browser toont niets en in de terminal staan alleen meldingen over Mockito of een "Java agent" | Je hebt de tests gestart in plaats van de app. Start de app zoals hierboven beschreven |

### Snelheid

Gemeten op een Mac:

| | Tijd |
|---|---|
| Opstarten | ± 3 à 4 s (LanguageTool wordt bij het opstarten geladen en opgewarmd) |
| Controle van een tekst (± 300 woorden) | ± 0,01 à 0,07 s |

## Gebruikte Spring Boot-onderdelen

| Onderdeel | Waar in de code |
|---|---|
| Projectopzet via Spring Initializr met starters (`spring-boot-starter-webmvc`, `-thymeleaf`, `-validation`, `spring-boot-devtools`) | `pom.xml` |
| `@SpringBootApplication` | `DehetApplication.java` |
| Spring MVC: `@Controller`, `@GetMapping("/")`, `@PostMapping("/tel")`, `@RequestParam`, `Model` | `controller/DeHetController.java` |
| Thymeleaf: formulier en resultaten (`th:if`, `th:each`, `th:text`) | `src/main/resources/templates/index.html` |
| `@Service` + dependency injection via de constructor (zonder `@Autowired`) | `service/*.java`, `controller/DeHetController.java` |
| Spring Boot Test: `@WebMvcTest`, `MockMvc`, `@MockitoBean` | `controller/DeHetControllerTest.java` |
| `@SpringBootTest` (de hele app start op) | `DehetApplicationTests.java` |

Daarnaast: de Java-bibliotheek **LanguageTool** en de woordenlijst **gender.tsv** (zie bronvermelding).

## Structuur

Basispackage: `ms.dev.dehet`

```
controller/
  DeHetController          GET / toont het formulier, POST /tel verwerkt de tekst
service/
  TelService               telt "de" en "het" met Pattern/Matcher (\bde\b, \bhet\b)
  WoordenlijstService      leest gender.tsv één keer bij het opstarten in een Map
  LidwoordControleService  eigen controle: kijkt naar het woord direct na de/het
  LanguageToolService      één JLanguageTool-instantie, houdt alleen de lidwoordregels over
model/
  TelResultaat             aantal de/het, winnaar of gelijkspel (record)
  LidwoordFout             fout van de eigen controle, bv. "de huis → het huis" (record)
  LanguageToolFout         fout van LanguageTool: fragment, uitleg, suggesties (record)
```

## Tests

**In IntelliJ IDEA:** klik met de rechtermuisknop op de map `src/test/java` → **Run 'All Tests'**.

**In de terminal** (in de map `dehet`):

```bash
./mvnw clean test
```

Op Windows: `mvnw.cmd clean test`. Onderaan moet `Tests run: 37, Failures: 0, Errors: 0` en `BUILD SUCCESS` staan.

37 tests, allemaal groen:

| Testklasse | Aantal | Wat |
|---|---|---|
| `TelServiceTest` | 8 | tellen, "hetzelfde"/"deur" tellen niet, hoofdletters, winnaar en gelijkspel |
| `WoordenlijstServiceTest` | 5 | gender.tsv wordt ingelezen, opzoeken, `de/het`, onbekende woorden |
| `LidwoordControleServiceTest` | 10 | "de huis" is fout, meervoud, voornaamwoord "het.", leestekens, hoofdletters |
| `LanguageToolServiceTest` | 9 | de drie lidwoordregels, kleine letter aan het begin, bekende beperkingen |
| `DeHetControllerTest` | 4 | `@WebMvcTest`: GET /, POST met tekst, POST met lege tekst, getoonde pagina |
| `DehetApplicationTests` | 1 | de volledige Spring-context start op |

Gebruik altijd `clean`: zonder `clean` kan een oude `.class` in `target/` blijven staan.

## Beperkingen

### Eigen controle (gender.tsv)

Algemene regel: bij twijfel niets melden. De volledige keuzes staan in
[`docs/beslissingen.md`](docs/beslissingen.md).

- Alleen het woord **direct** na het lidwoord wordt bekeken: "de grote huis" wordt niet gevonden.
- **Valse meldingen:** sommige woorden staan als zelfstandig naamwoord in de lijst, bv. `de regent`,
  `de was` en `de grote`. Daardoor worden de correcte zinnen "het regent", "het was koud" en
  "het grote huis" onterecht gemeld. De app kent geen woordsoorten.
- Meervouden staan niet in de lijst en worden overgeslagen ("het huizen" wordt niet gevonden).
- Verkleinwoorden die niet in de lijst staan, worden overgeslagen ("de boompje").
- Woorden met beide lidwoorden (`boek`, `pak`) worden nooit als fout gemeld.

### LanguageTool

- Alleen de lidwoordregels `HET_FIETS`, `DE_IPV_HET` en `DE_ONVERWACHT` worden getoond;
  spelling, stijl enz. worden weggefilterd.
- LanguageTool werkt met patronen op de context van de zin en vindt niet elke fout:
  "Ik zie het auto." en "Het grote boom staat daar." worden niet gevonden.
  "Ik heb het auto gekocht." wel.
- De regel `UPPERCASE_SENTENCE_START` staat uit: anders verdringt de melding "zin begint niet met een
  hoofdletter" de lidwoordfout ("het auto is rood.").

De twee controles vullen elkaar aan: de eigen controle vindt "Ik zie het auto.", LanguageTool
geeft terecht geen melding bij "Het regent.". Voorbeelden staan in
[`docs/demoteksten.md`](docs/demoteksten.md).

## Bronvermelding en licenties

| Bron | Gebruik | Licentie |
|---|---|---|
| [Spring Boot](https://spring.io/projects/spring-boot) | framework | Apache License 2.0 |
| [Thymeleaf](https://www.thymeleaf.org/) | HTML-templates | Apache License 2.0 |
| [LanguageTool](https://languagetool.org/) (`org.languagetool:language-nl:6.8`, [GitHub](https://github.com/languagetool-org/languagetool)) | lidwoordcontrole | GNU LGPL 2.1 of later |
| [dutch-plurals](https://github.com/CentreForDigitalHumanities/dutch-plurals) – `gender.tsv`, © 2024 Centre for Digital Humanities, Utrecht University | woordenlijst met lidwoorden | BSD 3-Clause |

- `gender.tsv` staat ongewijzigd in `src/main/resources/data/`. De volledige licentietekst staat in
  [`src/main/resources/data/LICENSE-dutch-plurals.txt`](src/main/resources/data/LICENSE-dutch-plurals.txt).
- LanguageTool wordt als Maven-dependency gebruikt en niet aangepast.
