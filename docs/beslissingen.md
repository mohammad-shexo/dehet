# Beslissingen – eigen lidwoordcontrole

De eigen controle gebruikt `gender.tsv` (CentreForDigitalHumanities/dutch-plurals, BSD-3-Clause).
Formaat: twee kolommen gescheiden door een tab, `article` en `group`. Het lidwoord is `de`, `het`,
`de/het` (beide mogelijk) of `-` (eigennamen en afkortingen). De lijst wordt bij het opstarten één keer
in een `Map<String, String>` geladen, met het woord in kleine letters als sleutel.

Algemene regel: **bij twijfel niets melden.** Een gemiste fout is minder erg dan een juiste zin die
als fout wordt aangeduid.

## 1. "het" als voornaamwoord ("ik zie het.", "het regent")

- **Wat de app doet:** er wordt alleen een fout gemeld als het volgende woord in de lijst staat.
  Staat er een leesteken direct achter het lidwoord ("het." of "het,"), dan wordt het volgende woord
  niet gecontroleerd, want daar eindigt de zin of het zinsdeel.
- **Waarom:** "ik zie het." en "het is" geven zo geen melding.
- **Beperking:** de lijst bevat ook zelfstandige naamwoorden die eruitzien als een werkwoord, bv.
  `de regent` en `de was`. "Het regent" en "het was koud" worden daardoor onterecht gemeld
  ("de regent", "de was"). De app kent geen woordsoorten en kan dat niet onderscheiden.
  LanguageTool (volgende stap) doet dat wel en dient hier als vergelijking.

## 2. Bijvoeglijk naamwoord ertussen ("de grote huis")

- **Wat de app doet:** alleen het woord **direct** na het lidwoord wordt gecontroleerd.
- **Waarom:** dit is de eenvoudigste aanpak en ze is goed uit te leggen.
- **Beperking:** "de grote huis" wordt niet als fout gezien. Bovendien staat `de grote` zelf in de
  lijst (als zelfstandig naamwoord: "de grote van de klas"). Daardoor wordt het correcte
  "het grote huis" onterecht gemeld als "de grote". Hetzelfde kan gebeuren met andere bijvoeglijke
  naamwoorden die als zelfstandig naamwoord in de lijst staan.

## 3. Meervoud ("de huizen")

- **Wat de app doet:** niets melden.
- **Hoe:** `gender.tsv` bevat alleen enkelvouden (`huis` staat erin, `huizen` niet). Een meervoud
  is dus een onbekend woord en wordt overgeslagen (zie punt 6). Er is geen aparte meervoudsregel nodig.
- **Beperking:** een fout als "het huizen" wordt niet gevonden. Woorden die alleen in het meervoud
  bestaan en wél in de lijst staan (bv. `de afbraakprijzen`) worden gewoon gecontroleerd.

## 4. Woorden met zowel "de" als "het" (bv. `boek`, `pak`, `balkon`)

- **Wat de app doet:** overslaan, nooit als fout melden.
- **Hoe:** deze woorden krijgen in de map de waarde `de/het`. Staat een woord twee keer in de lijst
  (met en zonder hoofdletter, bv. `Android` en `android`) met een verschillend lidwoord, dan krijgt
  het ook `de/het`.

## 5. Hoofdletters en leestekens

- **Wat de app doet:** de tekst wordt op witruimte gesplitst. Bij het lidwoord worden alleen
  leestekens vooraan verwijderd ("(de" → "de"). Bij het woord erna worden leestekens vooraan en
  achteraan verwijderd ("huis," en "huis." → "huis"). Alles wordt in kleine letters vergeleken,
  dus "De huis" wordt gevonden. Een streepje in het midden blijft staan ("3FM-app").
- **Beperking:** de foute en juiste vorm worden in kleine letters getoond ("de huis → het huis"),
  ook als de tekst met een hoofdletter begon.

## 6. Onbekende woorden

- **Wat de app doet:** niets melden.
- **Waarom:** de lijst bevat ongeveer 24.000 woorden, maar geen vervoegingen, meervouden of
  samenstellingen die er niet in staan. Een onbekend woord kan dus correct zijn.
- Regels met `-` (eigennamen/afkortingen) en kapotte regels in het bestand (bv. `hh	kabinetslid`)
  worden bij het inlezen overgeslagen.

## 7. Verkleinwoorden (-je, -tje)

- **Wat de app doet:** verkleinwoorden worden alleen gecontroleerd als ze in de lijst staan.
  Er is geen aparte regel "een woord op -je is altijd het".
- **Waarom:** de lijst bevat al 453 verkleinwoorden met `het` (bv. `hondje`, `kopje`, `tafeltje`),
  dus "de hondje" wordt gevonden. Een regel op de uitgang -je zou ook woorden raken die geen
  verkleinwoord zijn, bv. `de kastanje`, `de bonje`, `de plunje` of `de flottielje`. Volgens de
  algemene regel (bij twijfel niets melden) is er daarom geen extra regel.
- **Beperking:** een verkleinwoord dat niet in de lijst staat, wordt overgeslagen (zie punt 6).
  "de boompje", "de fietsje" en "de stoeltje" worden dus niet als fout gemeld.
