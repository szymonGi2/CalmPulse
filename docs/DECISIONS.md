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
- **Decyzja:** Enum `NoiseLevel` (QUIET, CALM, MODERATE, LOUD, VERY_LOUD) z progami w dB (0 / 35 / 55 / 70 / 85; testowo obniżone o 5 dB dla większej czułości, ale wtedy zwykła rozmowa pokazywała MODERATE, więc przywrócone; do kalibracji na urządzeniu) i `fromDb()`. Blob (`SensitivityBlob`) zmienia rozmiar (74–100%) i kolor (od chłodnego niebiesko-szarego, przez szałwię i oliwkę, do ciepłej terracotty i gliny — bez alarmowej czerwieni). Przejścia trwają 1,8 s, ruch jest wolny (morfing 11 s, puls 4,5 s) i wyłączany przy wyłączonych animacjach systemowych.
- **Konsekwencje:** Stan komunikujemy kolorem i kształtem zamiast liczbami. Poziomy są niezależne od czułości (Low/Medium/High), która decyduje tylko o tym, kiedy aplikacja reaguje. Progi dB trzeba skalibrować.

## ADR-005: Ekrany Compose jako bezstanowe, ViewModel tylko we wrapperze
- **Status:** Zaakceptowana
- **Data:** 2026-12-11
- **Kontekst:** `@Preview` nie potrafi wywołać funkcji z wymaganym `ViewModel`, więc ekran z `viewModel` w parametrach nie dawał podglądu.
- **Decyzja:** `HomeScreen(viewModel)` tylko zbiera `uiState` (`collectAsStateWithLifecycle`) i wywołuje bezstanowe `HomeContent(uiState)`. Podglądy dotyczą wyłącznie funkcji bezstanowych. Stan UI to `CalmPulseUiState`, a `ViewModel` tworzy `MainActivity` przez `by viewModels()`.
- **Konsekwencje:** Podglądy działają bez ViewModelu, a ekrany łatwo testować. Kolejne ekrany stosują ten sam wzorzec (stateful wrapper + stateless content).

## ADR-006: Pomiar hałasu w kawałkach 100 ms, wyłącznie w RAM
- **Status:** Zaakceptowana
- **Data:** 2026-12-13
- **Kontekst:** Aplikacja ma znać poziom hałasu bez nagrywania dźwięku (ADR-001).
- **Decyzja:** `SoundMeter.measure()` zwraca `Flow<Float>` z poziomem w dB. Mikrofon (`AudioRecord`, 44,1 kHz, mono, PCM 16) jest czytany w kawałkach po 100 ms do jednego, ponownie używanego bufora; dla każdego kawałka liczymy RMS → dBFS → dB SPL (przesunięcie `CALIBRATION_OFFSET_DB = 90`) i emitujemy tylko liczbę. Próbki nigdy nie trafiają na dysk ani do sieci. Nasłuch startuje przy zbieraniu flow i zwalnia mikrofon po anulowaniu. `CalmPulseViewModel` wygładza pomiar (średnia wykładnicza, α = 0,2) i zmienia `NoiseLevel` przez `NoiseLevel.resolve()` z histerezą 3 dB, żeby poziom nie migał na granicy progów. Nasłuch działa, gdy aplikacja jest widoczna (`onStart` / `onStop`), zgoda na mikrofon jest żądana w runtime.
- **Konsekwencje:** Prywatność zachowana. Wartość 90 dB i progi dB są szacunkowe — telefony mają różne mikrofony i automatyczną regulację głośności, więc wymagają kalibracji względem miernika odniesienia. Przy braku zgody lub mikrofonu poziom zostaje bez zmian (`CALM`). Nasłuch w tle wymaga Foreground Service (Etap 4).

## ADR-007: Nawigacja przez Navigation Compose (`NavHost`), dwie trasy
- **Status:** Zaakceptowana
- **Data:** 2026-12-13
- **Kontekst:** Aplikacja ma dwa ekrany: główny i tryb wyciszenia (ADR-003).
- **Decyzja:** `CalmPulseNavHost` (`androidx.navigation:navigation-compose`) z trasami tekstowymi `Routes.HOME` i `Routes.CALM_DOWN`. Przycisk „Calm Me Down Now” wywołuje `navigate(CALM_DOWN)`, a przycisk „I Feel Better (Exit)” (oraz systemowy gest wstecz) wraca przez `popBackStack()`. Ekrany dostają tylko lambdy nawigacji (`onCalmMeDown`, `onBack`), nie `NavController`, żeby pozostały podglądalne. `ViewModel` jest jeden, tworzony w `MainActivity`, więc nasłuch hałasu działa niezależnie od tego, który ekran jest widoczny.
- **Konsekwencje:** Dodatkowa zależność (lokalna, bez sieci). Bez dolnej nawigacji i zakładek. Domyślne przejścia NavHost to łagodny fade; w razie potrzeby można je jeszcze spowolnić lub wyłączyć.

