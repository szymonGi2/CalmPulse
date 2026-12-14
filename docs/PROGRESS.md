# Postęp prac — CalmPulse

**Aktualny stan:** Projekt Androida (`CalmPulseApp`) założony, motyw Material 3 gotowy, ekran główny w trakcie (koło zmieniające rozmiar i kolor wg poziomu hałasu, przycisk ratunkowy, przycisk wyciszenia). Pomiar hałasu działa (`SoundMeter`, poziom `NoiseLevel` zmienia się z dB) — do sprawdzenia i skalibrowania na prawdziwym urządzeniu.
**Następny krok:** test na urządzeniu i kalibracja `CALIBRATION_OFFSET_DB` oraz progów dB; potem selektor czułości i tryb wyciszenia.

## Checklista MVP
- [x] 1. Konfiguracja projektu i motywu Material 3 (paleta w `Color.kt`, typografia Roboto w `Type.kt`, motyw tylko ciemny)
- [ ] 2. Ekran główny z pulsującym wskaźnikiem i przyciskiem ratunkowym
  - [x] Tytuł i okrągły przycisk wyciszenia (48 dp, ikona `unmuted_icon`)
  - [x] Koło (`NoiseCircle`) — rozmiar i kolor zależne od `NoiseLevel` (zastąpiło animowany blob)
  - [x] Przycisk „Calm Me Down Now” (wygląd; brak akcji)
  - [x] `HomeScreen` / `HomeContent` (state hoisting) + podglądy
  - [ ] Selektor czułości Low / Medium / High (+ zapis w DataStore)
  - [x] Przycisk w prawym górnym rogu włącza/wyłącza nasłuch (`startListening` / `stopListening`), ikona `unmuted_icon` ↔ `muted_icon`
  - [x] Akcja przycisku ratunkowego: przejście do `CalmDownScreen` (nawigacja `NavHost`)
- [ ] 3. Tryb wyciszenia z animacją oddechu i DND
  - [x] `CalmDownScreen`: widok z tekstem, kołem `BreathingExerciseCircle`, wyborem dźwięk/wibracja (z ikonami) i przyciskiem „Back” wracającym do Home; podział na `CalmDownScreenVM` + `CalmDownScreen` (ADR-014)
  - [ ] Akcja „Start breathing exercises” i ekran „Before breathing” z makiety
  - [ ] Dopasować `CalmDownScreenUiTest` / `NavigationUiTest` do nowych napisów
  - [ ] Animacja oddechu (4 s – 4 s – 6 s)
  - [ ] Automatyczne włączanie i przywracanie DND
- [ ] 4. Foreground Service z obsługą mikrofonu i czujników
  - [x] Uprawnienie `RECORD_AUDIO` w manifeście
  - [x] `SoundMeter`: odczyt `AudioRecord` w kawałkach 100 ms, przeliczenie na dB (tylko RAM)
  - [x] Zmiana `NoiseLevel` wg progów dB (wygładzanie + histereza), `startListening()` / `stopListening()`
  - [x] Zgoda na mikrofon w runtime (`MainActivity`)
  - [ ] Czujniki światła i zbliżeniowy
  - [x] Foreground Service (`NoiseMonitorService`, typ `microphone`, ciche powiadomienie z przyciskiem „Stop”) — nasłuch w tle
  - [x] Opcja `runInBackground` w `CalmPulseUiState` (domyślnie włączona)
  - [x] Jedno łagodne powiadomienie przy głośnym środowisku (`LOUD` i wyżej), kanał `loud_environment`
  - [ ] Przełącznik „działaj w tle” w UI i zapis w DataStore
  - [ ] Test w tle na prawdziwym urządzeniu (Android 12+, 14+)

## Testy
- [x] Jednostkowe (JVM, 40): `NoiseLevel`, `LoudAlertPolicy` (w tym symulacja 24 h), matematyka dB `SoundMeter`, strażnik prywatności (`PrivacyGuardTest`: brak uprawnień sieciowych, brak bibliotek sieciowych/analitycznych, brak zapisu na dysk, brak logów, serwis niewyeksportowany)
- [x] Instrumentalne / UI (Compose, 25): `HomeScreenUiTest`, `CalmDownScreenUiTest`, `NavigationUiTest` (w tym regresja białego ekranu), `SoundMeterInstrumentedTest` (prawdziwy mikrofon, zwalnianie, brak plików), `CalmPulseViewModelInstrumentedTest`
- [ ] Testy na prawdziwym telefonie i w tle (Doze, oszczędzanie baterii), kalibracja dB względem miernika
- Uruchamianie: `./gradlew :app:testDebugUnitTest`; UI: `ANDROID_SERIAL=<emulator> ./gradlew :app:connectedDebugAndroidTest` (ustaw serial, żeby nie dotykać telefonu — po testach aplikacja jest odinstalowywana)

## Zrobione
- [x] Dokumentacja startowa: `CLAUDE.md`, `docs/DECISIONS.md`, `docs/PROGRESS.md`
- [x] Skille projektu w `docs/skills/` (`sensory-logic.md`, `autism-ux-guidelines.md`)
- [x] Skille Antigravity w `.antigravity/skills/` + `.agents/skills.json` (`calmpulse-autism-ux`, `calmpulse-privacy-and-sensors`, `calmpulse-verify-and-test`, `calmpulse-adr-and-progress`)
- [x] Status Line Claude Code (`.claude/statusline.sh` + `.claude/settings.json`)
- [x] Referencja z Figmy w `docs/design/` (opis + screenshot)
- [x] Szkielet projektu Androida, motyw, paleta i typografia
- [x] Poziomy hałasu `NoiseLevel` (QUIET, CALM, MODERATE, LOUD, VERY_LOUD) z progami w dB
