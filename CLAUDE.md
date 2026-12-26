# CalmPulse

## Cel projektu
Ultra-prosta, jednoekranowa aplikacja offline pomagająca osobom neuroatypowym (spektrum autyzmu) unikać przebodźcowania sensorycznego poprzez dyskretny monitoring otoczenia i natychmiastowy tryb wyciszenia.

## Stack technologiczny
- Kotlin, Jetpack Compose (Material 3)
- Architektura MVVM / MVI
- Coroutines & Flow
- Jetpack DataStore (ustawienia, m.in. poziom czułości)
- Foreground Service: `AudioRecord` + `Sensor.TYPE_LIGHT` + `Sensor.TYPE_PROXIMITY`
- Brak backendu — 100% lokalnie i prywatnie (audio analizowane w RAM, nigdy zapisywane ani wysyłane)

## Zasady UI/UX
- Maksymalna prostota: jeden ekran główny + ekran trybu wyciszenia. Brak zbędnych zakładek i dolnej nawigacji.
- Niski kontrast, stonowane kolory. Domyślnie ciemny motyw, a przy jasnym motywie systemu miękki jasny (nie biały), czytelny dla ciemnego tekstu (ADR-020). Kolory ekranów czytaj przez `MaterialTheme.calmColors`, nie wprost ze stałych z `Color.kt`. Paleta ciemna:
  - tło: `#181A1B`
  - akcenty: `#8DA399` (szałwiowa zieleń), `#D4A373` (ciepły piaskowy)
- Brak wykresów i zbędnych liczb.
- Języki aplikacji: angielski (domyślny), niemiecki, hiszpański, francuski, polski, portugalski — wg języka systemu (ADR-025). Żadnych literalnych tekstów w kodzie: każdy napis to klucz w `res/values/strings.xml` **i** w `values-de/es/fr/pl/pt` (pilnuje tego `LocalizationTest`). Modele trzymają `@StringRes`, nie `String`.
- Szczegóły: `docs/skills/autism-ux-guidelines.md`, logika czujników: `docs/skills/sensory-logic.md`.

## Dokumentacja projektu
- `docs/DECISIONS.md` — decyzje architektoniczne (ADR)
- `docs/PROGRESS.md` — aktualny stan prac / checklista MVP
- `docs/skills/` — wiedza domenowa projektu
- `docs/design/figma-reference.md` (+ `figma-reference.png`) — opis i screenshot makiet z Figmy; to referencja, nie kopiujemy 1:1

## Reguła pracy dla AI
Po każdej większej zmianie lub wdrożeniu funkcji **automatycznie**:
1. dopisz podsumowanie (nowy ADR lub wpis) do `docs/DECISIONS.md`,
2. zaktualizuj aktualny stan prac w `docs/PROGRESS.md`.

## Konwencje
- Odpowiadaj po polsku; identyfikatory w kodzie po angielsku.
- Nie dodawaj zależności sieciowych, analityki ani crash-reportingu wysyłającego dane.