## ADR-008: Nasłuch w tle przez Foreground Service typu `microphone`
- **Status:** Zaakceptowana
- **Data:** 2026-12-13
- **Kontekst:** Aplikacja ma monitorować hałas także wtedy, gdy ekran jest wygaszony lub użytkownik jest w innej aplikacji. Android pozwala na dostęp do mikrofonu w tle tylko Foreground Service z widocznym powiadomieniem.
- **Decyzja:** Pomiar przeniesiony z ViewModelu do singletona `NoiseMonitor` (wygładzanie + `NoiseLevel.resolve`), uruchamianego przez `NoiseMonitorService` (`foregroundServiceType="microphone"`, uprawnienia `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE`, `POST_NOTIFICATIONS`). Powiadomienie jest ciche (`IMPORTANCE_LOW`, bez dźwięku i wibracji), informuje, że dźwięk nie jest nagrywany, i ma akcję „Stop”. Serwis startuje z `MainActivity.onStart` (wymóg Androida 12+: start mikrofonu tylko z pierwszego planu), jest `START_NOT_STICKY`. ViewModel tylko obserwuje `NoiseMonitor.noiseLevel`. Opcja `runInBackground` (`CalmPulseUiState`, domyślnie `true`): gdy wyłączona, `MainActivity.onStop` zatrzymuje serwis. `SoundMeter` bez zmian — pozostaje cold `Flow`, niezależnym od ekranu.
- **Konsekwencje:** Ciągły pomiar mikrofonu zużywa baterię, a użytkownik widzi stałe powiadomienie (wymóg systemu) i może zatrzymać nasłuch jednym dotknięciem. Po zamknięciu aplikacji (przesunięcie z listy) serwis działa dalej do czasu „Stop”. Przełącznik w UI i trwały zapis opcji (DataStore) zostają na później. Po zabiciu serwisu przez system nasłuch nie wraca sam — wznawia się po ponownym otwarciu aplikacji.

## ADR-009: Nasłuch włączany i wyłączany przyciskiem w prawym górnym rogu
- **Status:** Zaakceptowana
- **Data:** 2026-12-13
- **Kontekst:** Użytkownik ma kontrolować, kiedy aplikacja słucha mikrofonu — pewność, że nic nie nasłuchuje, jest dla niego ważna (prywatność, ADR-001), a makieta ma w tym miejscu przycisk głośnika.
- **Decyzja:** Przycisk (48 dp) przełącza nasłuch: pierwsze dotknięcie włącza (`CalmPulseViewModel.startListening()` → `NoiseMonitorService`), kolejne wyłącza (`stopListening()` → serwis kończy się, mikrofon zwolniony, poziom wraca do `CALM`). Ikona zależy od stanu: `unmuted_icon` podczas nasłuchu, `muted_icon` (przekreślony głośnik) gdy nasłuch jest wyłączony; zmiana ikony to łagodny crossfade 400 ms. Źródłem prawdy o stanie jest `NoiseMonitor.isListening`, więc ikona jest poprawna także po odtworzeniu ekranu. Aplikacja startuje z wyłączonym nasłuchem — zgoda na mikrofon (i powiadomienia na Androidzie 13+) jest żądana dopiero przy pierwszym dotknięciu przycisku, w `HomeScreen`. `CalmPulseViewModel` jest teraz `AndroidViewModel` (potrzebuje kontekstu do uruchomienia serwisu).
- **Konsekwencje:** Brak automatycznego startu nasłuchu po otwarciu aplikacji — użytkownik musi go świadomie włączyć. Przy odmowie zgody nic się nie dzieje, a ikona zostaje „muted”. Opcja `runInBackground` nadal działa: przy wyłączonej `MainActivity.onStop` kończy nasłuch.

