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
| P1 | Ekran z opisem wykorzystywania danych z mikrofonu. | Zrobione |
| P2 | Ten sam ekran informuje, że aplikacja korzysta także z dostępu do lokalizacji. | Zrobione |

Ekran: ustawienia → „Mikrofon, lokalizacja i powiadomienia”. Teksty są w `strings.xml` (6 języków).
