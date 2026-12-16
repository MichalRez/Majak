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
nacti autosave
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
- `ulozena_hra.txt` - ruční uložení rozehrané hry v pracovním adresáři
- `autosave.txt` - automatické uložení po každém tahu, který změní stav hry

Výchozí soubory v `resources` se při hraní nemění.
Příkaz `uloz` uloží pozici, stavy úkolů, dveří, elektřiny a jednotlivých
předmětů. Příkaz `nacti` všechny tyto údaje obnoví, `nacti autosave` načte
poslední automatické uložení. Při poškozeném souboru hra oznámí chybu
a současný stav nepoškodí.

## Rozdělení práce

Třída `HerniSvet` zpracovává všechny příkazy, proto ji sdílíme – každý
odpovídá za metody, které patří k jeho části.

1. **Herní svět, mapa, pohyb a konzole**
   - `Main`, `Lokalita`, `TypLokality`, `NacitatLokality`, `lokality.txt`
   - v `HerniSvet`: hlavní smyčka `spust`, rozdělení příkazů `vykonej`, `jdi`,
     `prohledni`, `zalomText`
2. **Hráč, inventář, předměty a nástrahy**
   - `Hrac`, `Predmet`, `NebezpecnyPredmet`, `NacitatPredmety`, `predmety.txt`
   - v `HerniSvet`: `vezmi`, `poloz`, `inventar`, `restartPoSmrti`
3. **Strážce, pravidla příběhu a nápověda**
   - `Strazce`, `Ukol`, `HerniPravidla`, `HerniStav`
   - v `HerniSvet`: `pouzij`, `prikazy`, `napoveda`
4. **Ukládání, načítání, autosave a Maven**
   - `UkladaniHry`, `pom.xml`
   - v `HerniSvet`: `uloz`, `nacti`, `autosave`, `novaHra`, `nastavStav`

## Testy

JUnit testy jsou ve `src/test/java/majak` a spouští se příkazem `mvn test`.
Testy ke své části píše každý člen týmu sám:

- `HerniSvetTest` – pohyb, mapa, zamčené cesty, výpis a zalamování (část 1),
  nástrahy a smrt hráče (část 2)
- `HerniPravidlaTest` – strážce, úkoly a použití předmětů (část 3)
- `UkladaniHryTest`, `AutosaveTest` – ukládání a načítání (část 4)