## ADR-010: Jedno łagodne powiadomienie przy głośnym środowisku
- **Status:** Zaakceptowana
- **Data:** 2026-12-13
- **Kontekst:** Gdy hałas rośnie, użytkownik (także z aplikacją w tle) powinien dostać sygnał, ale bez dodatkowego bodźca — wytyczne UX zabraniają głośnych alarmów.
- **Decyzja:** `NoiseMonitorService` obserwuje `NoiseMonitor.noiseLevel` i przy wejściu w poziom `LOUD` lub `VERY_LOUD` (`NoiseLevel.isLoud`) wysyła jedno powiadomienie na osobnym kanale `loud_environment`: bez dźwięku, z jedną krótką, miękką wibracją, ciepły kolor akcentu (`SoftTerracotta`), kliknięcie otwiera aplikację. Kolejne powiadomienie jest możliwe dopiero, gdy poziom spadnie poniżej `LOUD` **i** minie 60 s od poprzedniego. Brak zgody na powiadomienia oznacza ciche pominięcie (`areNotificationsEnabled()`).
- **Konsekwencje:** Jedno powiadomienie na „epizod” hałasu, bez serii przy długim lub granicznym hałasie. Kanał ma importance `DEFAULT` (nie heads-up), więc powiadomienie jest widoczne w panelu, ale nie wyskakuje na ekran; użytkownik może zmienić kanał w ustawieniach systemu (nie da się go zmienić z kodu po utworzeniu). Przycisk „Calm me down” w powiadomieniu i przejście od razu na ekran wyciszenia zostają na później.

## ADR-011: Ponowne powiadomienie o hałasie po utrzymanym uspokojeniu (zamiast stałego cooldownu)
- **Status:** Zaakceptowana (zmienia regułę ponownego alertu z ADR-010)
- **Data:** 2026-12-13
- **Kontekst:** Stały cooldown 60 s od poprzedniego powiadomienia dopuszczał nowy alert po krótkim spadku hałasu, mimo że sytuacja się nie uspokoiła. Użytkownik chce dostać powiadomienie ponownie dopiero wtedy, gdy otoczenie faktycznie się uspokoiło, ale nie w kółko.
- **Decyzja:** Klasa `LoudAlertPolicy` (czysty automat stanów oparty o znaczniki czasu, bez timerów). Pierwsze wejście w `LOUD`/`VERY_LOUD` wysyła powiadomienie; dopóki jest głośno, nic więcej. Kolejny alert jest dozwolony, gdy poziom był poniżej `LOUD` **nieprzerwanie przez co najmniej `CALM_HOLD_MS` (30 s)** i znów robi się głośno. Krótki spadek poniżej progu nie liczy się jako uspokojenie — epizod trwa dalej. Liczy się czas spokoju, nie czas od ostatniego alertu.
- **Konsekwencje:** Jedno powiadomienie na „falę” hałasu; seria przerywanego hałasu z krótkimi przerwami nie zasypuje użytkownika, a po prawdziwym uspokojeniu kolejny głośny moment zostaje zasygnalizowany. Wartość 30 s to punkt wyjścia do dopasowania. Długi, ciągły hałas nie wysyła przypomnień.

