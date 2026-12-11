# Sensory Logic — zasady działania czujników

## Źródła danych
| Czujnik | Zastosowanie |
|---|---|
| `AudioRecord` | poziom hałasu otoczenia (dB), analiza wyłącznie w RAM |
| `Sensor.TYPE_LIGHT` | jasność / migotanie otoczenia (lux) |
| `Sensor.TYPE_PROXIMITY` | wykrycie schowania telefonu (kieszeń, torba) |

## Reguła kieszeni (proximity)
- Gdy `TYPE_PROXIMITY` wykrywa zasłonięcie (wartość < `maximumRange`, zwykle „near"), telefon uznajemy za schowany.
- **Wtedy wyłączamy analizę światła** (`TYPE_LIGHT` jest bezużyteczny w kieszeni — daje fałszywe „ciemno") i opieramy się **wyłącznie na poziomie hałasu**.
- Po odsłonięciu czujnika zbliżeniowego analiza światła wraca (z krótkim debounce, ok. 1–2 s, by uniknąć migotania stanu).
- Rejestruj/wyrejestruj listener światła zgodnie ze stanem proximity (oszczędność baterii).

## Prywatność audio
- `AudioRecord` czyta bufory PCM, liczy RMS/dB i **od razu je odrzuca**.
- Żadnego zapisu na dysk, żadnego cache, żadnego wysyłania — dane audio istnieją tylko w RAM.
- W stanie aplikacji trzymamy wyłącznie pochodną wartość (poziom), nigdy surowe próbki.

## Poziomy czułości
Ustawiane w DataStore, domyślnie `Medium`. Wartości progowe są punktem wyjścia — kalibrować w testach.

| Poziom | Próg hałasu (dB) | Próg światła (lux) | Czas utrzymania przed alertem |
|---|---|---|---|
| `Low` | ~85 | ~10 000 | ~10 s |
| `Medium` | ~75 | ~5 000 | ~6 s |
| `High` | ~65 | ~2 500 | ~3 s |

- Alert wymaga utrzymania przekroczenia przez zadany czas (unikamy reakcji na pojedynczy trzask).
- Wygładzaj pomiary (średnia krocząca) przed porównaniem z progiem.
- W trybie „kieszeń" obowiązuje wyłącznie próg hałasu.

## Implementacja
- Pomiary eksponuj jako `Flow`; połączenie stanu proximity + hałas + światło w jednym `combine`.
- Wszystko działa w Foreground Service z trwałym, dyskretnym powiadomieniem.
- Wymagane uprawnienia: `RECORD_AUDIO`, `FOREGROUND_SERVICE` (+ typ `microphone`), `POST_NOTIFICATIONS`.
