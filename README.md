# Maják - textová hra v Javě

Jednoduchá konzolová adventura pro školní seminární projekt. Hráč po bouři
opravuje maják, aby zachránil blížící se loď. Projekt vychází z GDD Maják.

## Tým
- Jan Končický
- Hugo Haufert
- Sebastián Skuba
- Michal Řezáč

## Požadavky

- JDK 17 nebo novější
- Maven 3.8 nebo novější

## Spuštění a testy

```bash
mvn test
mvn package
java -jar target/majak-1.0-SNAPSHOT.jar
```

V úvodní nabídce zadejte `nova`, `nacti` nebo `konec`.
Po spuštění hry lze zadávat například:

```
jdi sklad
vezmi denik
jdi pristav
jdi domek
mluv strazce
pouzij denik strazce
inventar
ukoly
uloz
nacti
prikazy
napoveda
```

Pohyb se zadává názvem sousední lokality: `pristav`, `sklad`, `domek`, `dilna`,
`strojovna`, `majak`. Příkaz `prikazy` vypíše všechny příkazy hry, `napoveda`
ukáže, co se dá dělat v aktuální lokalitě.
Příkazy se píší bez diakritiky, nezáleží na velikosti písmen.
Pro výhru je nutné získat klíč, otevřít dveře, instalovat pojistku a
ve věži použít `aktivuj svetlo`.
Některé volitelné předměty představují nástrahy a mohou hráče zabít.
Po smrti začne hra znovu, uložený soubor ale zůstane zachován.

## Data a ukládání

- `src/main/resources/lokality.txt` - názvy místností, slovo pro příkaz `jdi`, popisy,
  sousední lokality a pevné objekty (strážce, rozvaděč…)
- `src/main/resources/predmety.txt` - předměty, výchozí pozice a nástrahy včetně
  podmínek, kdy hráče zabijí (formát je popsán v hlavičce souboru)
- `ulozena_hra.txt` - uložení rozehrané hry v pracovním adresáři

Výchozí soubory v `resources` se při hraní nemění.
Příkaz `uloz` uloží pozici, stavy úkolů, dveří, elektřiny a jednotlivých
předmětů. Příkaz `nacti` všechny tyto údaje obnoví. Při poškozeném souboru
hra oznámí chybu a současný stav nepoškodí.

## Rozdělení práce

1. Herní svět, mapa, pohyb a konzole (`HerniSvet`, `Lokalita`, `NacitatLokality`).
2. Hráč, inventář, předměty a nástrahy (`Hrac`, `Predmet`, `NebezpecnyPredmet`).
3. Strážce a pravidla příběhu (`Strazce`, `Ukol`, `HerniPravidla`).
4. Ukládání, načítání a Maven (`UkladaniHry`, `pom.xml`).

JUnit testy jsou ve `src/test/java/majak` a spouští se příkazem `mvn test`.
