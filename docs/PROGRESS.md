# Postęp prac — CalmPulse

**Aktualny stan:** Projekt Androida (`CalmPulseApp`) założony, motyw Material 3 gotowy, ekran główny w trakcie (animowany blob zależny od poziomu hałasu, przycisk ratunkowy, przycisk wyciszenia). Pomiar hałasu jeszcze nie działa — ekran na razie zawsze pokazuje `CALM`.
**Następny krok:** pomiar hałasu w `SoundMeter` (`AudioRecord` w RAM → dB → `NoiseLevel.fromDb`), podpięcie pod `CalmPulseViewModel.ListenToSurroundings()` i prośba o uprawnienie `RECORD_AUDIO` w runtime.

## Checklista MVP
- [x] 1. Konfiguracja projektu i motywu Material 3 (paleta w `Color.kt`, typografia Roboto w `Type.kt`, motyw tylko ciemny)
- [ ] 2. Ekran główny z pulsującym wskaźnikiem i przyciskiem ratunkowym
  - [x] Tytuł i okrągły przycisk wyciszenia (48 dp, ikona `unmuted_icon`)
  - [x] Animowany blob (`SensitivityBlob`) — rozmiar i kolor zależne od `NoiseLevel`
  - [x] Przycisk „Calm Me Down Now” (wygląd; brak akcji)
  - [x] `HomeScreen` / `HomeContent` (state hoisting) + podglądy
  - [ ] Selektor czułości Low / Medium / High (+ zapis w DataStore)
  - [ ] Ikona stanu wyciszonego (`muted_icon`) i przełączanie
  - [ ] Akcja przycisku ratunkowego (przejście do trybu wyciszenia)
- [ ] 3. Tryb wyciszenia z animacją oddechu i DND
- [ ] 4. Foreground Service z obsługą mikrofonu i czujników
  - [x] Uprawnienie `RECORD_AUDIO` w manifeście
  - [ ] `SoundMeter`: odczyt `AudioRecord`, przeliczenie na dB (tylko RAM)
  - [ ] Zgoda na mikrofon w runtime
  - [ ] Czujniki światła i zbliżeniowy

## Zrobione
- [x] Dokumentacja startowa: `CLAUDE.md`, `docs/DECISIONS.md`, `docs/PROGRESS.md`
- [x] Skille projektu w `docs/skills/` (`sensory-logic.md`, `autism-ux-guidelines.md`)
- [x] Status Line Claude Code (`.claude/statusline.sh` + `.claude/settings.json`)
- [x] Referencja z Figmy w `docs/design/` (opis + screenshot)
- [x] Szkielet projektu Androida, motyw, paleta i typografia
- [x] Poziomy hałasu `NoiseLevel` (QUIET, CALM, MODERATE, LOUD, VERY_LOUD) z progami w dB
