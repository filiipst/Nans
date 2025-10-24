# 2D simulacija bilijara – JavaFX (simple)

## Zahtevi
- Java 11+
- JavaFX (ako nije u JDK-u, dodajte VM argumente ili koristite IDE sa JavaFX podrškom)

## Pokretanje (primer sa `javac`/`java` i JavaFX modulima)
1) Preuzmite JavaFX SDK i postavite putanju do lib direktorijuma (npr. `PATH_TO_FX`).
2) Kompajlirajte:
   javac --module-path %PATH_TO_FX% --add-modules javafx.controls Main.java
3) Pokrenite:
   java --module-path %PATH_TO_FX% --add-modules javafx.controls Main

## Upotreba
- Klik mišem ispred bele kugle: udarac u smeru ka kugli (snaga = slider 'Snaga udarca').
- Podesite trenje i resetujte scenu po potrebi.