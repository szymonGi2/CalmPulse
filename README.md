<div align="center">

# CalmPulse

**Spokojna aplikacja na Androida, która pomaga uniknąć przebodźcowania.**

Dla osób neuroatypowych, w tym w spektrum autyzmu. Działa offline, bez konta i bez reklam.

![Wersja](https://img.shields.io/badge/wersja-0.1.0%20(testowa)-8DA399)
![Android](https://img.shields.io/badge/Android-7.0%2B-8DA399)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-D4A373)
![Licencja](https://img.shields.io/badge/licencja-MIT-D4A373)

<img src="docs/screenshots/home.png" width="260" alt="Ekran główny: spokojne otoczenie, przełącznik czułości i przyciski pomocy">&nbsp;&nbsp;
<img src="docs/screenshots/breathing.png" width="260" alt="Ćwiczenie oddechowe: faza wdechu">&nbsp;&nbsp;
<img src="docs/screenshots/places.png" width="260" alt="Lista cichych miejsc">

</div>

## Co robi CalmPulse

- **Pokazuje, jak głośno jest wokół.** Miękki kształt zmienia rozmiar i kolor razem z hałasem. Bez wykresów i decybeli na ekranie.
- **Ostrzega po cichu.** Gdy hałas się utrzymuje, przychodzi jedno powiadomienie: bez dźwięku, z krótką, delikatną wibracją.
- **Ma czułość do wyboru.** Niska, średnia albo wysoka, zależnie od tego, jak wcześnie chcesz dostać sygnał.
- **Pomaga się uspokoić.** Prowadzone oddychanie, odgłosy deszczu lub delikatna wibracja i krótki, ciepły tekst.
- **Prowadzi do cichego miejsca.** Biblioteka, park, cicha kawiarnia, muzeum lub ogród botaniczny, wyszukane w aplikacji z mapami.
- **Mówi w 6 językach.** Polski, angielski, niemiecki, hiszpański, francuski i portugalski.

## Jak to wygląda

| Tryb wyciszenia | Ustawienia | Prywatność |
|:---:|:---:|:---:|
| <img src="docs/screenshots/quiet.png" width="240" alt="Tryb wyciszenia"> | <img src="docs/screenshots/settings.png" width="240" alt="Ustawienia z wyborem języka"> | <img src="docs/screenshots/privacy.png" width="240" alt="Opis użycia mikrofonu, lokalizacji i powiadomień"> |

Aplikacja ma ciemny motyw, a przy jasnym motywie telefonu przechodzi na miękki jasny, bez ostrej bieli.

<div align="center">
<img src="docs/screenshots/home-light.png" width="240" alt="Ekran główny w jasnym motywie">
</div>

## Czułość

| Ustawienie | Hałas powyżej około | Trwający co najmniej |
|---|---|---|
| Niska | 85 dB | 10 s |
| Średnia (domyślna) | 75 dB | 6 s |
| Wysoka | 65 dB | 3 s |

Pojedynczy trzask nie wywoła powiadomienia. Kolejne przyjdzie dopiero po 30 sekundach spokoju.

## Prywatność

- **Dźwięk nigdy nie jest nagrywany.** Aplikacja liczy głośność w pamięci telefonu i od razu odrzuca próbki.
- **Aplikacja nie ma dostępu do internetu.** Nie ma serwera, analityki ani raportów o błędach.
- **Położenie nie jest odczytywane.** Miejsc w pobliżu szuka aplikacja z mapami, na podstawie własnej zgody. CalmPulse przekazuje jej tylko szukane hasło.

| Uprawnienie | Po co |
|---|---|
| Mikrofon | pomiar głośności |
| Powiadomienia | informacja o nasłuchu w tle i o hałasie |
| Usługa w tle (mikrofon) | pomiar przy wygaszonym ekranie |
| Przybliżona lokalizacja | pytanie po naciśnięciu „Źle się tu czuję”; można odmówić |
| Wibracje | delikatna wibracja w trybie wyciszenia |

Obietnic prywatności pilnują testy (`PrivacyGuardTest`): build się nie powiedzie, jeśli ktoś doda dostęp do sieci lub zapis dźwięku.

## Stan projektu

To **wersja testowa 0.1.0**.

- Progi w dB są przybliżone i nie zostały skalibrowane względem miernika hałasu.
- Aplikacja była testowana na prawdziwym telefonie. Dłuższe działanie w tle przy oszczędzaniu baterii nie jest jeszcze potwierdzone.
- W planach: automatyczny tryb „Nie przeszkadzać” i czujnik światła.

Szczegóły: [postęp prac](docs/PROGRESS.md).

## Uruchomienie

1. Sklonuj repozytorium.
2. Otwórz w Android Studio folder `CalmPulseApp`.
3. Poczekaj na synchronizację Gradle i naciśnij **Run**.

Z linii poleceń (w folderze `CalmPulseApp`):

```bash
./gradlew :app:assembleDebug            # APK w app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest        # testy jednostkowe
ANDROID_SERIAL=emulator-5554 ./gradlew :app:connectedDebugAndroidTest   # testy na emulatorze
```

> Testy na urządzeniu po zakończeniu odinstalowują aplikację, dlatego warto wskazać emulator przez `ANDROID_SERIAL`.

## Technologie

Kotlin · Jetpack Compose (Material 3) · MVVM · Coroutines i Flow · DataStore · Foreground Service z `AudioRecord`

## Dokumentacja

- [Wymagania produktowe](docs/PRD.md)
- [Decyzje architektoniczne](docs/DECISIONS.md)
- [Postęp prac](docs/PROGRESS.md)
- [Wytyczne UX dla osób w spektrum autyzmu](docs/skills/autism-ux-guidelines.md)

## Licencja

[MIT](LICENSE)
