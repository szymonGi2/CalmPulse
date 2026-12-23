# PRD — CalmPulse

Wymagania produktowe: co aplikacja ma robić z punktu widzenia użytkownika. Decyzje techniczne są w `DECISIONS.md`, stan prac w `PROGRESS.md`.

## Ciche miejsca: dostęp do lokalizacji

**Cel:** osoba, która chce dotrzeć do cichego miejsca z listy, nie musi szukać przełącznika lokalizacji w ustawieniach telefonu.

| # | Wymaganie | Stan |
|---|---|---|
| L1 | Pytanie o dostęp do lokalizacji pojawia się tylko po naciśnięciu przycisku prowadzącego do listy miejsc („I Don't Feel Good Here”). | Zrobione |
| L2 | Odmowa nie blokuje listy miejsc. | Zrobione |
| L3 | Gdy lokalizacja w telefonie jest wyłączona, na liście miejsc jest krótka informacja z przyciskiem prowadzącym prosto do przełącznika. | Zrobione |
| L4 | CalmPulse nie odczytuje, nie zapisuje i nie wysyła położenia. | Zrobione |

## Opis wykorzystywania mikrofonu i lokalizacji

**Cel:** użytkownik wie, z czego korzysta aplikacja i po co.

| # | Wymaganie | Stan |
|---|---|---|
| P1 | Ekran z opisem wykorzystywania danych z mikrofonu. | Do zrobienia |
| P2 | Ten sam ekran informuje, że aplikacja korzysta także z dostępu do lokalizacji. | Do zrobienia |

Propozycja tekstu (po angielsku, jak reszta interfejsu):

> **Microphone** — used to measure how loud it is around you. Sound is never recorded, saved or sent.
>
> **Location** — asked for only when you look for a quiet place. CalmPulse does not read, save or send where you are. The map app finds places near you with its own location permission.

Do ustalenia: gdzie ekran ma się otwierać (np. mały link „Privacy” na ekranie głównym).
