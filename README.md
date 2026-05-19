# PaintJava

Jednostavna Java Swing aplikacija za crtanje grafickih objekata napravljena za OOUP laboratorijsku vjezbu.

## Preduvjeti

- Java JDK 8 ili noviji
- Eclipse IDE for Java Developers ili terminal s dostupnim `javac` i `java` naredbama

## Pokretanje iz Eclipsea

1. Otvori Eclipse.
2. Odaberi `File > Import > Existing Projects into Workspace`.
3. Kao root direktorij odaberi ovaj projekt.
4. Pokreni klasu `hr.fer.ooup.main`.

## Pokretanje iz terminala

U root direktoriju projekta pokreni:

```powershell
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin hr.fer.ooup.main
```

Ako koristis Command Prompt umjesto PowerShella:

```bat
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
java -cp bin hr.fer.ooup.main
del sources.txt
```

## Struktura projekta

- `src/` - izvorni Java kod
- `bin/` - kompajlirane klase, generira se lokalno i ne salje se na GitHub
- `.classpath`, `.project`, `.settings/` - Eclipse konfiguracija projekta