## ADR-012: Strategia testów i błędy znalezione przez testy
- **Status:** Zaakceptowana
- **Data:** 2026-12-13
- **Kontekst:** Aplikacja ma gwarantować prywatność (ADR-001) i nie może się wywracać na nietypowych danych z mikrofonu czy szybkich dotknięciach.
- **Decyzja:** Trzy warstwy testów. (1) Jednostkowe JVM: logika (`NoiseLevel`, `LoudAlertPolicy`, `SoundMeter.computeDb`) oraz `PrivacyGuardTest`, który czyta manifest, zależności i kod źródłowy i łamie build, gdy ktoś doda uprawnienie sieciowe, bibliotekę sieciową/analityczną, zapis audio na dysk, logowanie pomiarów lub wyeksportowany serwis. (2) Testy UI Compose (`HomeContent`, `CalmDownScreen`, `CalmPulseNavHost`) m.in. na zero „technicznych” liczb na ekranie i wielkość celów dotykowych ≥ 48 dp. (3) Testy instrumentalne z prawdziwym mikrofonem: poprawny zakres dB, zwalnianie mikrofonu, brak jakichkolwiek plików po pomiarze. Testy regresji zweryfikowano mutacyjnie (cofnięcie poprawki psuje właśnie te testy).
- **Błędy znalezione i naprawione:** (a) `NoiseLevel.fromDb` rzucał `NoSuchElementException` dla wartości ujemnych i `NaN` → funkcja totalna (QUIET). (b) `NoiseMonitorService.start` bez zgody na mikrofon uruchamiał serwis, który nie mógł wywołać `startForeground` → crash systemowy po kilku sekundach; teraz start jest pomijany bez zgody. (c) Gdy pomiar kończył się sam (brak mikrofonu), serwis i powiadomienie zostawały bez sensu → `NoiseMonitor.start(onFinished)` zatrzymuje serwis. (d) Podwójne dotknięcie „I Feel Better” zostawiało pusty ekran (już wcześniej naprawione, teraz pokryte testem). (e) Lint: ostrzeżenie `InlinedApi` dla `FOREGROUND_SERVICE_TYPE_MICROPHONE` (API 30 przy `minSdk` 24) świadomie wyciszone — stała jest wkompilowywana, a `ServiceCompat` ignoruje typ poniżej API 29.
- **Konsekwencje:** Zmiany niszczące prywatność lub nawigację zatrzymają build. Testy UI wymagają emulatora/urządzenia; uruchamiać z `ANDROID_SERIAL`, bo po testach aplikacja jest odinstalowywana z urządzenia. Nie pokrywają zachowania w tle (Doze, oszczędzanie baterii) ani realnej dokładności dB.

## ADR-013: Zwykłe koło zamiast animowanego bloba
- **Status:** Zaakceptowana (zastępuje część ADR-004 o kształcie i animacji)
- **Data:** 2026-12-14
- **Kontekst:** Animowany blob (morfing krzywych, puls, poświata, gradient) był skomplikowany (~270 linii) i dawał ciągły ruch, a założeniem projektu jest maksymalna prostota i brak zbędnych bodźców.
- **Decyzja:** `NoiseCircle` zastępuje `SensitivityBlob`: zwykłe koło (`CircleShape`) w jednym kolorze, którego **rozmiar (74–100% `size`) i kolor zależą od `NoiseLevel`**, z tekstem w środku. Brak morfingu, pulsu, poświaty i obrysu; zmiana poziomu to jedno łagodne przejście 1,8 s. Układ rezerwuje miejsce największego koła, więc nic wokół się nie przesuwa. Mapowanie poziom → rozmiar/kolor (ADR-004) bez zmian.
- **Konsekwencje:** Dużo mniej kodu i ruchu na ekranie, brak ciągłej animacji (mniejsze zużycie baterii). Makieta z Figmy (organiczny blob) jest tylko inspiracją. Nieużywane kolory poświaty i obrysu (`*OrbHalo`, `*OrbOutline`) zostają w `Color.kt` na wypadek powrotu do bogatszej wersji.

## ADR-014: Podział ekranu wyciszenia na wersję z ViewModelem i bez niego; `BreathingExerciseCircle`
- **Status:** Zaakceptowana (w toku — ekran w trakcie przebudowy)
- **Data:** 2026-12-14
- **Kontekst:** `CalmDownScreen` ma dostać stan z `CalmPulseViewModel` (licznik i tekst ćwiczenia oddechowego), ale `@Preview` nie potrafi utworzyć ViewModelu. Makieta Figmy ma teraz trzy ekrany (Home, Before breathing, Breathing) z płaskim kołem.
- **Decyzja:** Ten sam wzorzec co na Home (state hoisting): `CalmDownScreenVM(viewModel, onBack)` zbiera `uiState` i przekazuje go do bezstanowego `CalmDownScreen(uiState, onBack)`, który ma podgląd. Nawigacja wywołuje wersję z ViewModelem. Nowy komponent `BreathingExerciseCircle` (płaskie koło `SensoryOrbGradient[1]`, tekst `headlineLarge`) pokazuje bieżący komunikat (`uiState.circleString`). Wybór „Rain Sounds” / „Gentle Vibration” to `SingleChoiceSegmentedButtonRow` z ikonami (`cloud_icon`, `vibration_icon`). `CalmPulseUiState` dostał pola licznika oddechu, a ViewModel szkic `startBreathing()` (odliczanie 3–1).
- **Konsekwencje:** Podglądy działają bez ViewModelu. Przycisk „Start breathing exercises” nie ma jeszcze akcji, `stopBreathing()` jest pusty, a właściwa animacja 4–4–6 s i DND nie są gotowe. Testy UI (`CalmDownScreenUiTest`, `NavigationUiTest`) szukają jeszcze starego przycisku „I Feel Better (Exit)” i wymagają dopasowania do nowych napisów („Back”).

