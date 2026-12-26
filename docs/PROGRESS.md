# Postęp prac — CalmPulse

**Aktualny stan:** wersja testowa 0.1.0. Działają: ekran główny z pomiarem hałasu i selektorem czułości, tryb wyciszenia (oddech, deszcz, wibracja), lista cichych miejsc, ustawienia z 6 językami i nasłuch w tle z cichym powiadomieniem. Aplikacja została przetestowana na prawdziwym telefonie.
**Następny krok:** kalibracja `CALIBRATION_OFFSET_DB` i progów dB względem miernika.

## Checklista MVP
- [x] 1. Konfiguracja projektu i motywu Material 3 (paleta w `Color.kt`, typografia Roboto w `Type.kt`, motyw ciemny + miękki jasny według ustawienia systemu, ADR-020)
- [ ] 2. Ekran główny z pulsującym wskaźnikiem i przyciskiem ratunkowym
  - [x] Tytuł i okrągły przycisk wyciszenia (48 dp, ikona `unmuted_icon`)
  - [x] Animowany blob (`SensitivityBlob`) — rozmiar i kolor zależne od `NoiseLevel` (przywrócony zamiast prostego koła `NoiseCircle`, ADR-015)
  - [x] Przycisk „Calm Me Down Now” (wygląd; brak akcji)
  - [x] `HomeScreen` / `HomeContent` (state hoisting) + podglądy
  - [x] Selektor czułości Low / Medium / High z zapisem w DataStore; alert po hałasie utrzymanym ponad próg czułości (ADR-028)
  - [x] Napis „Listening” / „Muted” obok przycisku wyciszenia, żeby stan nasłuchu był zrozumiały bez zgadywania ikony (ADR-021)
  - [x] Przycisk „I don't feel good here” pod „Calm Me Down Now” (tylko wygląd, bez akcji; ADR-022)
  - [x] „I Don't Feel Good Here” → `LocationSelectScreen` („Where do you want to go?”, lista `QuietPlaces`: Library, Park, Quiet Cafe, Museum, Botanical Garden) → Google Maps z wyszukiwaniem `geo:0,0?q=<fraza>` najbliżej użytkownika, z awaryjnym otwarciem w przeglądarce (ADR-023); lista miejsc jako karty z ikoną i opisem (ADR-024)
  - [x] Pytanie o przybliżoną lokalizację tylko po naciśnięciu „I Don't Feel Good Here”; odmowa nie blokuje listy. Przy wyłączonej lokalizacji w telefonie: informacja i przycisk „Turn on location” na liście miejsc (ADR-027)
  - [x] Ekran prywatności opisuje mikrofon, lokalizację i powiadomienia w 6 językach (`docs/PRD.md`, P1–P2)
  - [x] Języki: angielski (domyślny), niemiecki, hiszpański, francuski, polski, portugalski; język wg ustawień systemu, inne języki → angielski; wybór języka aplikacji w ustawieniach Androida 13+ (ADR-025)
  - [x] Ustawienia: ikona na ekranie głównym → `SettingsScreen` (karta „Mikrofon i powiadomienia” → `PrivacyInfoScreen`, lista języków z „język systemu”) (ADR-026)
  - [ ] Sprawdzić wybór języka na prawdziwym Androidzie 12 lub starszym (gałąź z preferencjami i `AppLocale.wrap` nie była uruchamiana)
  - [ ] Dać tłumaczenia do sprawdzenia osobom znającym dany język (zwłaszcza uspokajające teksty); ewentualnie osobny `values-pt-rPT`
  - [ ] Dopracować frazy wyszukiwania na prawdziwym telefonie (np. „quiet cafe” vs „cafe”) i ewentualnie dodać kolejne miejsca w enumie `QuietPlaces`
  - [x] Przycisk w prawym górnym rogu włącza/wyłącza nasłuch (`startListening` / `stopListening`), ikona `unmuted_icon` ↔ `muted_icon`
  - [x] Akcja przycisku ratunkowego: przejście do `CalmDownScreen` (nawigacja `NavHost`)
