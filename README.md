# 77 CLIENT - Fabric 1.21.4

## Wymagania
- JDK 21
- Gradle 8.12 (lub IntelliJ IDEA z pluginem Gradle)
- Internet przy pierwszej kompilacji (pobiera Minecraft, mappingi Yarn i Fabric API)

## Kompilacja
1. Zbuduj: `./gradlew build` (Windows: `gradlew.bat build`)
2. Gotowy mod: `build/libs/77client-1.0.0.jar`

GitHub Actions buduje mod po każdym pushu. Plik `.jar` pobierzesz z sekcji **Actions → build → Artifacts**.

Test w grze bez instalacji: `./gradlew runClient`

## Instalacja
Skopiuj jar oraz Fabric API (dla 1.21.4) do `.minecraft/mods`, uruchom profil Fabric Loader 1.21.4.

## Sterowanie
- `N` - otwiera/zamyka GUI (zmienialne w KEYBINDS)
- LPM na module - ON/OFF, PPM - panel KEYBINDS
- Bindy modułów i klawisze akcji (Water/Cobweb Assist) domyślnie nieprzypisane
- Ustawienia: `.minecraft/config/77client.json`

## Ograniczenia (celowe)
- Fast Place NIE skraca opóźnienia stawiania (to cheat wykrywany przez anticheaty) - jest licznik bloków i ostrzeżenia.
- Water/Cobweb Assist tylko pokazują informacje i wybierają slot paska (jak klawisze 1-9); nic nie jest używane automatycznie.
- Brak manipulacji pakietami. Bindy obsługują klawiaturę (bez przycisków myszy).
