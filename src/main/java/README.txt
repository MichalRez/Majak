MAJAK - PRVNI CAST (OOP PRO ZACATECNIKY)

Obsah:
- Main.java             jen spusti hru
- HerniSvet.java        prikazy a pohyb hrace
- Lokalita.java         udaje o jedne mistnosti
- NacitatLokality.java  nacteni mistnosti ze souboru
- TypLokality.java      jednoduche enum se jmeny mistnosti
- lokality.txt          data pro mapu

JAK SPUSTIT:
1. Vloz vsechny soubory do jedne slozky.
2. Otevri terminal v teto slozce.
3. Zadej: javac -encoding UTF-8 *.java
4. Zadej: java Main

V IntelliJ IDEA lze mit .java v src a lokality.txt v korenove slozce projektu.
Soubor lokality.txt musi byt ve slozce, ze ktere program bezi (working directory).

Prikazy: jdi sever, jdi jih, jdi vychod, jdi zapad, prohledni, konec.

Data v lokality.txt:
TYP;NAZEV;POPIS;SEVER;JIH;VYCHOD;ZAPAD
Znak - znamena, ze cesta neexistuje.

Zatim nejsou implementovane predmety, inventar, dialogy ani odemykani dveri.
