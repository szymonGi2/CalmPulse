# Autism UX Guidelines — wytyczne projektowe

## Zasady nadrzędne
1. **Zero rozpraszaczy** — brak animacji dla samej animacji, brak popupów, reklam, promocji, banerów, onboardingu na kilka ekranów.
2. **Przewidywalność** — te same elementy zawsze w tym samym miejscu; brak niespodziewanych zmian układu.
3. **Niski kontrast, ciemne tło** — `#181A1B`, akcenty `#8DA399` i `#D4A373`. Bez czystej bieli i czystej czerni, bez neonów.
4. **Brak wykresów i zbędnych liczb** — stan komunikuj kolorem i prostym słowem, nie statystykami.
5. **Jeden ekran główny + ekran trybu wyciszenia.** Bez dolnej nawigacji i zakładek.

## Alerty
- **Żadnych głośnych alarmów ani dźwięków.**
- Tylko **łagodna wibracja** (krótki, miękki wzór, bez serii) oraz **przyciemnienie** ekranu.
- Powiadomienia bez dźwięku (niski priorytet / kanał cichy).

## Tryb wyciszenia
- Uruchamiany jednym, dużym przyciskiem ratunkowym lub automatycznie po przekroczeniu progu.
- **Automatycznie włącza tryb Nie Przeszkadzać (DND)** (`NotificationManager.setInterruptionFilter`, wymaga zgody `ACCESS_NOTIFICATION_POLICY`) i przywraca poprzedni filtr po wyjściu.
- Ekran przyciemniony, minimum elementów, jeden wyraźny sposób wyjścia.

## Wizualny przewodnik oddechowy
Wzorzec: **4 s wdech → 4 s pauza → 6 s wydech** (cykl 14 s).
- Pojedynczy, miękki okrąg, który rośnie (wdech), trwa (pauza) i się zmniejsza (wydech).
- Płynne easingi (np. `FastOutSlowInEasing`), bez gwałtownych zmian.
- Opcjonalnie jedno słowo pomocnicze („Wdech", „Pauza", „Wydech") — bez liczników i sekund na ekranie.
- Animacja oparta na `Animatable` / `rememberInfiniteTransition`, bez dźwięku.

## Tekst i komunikaty
- Krótkie, spokojne, w trybie oznajmującym. Bez wykrzykników, bez wielkich liter, bez ostrzegawczej czerwieni.
- Nie oceniamy użytkownika („Zbyt głośno") — opisujemy otoczenie i proponujemy wsparcie.

## Dostępność
- Duże cele dotykowe (min. 48 dp, przycisk ratunkowy znacznie większy).
- Szanuj systemowe ustawienie ograniczenia animacji, jeśli jest włączone.