## ADR-015: Powrót animowanego bloba na ekran główny
- **Status:** Zaakceptowana (zastępuje ADR-013 w części dotyczącej ekranu głównego)
- **Data:** 2026-12-14
- **Kontekst:** Zwykłe koło (`NoiseCircle`, ADR-013) okazało się dla użytkownika gorszą wizualnie opcją niż animowany blob.
- **Decyzja:** `HomeContent` znów używa `SensitivityBlob` (przywrócony z historii gita sprzed commita `54a4f90`): morfing, delikatny puls, poświata i gradient, z rozmiarem i kolorem zależnym od `NoiseLevel` (ADR-004). `NoiseCircle` został usunięty; `NoiseLevelPreviewProvider` wrócił do pliku `SensitivityBlob.kt`. Koło oddechowe na ekranie wyciszenia (`BreathingExerciseCircle`) pozostaje płaskim kołem.
- **Konsekwencje:** Na ekranie głównym znów jest ciągła animacja (więcej kodu, nieco większe zużycie baterii niż przy kole). Jeśli ruch okaże się zbyt pobudzający, wytyczne UX pozwalają go wyciszyć lub wrócić do koła (historia gita). Makieta z Figmy pokazuje koło, ale to tylko inspiracja.

## ADR-016: Animacja oddychania na ekranie wyciszenia
- **Status:** Zaakceptowana
- **Data:** 2026-12-14
- **Kontekst:** Ćwiczenie oddechowe pokazywało tylko zmieniający się tekst. Pierwsza makieta Figmy ma trzy koncentryczne okręgi (wypełnione jądro z jasnym obrysem i dwa cienkie pierścienie), które rosną przy wdechu i maleją przy wydechu.
- **Decyzja:** `BreathingExerciseCircle` rysuje trzy okręgi w kolorach `MutedTeal` / `BreathingCoreGradient` / `BreathingRimHighlight`. Rozmiar zależy od `breathScale` (0 = pusto, 1 = pełno; zewnętrzny pierścień 80–100% `size`), a zmiana jest animowana (`animateFloatAsState`, `tween`) przez `animationMillis`. ViewModel nie animuje klatek — przy starcie każdej fazy ustawia tylko cel i czas (`breathScale`, `breathAnimMs` w `CalmPulseUiState`): wdech → 1 przez czas wdechu, pauza → bez zmiany, wydech → 0 przez czas wydechu. Rezerwowane miejsce to największy rozmiar, więc nic wokół się nie przesuwa. Stop i koniec ćwiczenia wracają do rozmiaru „pusto” w 0,6 s.
- **Konsekwencje:** Animacja jest zawsze zsynchronizowana z licznikiem sekund, bo oba wynikają z tych samych czasów faz. Ruch jest powolny i płynny (bez migotania), zgodnie z wytycznymi UX. To jedyna ciągła animacja na tym ekranie; nie dodaje poświaty ani cieni. Czasy faz (4–4–4–4) różnią się od wzorca z wytycznych (4–4–6) — do decyzji użytkownika.

