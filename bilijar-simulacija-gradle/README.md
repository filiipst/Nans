# 2D simulacija bilijara – JavaFX (robust)

**Šta sadrži**
- Java 17 + JavaFX
- Čiste klase: `Vec2`, `Ball`, `Pocket`, `Table`, `Physics`, `World`, `Renderer`, `App`
- Sudari: krug–krug, zid–krug, džepovi (rupe)
- Rešavanje sudara: impulsni model + korekcija penetracije
- Trenje/damping i koeficijent restitucije
- Nišanjenje štapom: drži miš za podešavanje smera i snage, pusti za udarac
- HUD: jačina udarca, trenje i reset

## Pokretanje (Gradle)
Potrebni su Java 17+ i internet (da Gradle povuče JavaFX):
```
./gradlew run      # macOS/Linux
gradlew.bat run    # Windows
```

## Pokretanje (ručno, bez Gradle-a)
Ako želiš ručno (javac/java), preuzmi JavaFX SDK i postavi PATH_TO_FX ka njegovom `lib` folderu:
```
javac --module-path %PATH_TO_FX% --add-modules javafx.controls -d out src/main/java/bilijar/*.java
java  --module-path %PATH_TO_FX% --add-modules javafx.controls -cp out bilijar.App
```

## Kontrole
- Miš: drži pritisnut levo dugme da nanišaniš i podešavaš snagu (duža strelica = jači udarac), pusti za udarac
- R: reset scene
- F: uvećaj/smanji trenje (tasteri `[` i `]`)
- ESC: pauza