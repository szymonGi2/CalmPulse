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