## ADR-017: Start / Stop dla opcji uspokajających, delikatna wibracja
- **Status:** Zaakceptowana (dźwięk deszczu: do zrobienia)
- **Data:** 2026-12-14
- **Kontekst:** Przełącznik „Rain Sounds / Gentle Vibration” na ekranie wyciszenia tylko zmieniał zaznaczenie. Użytkownik chce przycisk uruchamiający i zatrzymujący wybraną opcję, najpierw dla wibracji.
- **Decyzja:** Wybór opcji (`SoothingOption`) i stan odtwarzania (`isSoothingPlaying`) są w `CalmPulseUiState`, a logika w `CalmPulseViewModel`: `selectSoothing()`, `toggleSoothing()`, `startSoothing()`, `stopSoothing()`. Wibracja to delikatne, równe pulsowanie (700 ms, siła 60/255, przerwa 300 ms, powtarzane aż do zatrzymania) przez `Vibrator` / `VibrationEffect` z deklarowanym celem `USAGE_ALARM` (bez niego telefon z Androidem 16 odrzucał wibrację jako `ignored_for_settings`; dłuższa przerwa 1700 ms dawała wrażenie pojedynczej wibracji), z wariantami dla API 24–25 (bez `VibrationEffect`) i urządzeń bez regulacji siły. Wibracja zatrzymuje się: przyciskiem Stop, zmianą opcji, przyciskiem „Back”, przy wyjściu z aplikacji (`MainActivity.onStop`) i w `onCleared()`. Opcja bez implementacji (deszcz) ma przycisk nieaktywny (`isAvailable = false`). Dodano uprawnienie `VIBRATE` (zwykłe, bez zgody użytkownika) i dopisano je do listy dozwolonych w `PrivacyGuardTest`.
- **Konsekwencje:** Wibracja nie działa w tle ani po wyjściu z ekranu — celowo, żeby telefon nie wibrował w kieszeni bez wiedzy użytkownika. Urządzenia bez silnika wibracji: przycisk nic nie robi. Siłę i rytm pulsu trzeba dopasować na prawdziwym telefonie. Wibracja nie jest jeszcze zsynchronizowana z fazami oddechu.

## ADR-018: Dźwięk deszczu z pliku w aplikacji
- **Status:** Zaakceptowana (uzupełnia ADR-017)
- **Data:** 2026-12-14
- **Kontekst:** Opcja „Rain Sounds” miała nieaktywny przycisk, bo brakowało nagrania. Plik `rain_sound.mp3` (ok. 2,6 MB) jest w `res/raw`.
- **Decyzja:** `CalmPulseViewModel.startRain()` tworzy `MediaPlayer` z `R.raw.rain_sound` (atrybuty `USAGE_MEDIA` / `CONTENT_TYPE_MUSIC`), włącza `isLooping` i startuje; `stopRain()` zwalnia odtwarzacz. Zatrzymanie jest w `stopSoothing()`, więc działają te same wyzwalacze co dla wibracji: przycisk Stop, zmiana opcji, „Back”, `MainActivity.onStop`, `onCleared()`. Błąd odtwarzacza zatrzymuje opcję, żeby przycisk nie został na „Stop”. `SoothingOption.RAIN` ma `isAvailable = true`.
- **Konsekwencje:** Dźwięk jest w całości offline i nie wymaga żadnych uprawnień. Deszcz nie gra po wyjściu z aplikacji (celowo, jak wibracja). Zapętlenie `MediaPlayer` dla mp3 może zrobić ledwo słyszalną przerwę na szwie; jeśli będzie przeszkadzać, plik można zamienić na `.ogg` albo przejść na ExoPlayer. Źródło i licencja nagrania powinny być zapisane w dokumentacji (do uzupełnienia).

## ADR-019: Lista uspokajających tekstów na ekranie wyciszenia
- **Status:** Zaakceptowana
- **Data:** 2026-12-14
- **Kontekst:** Stały napis „Take a slow breath / You are safe…” u góry ekranu wyciszenia ma być zastąpiony kilkoma uspokajającymi komunikatami, np. „You are enough” z krótką linią pod spodem.
- **Decyzja:** `model/CalmingMessage.kt` zawiera `data class CalmingMessage(title, subtitle)` i listę `calmingMessages` (12 par). `CalmPulseUiState.calmingMessage` trzyma bieżący tekst, a `CalmPulseViewModel.nextCalmingMessage()` przełącza na kolejny po wyjściu z ekranu („Back”), więc kolejna wizyta pokazuje inny tekst, a obrót ekranu nie zmienia go w trakcie. Pierwszy element listy to dotychczasowy tekst i domyślna wartość (testy UI go używają). Zasady nowych tekstów są w komentarzu przy liście: krótko, ciepło, bez poleceń i wykrzykników.
- **Konsekwencje:** Teksty są po angielsku, spójnie z resztą interfejsu. Kolejność jest stała (nie losowa) i zaczyna się od pierwszego tekstu po każdym starcie aplikacji; losowanie można dodać w `nextCalmingMessage()`.