- [ ] 3. Tryb wyciszenia z animacją oddechu i DND
  - [x] `CalmDownScreen`: widok z tekstem, kołem `BreathingExerciseCircle`, wyborem dźwięk/wibracja (z ikonami) i przyciskiem „Back” wracającym do Home; podział na `CalmDownScreenVM` + `CalmDownScreen` (ADR-014)
  - [ ] Akcja „Start breathing exercises” i ekran „Before breathing” z makiety
  - [x] `CalmDownScreenUiTest` / `NavigationUiTest` dopasowane do nowych napisów i przycisków
  - [x] Animacja oddechu: trzy koncentryczne okręgi (jak w pierwszej Figmie) rosną przy wdechu i maleją przy wydechu (ADR-016); czasy faz w `CalmPulseUiState` (obecnie 4 s – 4 s – 4 s, wytyczne mówią o wydechu 6 s)
  - [x] Przycisk Start / Stop dla wybranej opcji; „Gentle Vibration” wibruje delikatnie (ADR-017)
  - [x] „Rain Sounds”: zapętlone odtwarzanie `res/raw/rain_sound.mp3` przez `MediaPlayer` (ADR-018)
  - [x] Uspokajające teksty na ekranie wyciszenia: lista `calmingMessages` (12 par tytuł + podtytuł), inny tekst przy każdej wizycie (ADR-019)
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
  - Przełącznik „działaj w tle” nie jest potrzebny; nasłuch w tle jest zawsze włączony, gdy aplikacja słucha (ADR-030)
  - [ ] Test w tle na prawdziwym urządzeniu (Android 12+, 14+)

## Testy
- [x] Jednostkowe (JVM, 91): `QuietPlacesTest` (adresy `geo:` i przeglądarkowy, kodowanie), `ThemeContrastTest` (kontrast WCAG obu motywów, jasny motyw nie jest biały), `CalmingMessagesTest` (treść uspokajających tekstów: niepuste, unikalne, krótkie, bez wykrzykników i poleceń; `SoothingOption`; stan domyślny), `NoiseLevel`, `LoudAlertPolicy` (w tym symulacja 24 h), matematyka dB `SoundMeter`, strażnik prywatności (`PrivacyGuardTest`: brak uprawnień sieciowych, brak bibliotek sieciowych/analitycznych, brak zapisu na dysk, brak logów, serwis niewyeksportowany)
- [x] Instrumentalne / UI (Compose, 97, wszystkie przechodzą na emulatorze): `HomeScreenUiTest`, `CalmDownScreenUiTest` (teksty z listy, przyciski start/stop ćwiczenia, wybór i start/stop opcji, cele dotyku ≥ 48 dp), `LocationPermissionUiTest` (kiedy pada pytanie o lokalizację), `NavigationUiTest` (w tym regresja białego ekranu i zmiana tekstu przy każdej wizycie), `SoundMeterInstrumentedTest` (prawdziwy mikrofon, zwalnianie, brak plików), `CalmPulseViewModelInstrumentedTest` (m.in. rotacja tekstów, wibracja/deszcz, licznik oddechu)
- [x] Test na prawdziwym telefonie (wykonany przez właściciela projektu)
- [ ] Dłuższe działanie w tle (Doze, oszczędzanie baterii) i kalibracja dB względem miernika
- Uruchamianie: `./gradlew :app:testDebugUnitTest`; UI: `ANDROID_SERIAL=<emulator> ./gradlew :app:connectedDebugAndroidTest` (ustaw serial, żeby nie dotykać telefonu — po testach aplikacja jest odinstalowywana)

## Zrobione
- [x] Identyfikator aplikacji pod Google Play: `io.github.szymongi2.calmpulse` (ADR-031)
- [x] Dokumentacja startowa: `CLAUDE.md`, `docs/DECISIONS.md`, `docs/PROGRESS.md`
- [x] Skille projektu w `docs/skills/` (`sensory-logic.md`, `autism-ux-guidelines.md`)
- [x] Skille Antigravity w `.antigravity/skills/` + `.agents/skills.json` (`calmpulse-autism-ux`, `calmpulse-privacy-and-sensors`, `calmpulse-verify-and-test`, `calmpulse-adr-and-progress`)
- [x] Status Line Claude Code (`.claude/statusline.sh` + `.claude/settings.json`)
- [x] Referencja z Figmy w `docs/design/` (opis + screenshot)
- [x] Szkielet projektu Androida, motyw, paleta i typografia
- [x] Poziomy hałasu `NoiseLevel` (QUIET, CALM, MODERATE, LOUD, VERY_LOUD) z progami w dB
