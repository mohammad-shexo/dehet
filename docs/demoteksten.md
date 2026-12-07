# Demoteksten

Plak de tekst in het tekstvak op http://localhost:8080 en klik op **Tel**.
Alle resultaten hieronder zijn nagekeken in de draaiende app.

## 1. Gelijkspel, geen fouten

```
De kat slaapt op het dak. Het huis staat naast de boom.
```

| | Resultaat |
|---|---|
| Telling | de: 2, het: 2 → **gelijkspel** |
| Eigen controle | geen foute lidwoorden |
| LanguageTool | geen foute lidwoorden |

## 2. Fouten die beide controles vinden

```
Ik heb het auto gekocht. De huis is groot. Wij hebben het tafel gekocht.
```

| | Resultaat |
|---|---|
| Telling | de: 1, het: 2 → winnaar **het** |
| Eigen controle | het auto → de auto · de huis → het huis · het tafel → de tafel |
| LanguageTool | het auto → de auto · De → Het · het tafel → de tafel (elk met uitleg) |

## 3. De controles verschillen

```
Het regent. Ik zie het auto. Het grote boom staat daar.
```

| | Resultaat |
|---|---|
| Telling | de: 0, het: 3 → winnaar **het** |
| Eigen controle | het regent → de regent · het auto → de auto · het grote → de grote |
| LanguageTool | geen foute lidwoorden |

Uitleg per zin:

| Zin | Eigen controle | LanguageTool | Wie heeft gelijk? |
|---|---|---|---|
| Het regent. | meldt "de regent" | niets | LanguageTool: "regent" is hier een werkwoord, maar `de regent` staat als zelfstandig naamwoord in gender.tsv |
| Ik zie het auto. | meldt "de auto" | niets | eigen controle: LanguageTool heeft geen patroon dat bij deze zin past |
| Het grote boom staat daar. | meldt "de grote" | niets | toevallig de eigen controle, maar om de verkeerde reden: juist is "de grote boom". De eigen controle kijkt alleen naar "grote" (staat als `de grote` in de lijst) en niet naar "boom"; dezelfde melding komt ook bij het correcte "het grote huis". LanguageTool vindt de fout niet |