## ADR-020: Miękki jasny motyw według ustawienia systemu
- **Status:** Zaakceptowana (zmienia decyzję „tylko ciemny motyw”)
- **Data:** 2026-12-14
- **Kontekst:** Aplikacja była tylko ciemna. Na telefonie z jasnym motywem systemu ciemne elementy systemu (ikony paska statusu, tło okna) nie pasowały do ciemnego ekranu. Użytkownik chce jasnej wersji, ale „nie za jasnej”, żeby ciemne elementy interfejsu były czytelne.
- **Decyzja:** `CalmPulseTheme(darkTheme = isSystemInDarkTheme())` wybiera paletę. Ciemna paleta bez zmian (dodano tylko kolor zaznaczonego segmentu zamiast domyślnego fioletu Material). Jasna paleta: tło `LightBackground` `#E4EAE6` (miękka szaro-zielona, ok. 80% luminancji, nie biel), ciemnozielone teksty `#1B2721` / `#2E3B35`, obrysy `#66786F`, pierścienie `#4F7364`. Kolory używane wprost przez ekrany są w `CalmPulseColors` (`MaterialTheme.calmColors`), więc kod ekranów jest wspólny dla obu motywów. Kule hałasu w jasnym motywie to ciemne kolory poziomów zmieszane w 70% z jasnym odcieniem (`LIGHT_ORB_BLEND`): zachowują różnice między poziomami, ale są jasne. Przycisk „terracotta” ma te same kolory w obu motywach. Tło okna: `values/themes.xml` jasne, `values-night/themes.xml` ciemne (bez błysku przy starcie).
- **Konsekwencje:** `ThemeContrastTest` pilnuje kontrastu WCAG (tekst ≥ 4,5:1, ikony i obrysy jasnego motywu ≥ 3:1) oraz tego, że jasne tło nie jest zbyt jasne; zmiana kolorów, która łamie czytelność, zatrzyma build. Obrysy ciemnego motywu mają ok. 2,9:1 (celowo niski kontrast) i nie są objęte limitem 3:1. Nowe ekrany muszą brać kolory z `calmColors`, nie ze stałych z `Color.kt`. Wygląd obu motywów sprawdzono na emulatorze (zrzuty ekranu Home i ekranu wyciszenia); ekran Home w ciemnym motywie i poziomy hałasu poza CALM w jasnym nie były oglądane.

## ADR-021: Słowny status nasłuchu obok przycisku wyciszenia
- **Status:** Zaakceptowana (uzupełnia ADR-009)
- **Data:** 2026-12-14
- **Kontekst:** Sama ikona (głośnik / przekreślony głośnik) nie mówi jednoznacznie, czy aplikacja teraz słucha. Dla osób neuroatypowych komunikat ma być prosty i oczywisty.
- **Decyzja:** Na ekranie głównym, w prawym górnym rogu, przed przyciskiem wyciszenia jest mały napis (`labelMedium`, kolor `textSecondary`): „Listening” gdy mikrofon jest włączony, „Muted” gdy nie. Napis zmienia się razem z ikoną, bez animacji. Opis dla czytników ekranu na przycisku zostaje bez zmian.
- **Konsekwencje:** Stan nasłuchu jest czytelny bez znajomości ikon, a napis działa w obu motywach (kolor z `calmColors`). Wybrałem „Muted” zamiast „Not listening”, bo pasuje do przycisku „mute” i jest krótsze; zmiana to jedna linijka w `HomeContent`.

## ADR-022: Przycisk „I don't feel good here” (na razie bez akcji)
- **Status:** Zaakceptowana (funkcja do zrobienia)
- **Data:** 2026-12-15
- **Kontekst:** Gdy otoczenie jest nie do zniesienia, samo wyciszenie w aplikacji może nie wystarczyć — użytkownik może chcieć pójść w spokojniejsze miejsce. Plan: po kliknięciu otworzyć Google Maps z wyszukaniem najbliższego parku, biblioteki lub cichej kafejki.
- **Decyzja:** Na ekranie głównym pod „Calm Me Down Now” jest drugi przycisk „I don't feel good here” (obrys, bez wypełnienia — jedyną akcją w kolorze akcentu zostaje „Calm Me Down Now”). `HomeContent` ma parametr `onFeelUnwellHere` z pustą wartością domyślną, do którego później podepniemy akcję; `HomeScreen` go jeszcze nie przekazuje. Funkcja jest w to-do w `docs/PROGRESS.md`.
- **Konsekwencje:** Kliknięcie nic nie robi, a ekran pozostaje używalny (pokryte testem UI). Przy implementacji trzeba zachować zasadę prywatności: otwarcie Map przez intencję `geo:` nie wymaga uprawnień sieci ani lokalizacji w naszej aplikacji (lokalizację zna aplikacja Mapy), więc `PrivacyGuardTest` powinien dalej przechodzić; nie dodajemy żadnych bibliotek Google ani kluczy API.

