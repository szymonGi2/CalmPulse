# Referencja wizualna z Figmy

Plik: `docs/design/figma-reference.png` (trzy makiety obok siebie; wersja zaktualizowana 2026-12-14, zastępuje poprzednią z dwoma ekranami i blobem). Wyższe kadrowanie ucina tytuły ramek u góry, ale widać wszystkie trzy ekrany.

**Jak używać:** to inspiracja i punkt odniesienia dla układu, proporcji i nastroju, **nie specyfikacja do kopiowania 1:1**. Gdy coś w kodzie lub w ustaleniach z użytkownikiem różni się od makiety, wygrywa kod i ustalenia. Kolory i typografia są już w kodzie: `ui/theme/Color.kt`, `ui/theme/Type.kt` (nie duplikuj ich tutaj).

## Co się zmieniło względem poprzedniej wersji
- Blob zniknął. Wszystkie trzy ekrany mają **zwykłe, płaskie koło** w jednym ciemnozielonym kolorze, bez gradientu, obrysu, poświaty i koncentrycznych pierścieni (zgodne z ADR-013).
- Doszedł **trzeci ekran „Before breathing”** (wstęp przed ćwiczeniem oddechowym).
- Chipy „Rain Sound” i „Gentle Vibration” to dwa osobne przyciski obok siebie, nie połączona kontrolka.

## Ekran 1: Home („CalmPulse”)
Tło `HomeCharcoal`. Od góry:
1. **Pasek górny:** tytuł „CalmPulse” po lewej, okrągły przycisk wyciszenia po prawej. W makiecie widać stan wyciszony (przekreślony głośnik); stan „unmuted” to osobna ikona.
2. **Koło ze statusem:** płaskie, ciemnozielone, wyśrodkowane. W środku „Calm Environment” (duży tekst) i pod nim „Sound: Low • Light: Pocket mode” (mały, Regular). Na makiecie koło ma stały rozmiar; w aplikacji jego rozmiar i kolor zależą od poziomu hałasu (ADR-004, ADR-013).
3. **Sensitivity:** mała etykieta, pod nią poziomy segmentowany przełącznik w kształcie pigułki: `Low | ✓ Medium | High`. Zaznaczona opcja ma wypełnienie `MutedSage`, ciemny tekst i ptaszek. Pozostałe opcje to jasny tekst na ciemnym tle z obrysem kontrolki.
4. **Przycisk „Calm Me Down Now”:** pełna szerokość, pigułka w `SoftTerracotta`, płaski, tekst `DarkTerracottaInk`. Padding tekstu 95 dp poziomo / 19 dp pionowo (potwierdzone przez użytkownika).

## Ekran 2: Breathing („CalmPulse · Breathing”)
Tło `BreathingCharcoal` (ciemniejsze niż Home). Od góry:
1. **Plakietka „Do Not Disturb Active”:** mała pigułka wyśrodkowana u góry, ikona „zakaz” (kółko z kreską) + tekst, wypełnienie i obrys `QuietModeBadge*`.
2. **Koło oddechowe:** płaskie, ciemnozielone, ten sam rozmiar i kolor co koło na Home; **bez pierścieni**. W środku „Breathe In... 4s” / „Breathe Out... 4s”. Animacja oddechu (4 s wdech – 4 s pauza – 6 s wydech, `docs/skills/autism-ux-guidelines.md`) polega więc na zmianie rozmiaru tego koła.
3. **Dwa chipy obok siebie** (osobne pigułki z odstępem): „✓ Rain Sound” (aktywny: wypełnienie `ActiveChipSurface`, obrys `MutedTeal`, ptaszek) i „Gentle Vibration” (nieaktywny: tylko obrys `QuietOutline`, ikona wibracji).
4. **Przycisk „I Feel Better (Exit)”:** pełna szerokość, pigułka tylko z obrysem `QuietOutline`, bez wypełnienia, tekst `BreathingSecondaryText`.

## Ekran 3: Before breathing („CalmPulse · Before breathing”) — nowy
Tło `BreathingCharcoal`. Wstęp przed ćwiczeniem; wygląda jak ekran 2, ale z innym dołem:
1. **Plakietka „Do Not Disturb Active”** u góry, jak na ekranie 2.
2. **Koło** (to samo, płaskie) z tekstem „Guided breathing” (duży) i pod nim dwie linie opisu: „Breathe in for 4 seconds, then out for 4 seconds.” (mały).
3. **Chipy** „✓ Rain Sound” i „Gentle Vibration”, identyczne jak na ekranie 2.
4. **Dwa przyciski pod sobą, pełnej szerokości:** „Start breathing” (pigułka `SoftTerracotta`, tekst `DarkTerracottaInk`, główna akcja) oraz „Back” (pigułka z samym obrysem `QuietOutline`, drugorzędna).

## Przepływ ekranów (z makiet)
`Home` → przycisk „Calm Me Down Now” → `Before breathing` → „Start breathing” → `Breathing` → „I Feel Better (Exit)” → `Home`. Z `Before breathing` przycisk „Back” wraca na `Home`.

## Różnice względem obecnego kodu (stan na 2026-12-14, do uwzględnienia przy kolejnych zadaniach)
- Ekranu **Before breathing** nie ma jeszcze w kodzie. Dziś `Home` przechodzi prosto do `CalmDownScreen`, który łączy w sobie prosty tekst, wybór dźwięku/wibracji i przycisk wyjścia.
- Ekran **Breathing** z kołem i tekstem „Breathe In… 4s” oraz animacja oddechu nie są jeszcze zrobione.
- **Sensitivity** (`Low | Medium | High`) na `Home` nie jest jeszcze w kodzie.
- W `CalmDownScreen` użyty jest `SingleChoiceSegmentedButtonRow` (połączone przyciski, jedna opcja naraz), a makieta ma dwa osobne chipy; ptaszek przy aktywnym „Rain Sound” sugeruje, że mogą to być niezależne przełączniki (oba naraz). Do potwierdzenia z użytkownikiem.
- Przycisk wyciszenia na `Home` ma w kodzie dwie ikony: `unmuted_icon` (nasłuch włączony) i `muted_icon` (wyłączony), zgodnie z ADR-009.

## Wspólne cechy
- Wszystko jest pigułką lub okręgiem. Brak ostrych rogów.
- Niski kontrast, brak cieni, brak wykresów i zbędnych liczb (jedyna liczba to sekundy w komunikacie oddechu).
- Jeden element akcji na ekran w kolorze akcentu (terracotta na `Home` i `Before breathing`).
- Brak dolnej nawigacji i zakładek (ADR-003).
