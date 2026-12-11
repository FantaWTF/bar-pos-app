# Bar POS - Android App

Bar-/POS-system bygget som native Android-app i Kotlin med Jetpack Compose.
Kan bruges af enhver klub: barens navn, klubnavn, logo og MobilePay-nummer sættes i appen.

## Version 2.0

- Mørkt design optimeret til Samsung Galaxy Tab A9+ (11", 1920 x 1200, liggende)
- Opsætningsguide ved første start: barens navn, klubnavn, logo, MobilePay-nummer og ny admin-PIN
- 20 indbyggede logoer, eller upload klubbens eget billede
- 5 visninger af varerne: fliser, store fliser, kompakt, liste og grupperet
- Kvittering efter hvert køb med "Fortryd"
- Let sne over skærmen i december (kan slås fra)
- Holder skærmen tændt, mens baren er åben (kan slås fra)

## Funktioner

- **POS Salgsside** - Vælg medlem, tilføj produkter til kurv, registrer køb på konto
- **Saldostyring** - Hvert medlem har en løbende saldo der vises i realtid
- **MobilePay QR-betaling** - Genererer QR-kode med MobilePay deep link for nem betaling.
  Nummeret er et 5-cifret MobilePay-nummer (standard) eller et 8-cifret telefonnummer.
  Beløbet er i hele kroner, og beskeden er barens navn, medlemmets navn og dato
  (fx `FKNF Bar - Anna Sørensen - 12.12.2026`). Priser kan kun være hele kroner.
- **Købshistorik** - Se alle transaktioner med filtrering og detaljer
- **Admin panel** med PIN-login:
  - Brugerstyring (opret, rediger, deaktiver medlemmer)
  - Produktstyring (produkter og kategorier)
  - Salgsstatistik (omsætning, top-produkter, salg per kategori/medlem)
  - Indstillinger (logo, bar-navn, klubnavn, MobilePay-nummer, visning af varer, sne, PIN-kode, CSV-eksport)

## Teknologi

- Kotlin + Jetpack Compose (Material 3), skrifttypen Poppins (SIL Open Font License, se `docs/licenses`)
- Room database (lokal SQLite)
- MVVM arkitektur
- Landscape-only layout optimeret til Samsung Galaxy Tab A9+ (11")

## Sæt appen på tabletten

Åbn `docs/hent/Hent-Bar-POS.html` på en pc, og scan QR-koden med tablettens kamera.
Koden peger på den nyeste udgivelse:
https://github.com/FantaWTF/bar-pos-app/releases/latest/download/Bar-POS.apk

## Første opsætning

Første gang appen åbnes, starter opsætningsguiden. Den sætter barens navn, klubnavn, logo,
MobilePay-nummer og en ny admin-PIN (standardkoden `1234` kan ikke vælges). Alt kan ændres
senere under Admin › Indstillinger. Derefter oprettes kategorier, produkter og medlemmer under Admin.

## Betalingsflow

1. Vælg et medlem på POS-skærmen
2. Tilføj produkter til kurven
3. Tryk "Skriv på <navn>" - beløbet trækkes fra medlemmets saldo. Kvitteringen har "Fortryd"
4. Når medlemmet vil betale: Tryk "Betal saldo"
5. En QR-kode vises som medlemmet scanner med sin telefon
6. MobilePay åbner med korrekt beløb
7. Bartenderen bekræfter betalingen med "Betaling modtaget"
8. Saldoen nulstilles

## Byg selv

Kræver JDK 17 og Android SDK 36.

```
./gradlew assembleDebug          # app til test
./gradlew testDebugUnitTest      # tests og skærmbilleder (docs/screenshots)
./gradlew assembleRelease        # signeret app-fil
```

Release-udgaven signeres med klubbens nøgle, som ligger uden for repoet i
`../bar-pos-app-signing` (`signing.properties` + nøglefilen). Mangler mappen, bygges
release-udgaven usigneret. Opdateringer skal signeres med samme nøgle, ellers kan de ikke
installeres oven på den gamle app.

Klikbar forhåndsvisning til pc: `python docs/prototype/byg.py` laver én HTML-fil, der kan
åbnes i Chrome (F11 for fuld skærm).