## ADR-023: Przycisk „I Don't Feel Good Here” otwiera Mapy z listą cichych miejsc
- **Status:** Zaakceptowana (realizuje ADR-022)
- **Data:** 2026-12-17
- **Kontekst:** Przycisk miał prowadzić do najbliższego cichego miejsca. Wyznaczenie „najbliższego” samemu wymagałoby lokalizacji, sieci i Places API, co łamie zasadę „bez sieci i backendu”.
- **Decyzja:** Przycisk otwiera ekran `LocationSelectScreen` („Where do you want to go?”) z listą z enuma `QuietPlaces` (Library, Park, Quiet Cafe). Wybór miejsca wywołuje `CalmPulseViewModel.openQuietPlace()`, które otwiera Google Maps intencją `geo:0,0?q=<zakodowana fraza>` (`0,0` = „szukaj przy użytkowniku”; lokalizację zna aplikacja Mapy, nie my). Intencja ma `setPackage("com.google.android.apps.maps")`; gdy Map brak, otwieramy zwykły adres `https://www.google.com/maps/search/?api=1&query=…` w przeglądarce; gdy nie ma i jej, nic się nie dzieje (bez awarii). Kodowana jest tylko fraza (a nie cały adres, co psuło `geo:`), własnym `percentEncode()`, bo `PrivacyGuardTest` zabrania importów z pakietu sieciowego JDK, a `android.net.Uri` nie działa w testach JVM.
- **Konsekwencje:** Aplikacja nadal nie ma uprawnień sieci ani lokalizacji; z aplikacji wychodzi tylko fraza wyszukiwania, i to dopiero po świadomym kliknięciu miejsca. „Cichy” wynika z kategorii, bo Mapy nie mają filtra ciszy. Mapy sortują wyniki po trafności/odległości, więc pierwszy wynik nie musi być najbliższy. Zweryfikowane na emulatorze (otwiera się `MapsActivity` z intencją `geo:`); działanie z wyłączonymi Mapami (przeglądarka) pokrywa tylko kod, nie test. Intencja startuje z kontekstu aplikacji (`FLAG_ACTIVITY_NEW_TASK`), więc Mapy otwierają się we własnym zadaniu.

## ADR-024: Pytanie o lokalizację przy wejściu na listę cichych miejsc
- **Status:** Zaakceptowana (zmienia zdanie z ADR-023 o braku uprawnienia lokalizacji)
- **Data:** 2026-12-23
- **Kontekst:** Osoba, która chce dotrzeć do cichego miejsca, nie powinna szukać przełącznika lokalizacji w ustawieniach (wymagania w `PRD.md`).
- **Decyzja:** Przycisk „I Don't Feel Good Here” prosi o `ACCESS_COARSE_LOCATION` (przybliżona wystarcza), jeśli zgody jeszcze nie ma; po każdej odpowiedzi, także odmownej, otwiera się lista. Nigdzie indziej o lokalizację nie pytamy. Ponieważ sama zgoda nie włącza lokalizacji w telefonie, na liście miejsc jest dodatkowo spokojna informacja „Location is off” (w treści ekranu, nie popup) z przyciskiem „Turn on location” otwierającym `Settings.ACTION_LOCATION_SOURCE_SETTINGS`. Stan jest sprawdzany ponownie po odzyskaniu fokusu okna. Nie używamy okna Google „włącz lokalizację” (`play-services`), bo łamie to zasadę braku takich zależności. Aplikacja nie odczytuje położenia — pilnuje tego `PrivacyGuardTest.sources_neverReadTheLocation`.
- **Konsekwencje:** Nowe uprawnienie widoczne w sklepie i w ustawieniach aplikacji. Zgoda dla CalmPulse **nie przechodzi na Google Maps** — Mapy szukają w pobliżu na podstawie własnej zgody; praktyczną pomocą jest przycisk włączający lokalizację w telefonie. Po dwóch odmowach Android przestaje pokazywać pytanie i lista otwiera się od razu. Ekran z opisem wykorzystania mikrofonu i lokalizacji nie istnieje — wpisany do `PRD.md` jako do zrobienia.
