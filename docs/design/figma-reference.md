# Referencja wizualna z Figmy

Plik: `docs/design/figma-reference.png` (obie makiety obok siebie).

**Jak używać:** to inspiracja i punkt odniesienia dla układu, proporcji i nastroju, **nie specyfikacja do kopiowania 1:1**. Gdy coś w kodzie lub w ustaleniach z użytkownikiem różni się od makiety, wygrywa kod i ustalenia. Kolory i typografia są już w kodzie: `ui/theme/Color.kt`, `ui/theme/Type.kt` (nie duplikuj ich tutaj).

## Ekran 1: Home („CalmPulse”)
Tło `HomeCharcoal`. Układ pionowy, od góry:
1. **Pasek górny:** tytuł „CalmPulse” po lewej, okrągły przycisk wyciszenia (48 dp) po prawej. W makiecie widać stan wyciszony (przekreślony głośnik); stan „unmuted” to osobna ikona (`unmuted_icon`).
2. **Centralna „kula” ze statusem:** nieregularny, organiczny kształt (blob, nie koło), z wypełnieniem gradientowym w odcieniach szałwii, cienkim obrysem `MutedSage` i miękką poświatą (`SageHalo`). W środku: „Calm Environment” (duży tekst) oraz pod nim „Sound: Low • Light: Pocket mode” (mały, Regular).
3. **Sensitivity:** mała etykieta, pod nią poziomy segmentowany przełącznik w kształcie pigułki: `Low | ✓ Medium | High`. Zaznaczona opcja ma wypełnienie `MutedSage`, ciemny tekst i ptaszek. Pozostałe opcje to jasny tekst na ciemnym tle z obrysem kontrolki.
4. **Przycisk „Calm Me Down Now”:** pełna szerokość, pigułka w `SoftTerracotta`, płaski (bez cienia), tekst `DarkTerracottaInk`. Padding tekstu: 95 dp poziomo / 19 dp pionowo (potwierdzone przez użytkownika).

## Ekran 2: Breathing („CalmPulse · Breathing”)
Tło `BreathingCharcoal` (ciemniejsze niż Home). Od góry:
1. **Plakietka „Do Not Disturb Active”:** mała pigułka wyśrodkowana u góry, ikona „zakaz” (kółko z kreską) + tekst, wypełnienie i obrys `QuietModeBadge*`.
2. **Przewodnik oddechowy:** trzy koncentryczne okręgi w `MutedTeal` (dwa zewnętrzne to cienkie pierścienie z poświatą, wewnętrzny to wypełnione jądro z gradientem i jasnym obrysem `BreathingRimHighlight`). W środku tekst „Breathe In... 4s” / „Breathe Out... 4s”. Okręgi rosną przy wdechu i maleją przy wydechu (rytm 4 s – 4 s – 6 s, patrz `docs/skills/autism-ux-guidelines.md`).
3. **Dwa chipy obok siebie:** „✓ Rain Sound” (aktywny: wypełnienie `ActiveChipSurface`, obrys `MutedTeal`, ptaszek) i „Gentle Vibration” (nieaktywny: tylko obrys `QuietOutline`, ikona wibracji).
4. **Przycisk „I Feel Better (Exit)”:** pełna szerokość, pigułka tylko z obrysem `QuietOutline`, bez wypełnienia, tekst `BreathingSecondaryText`.

## Wspólne cechy
- Wszystko jest pigułką lub okręgiem. Brak ostrych rogów.
- Niski kontrast, brak cieni, brak wykresów i zbędnych liczb (jedyna liczba to sekundy w komunikacie oddechu).
- Jeden element akcji na ekran w kolorze akcentu (terracotta na Home, szałwia/teal na ekranie oddechu).
- Brak dolnej nawigacji i zakładek (ADR-003).
