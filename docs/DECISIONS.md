# Decyzje architektoniczne (ADR)

Nowe wpisy dopisujemy na końcu, numerując kolejno. Format: Kontekst → Decyzja → Konsekwencje.

---

## ADR-001: Architektura 100% offline dla prywatności audio
- **Status:** Zaakceptowana
- **Data:** 2026-12-11
- **Kontekst:** Aplikacja korzysta z mikrofonu do oceny hałasu otoczenia. Dla użytkowników neuroatypowych zaufanie i poczucie bezpieczeństwa są kluczowe; dane audio są wrażliwe.
- **Decyzja:** Brak backendu i uprawnienia `INTERNET`. Audio z `AudioRecord` jest analizowane wyłącznie w RAM (liczymy poziom dB, bufor odrzucamy) i nigdy nie jest zapisywane ani wysyłane. Ustawienia lokalnie w Jetpack DataStore.
- **Konsekwencje:** Pełna prywatność i działanie bez sieci. Brak synchronizacji między urządzeniami, zdalnej analityki i crash-reportingu.

## ADR-002: Wyłączanie czujnika światła przy zasłonięciu czujnika zbliżeniowego
- **Status:** Zaakceptowana
- **Data:** 2026-12-11
- **Kontekst:** Gdy telefon jest w kieszeni lub torbie, `Sensor.TYPE_LIGHT` zwraca bliskie zeru wartości, co nie odzwierciedla otoczenia użytkownika.
- **Decyzja:** Gdy `Sensor.TYPE_PROXIMITY` wykrywa zasłonięcie, wyłączamy analizę światła i opieramy się wyłącznie na poziomie hałasu. Po odsłonięciu analiza światła wraca (z krótkim debounce).
- **Konsekwencje:** Mniej fałszywych odczytów i mniejsze zużycie baterii. Przy schowanym telefonie nie wykryjemy przebodźcowania światłem.

## ADR-003: Ultra-prosty interfejs bez dolnej nawigacji w samej aplikacji
- **Status:** Zaakceptowana
- **Data:** 2026-12-11
- **Kontekst:** Grupa docelowa jest wrażliwa na nadmiar bodźców i niespodziewane zmiany; zbędne zakładki zwiększają obciążenie poznawcze.
- **Decyzja:** Jeden ekran główny (pulsujący wskaźnik + przycisk ratunkowy) i ekran trybu wyciszenia. Brak dolnej nawigacji, zakładek i zbędnych ekranów; ustawienia (np. czułość) minimalne i dostępne z ekranu głównego bez osobnej sekcji nawigacji.
- **Konsekwencje:** Prosta nawigacja i przewidywalność. Ograniczone miejsce na przyszłe funkcje — każda nowa musi się zmieścić w tym modelu albo uzasadnić zmianę ADR.

## ADR-004: Stałe poziomy hałasu sterują rozmiarem i kolorem bloba
- **Status:** Zaakceptowana
- **Data:** 2026-12-11
- **Kontekst:** Ekran główny ma pokazywać stan otoczenia bez liczb i wykresów (ADR-003, wytyczne UX).
- **Decyzja:** Enum `NoiseLevel` (QUIET, CALM, MODERATE, LOUD, VERY_LOUD) z progami w dB (0 / 35 / 55 / 70 / 85, do kalibracji na urządzeniu) i `fromDb()`. Blob (`SensitivityBlob`) zmienia rozmiar (74–100%) i kolor (od chłodnego niebiesko-szarego, przez szałwię i oliwkę, do ciepłej terracotty i gliny — bez alarmowej czerwieni). Przejścia trwają 1,8 s, ruch jest wolny (morfing 11 s, puls 4,5 s) i wyłączany przy wyłączonych animacjach systemowych.
- **Konsekwencje:** Stan komunikujemy kolorem i kształtem zamiast liczbami. Poziomy są niezależne od czułości (Low/Medium/High), która decyduje tylko o tym, kiedy aplikacja reaguje. Progi dB trzeba skalibrować.

## ADR-005: Ekrany Compose jako bezstanowe, ViewModel tylko we wrapperze
- **Status:** Zaakceptowana
- **Data:** 2026-12-11
- **Kontekst:** `@Preview` nie potrafi wywołać funkcji z wymaganym `ViewModel`, więc ekran z `viewModel` w parametrach nie dawał podglądu.
- **Decyzja:** `HomeScreen(viewModel)` tylko zbiera `uiState` (`collectAsStateWithLifecycle`) i wywołuje bezstanowe `HomeContent(uiState)`. Podglądy dotyczą wyłącznie funkcji bezstanowych. Stan UI to `CalmPulseUiState`, a `ViewModel` tworzy `MainActivity` przez `by viewModels()`.
- **Konsekwencje:** Podglądy działają bez ViewModelu, a ekrany łatwo testować. Kolejne ekrany stosują ten sam wzorzec (stateful wrapper + stateless content).
