# GP Kanady 2008. Weryfikacja wyniku Roberta Kubicy

**Wniosek.** Różnica 0,220 s występuje w danych Jolpica. W odpowiedzi z 23 grudnia 2026 r. czas zwycięzcy zapisano jako `1:36:24.227`. Suma czasów wszystkich 70 okrążeń Kubicy wynosi `1:36:24.447`. Tę samą wartość podają archiwa Formuły 1 i STATS F1.

## Porównanie źródeł

| Źródło | Odczyt lub wynik obliczenia | Czas w ms |
| --- | --- | ---: |
| [Jolpica, wyniki rundy 7](https://api.jolpi.ca/ergast/f1/2008/7/results.json) | `1:36:24.227` | 5 784 227 |
| [Jolpica, czasy okrążeń Kubicy](https://api.jolpi.ca/ergast/f1/2008/7/drivers/kubica/laps.json?limit=100) | `1:36:24.447` | 5 784 447 |
| [Formula 1, wyniki GP Kanady](https://www.formula1.com/en/results/2008/races/831/canada/race-result) | `1:36:24.447` | 5 784 447 |
| [STATS F1, klasyfikacja wyścigu](https://www.statsf1.com/en/2008/canada/classement.aspx) | `1h 36m 24.447s` | 5 784 447 |

## Jak ustalono przyczynę

W odpowiedzi HTTP 200 na zapytanie `GET /ergast/f1/2008/7/results.json` pierwszy element `MRData.RaceTable.Races[0].Results` dotyczy zwycięzcy. Identyfikator `Driver.driverId` to `kubica`, a pozycja to `1`. Zgodne ze sobą pola `Time.time` i `Time.millis` wskazują ten sam błędny czas. [Pierwotna wersja aplikacji](https://github.com/ad4rz/F1project/commit/8864a37eeec8183bc2c517de6bed04201c2a5990) wyświetlała tekst z `Time.time` bez przeliczania.

W drugim zapytaniu ustawiono `limit=100`, aby otrzymać wszystkie okrążenia w jednej odpowiedzi. Sprawdzono numerację od 1 do 70 oraz identyfikator kierowcy dla każdego pomiaru. Czasy przeliczono na całkowite milisekundy i zsumowano. Różnica wynosi 5 784 447 − 5 784 227 = 220 ms, czyli 0,220 s. Porównanie lokalizuje rozbieżność w zbiorczym wyniku zwróconym przez API. Nie ustala przyczyny powstania błędnego wpisu u dostawcy.

## Jak aplikacja prezentuje wynik

Wyniki wszystkich wyścigów i sprintów przechodzą przez ten sam fragment kodu w `ResultsMapper`.

```kotlin
timeOrStatus = dto.time?.time ?: dto.status
```

Dla zapisanej odpowiedzi Jolpica aplikacja wyświetla `1:36:24.227`. Jeśli serwer zmieni wartość, nowy czas pojawi się po pobraniu zaktualizowanej odpowiedzi. Gdy w danych brakuje czasu, aplikacja pokazuje status kierowcy. Porównanie z sumą czasów okrążeń służy wyłącznie weryfikacji danych w teście.

## Numer startowy

W tym samym rekordzie `Results[0].number` ma wartość `4`, a `Results[0].Driver.permanentNumber` ma wartość `88`. Pierwsze pole opisuje konkretny start. Drugie jest cechą kierowcy i może dotyczyć innego okresu kariery. Wszystkie 18 wyników Kubicy w [sezonie 2008](https://api.jolpi.ca/ergast/f1/2008/drivers/kubica/results.json?limit=100) ma numer 4. We wszystkich 21 wynikach [sezonu 2019](https://api.jolpi.ca/ergast/f1/2019/drivers/kubica/results.json?limit=100) występuje numer 88.

## Odtworzenie sprawdzenia

Oryginalne odpowiedzi API znajdują się w [zasobach testów](../app/src/test/resources/jolpica/). Pliki te nie wchodzą do APK. Testy korzystają z lokalnych kopii i nie wymagają ponownego pobrania wyników.

W katalogu głównym projektu uruchom w PowerShell następujące polecenie.

```powershell
.\gradlew.bat testDebugUnitTest --tests "*Canada2008Test" --tests "*KubicaSeasonTest"
```

Porównując dane z bieżącą odpowiedzią serwera, należy uwzględnić datę pobrania zapisanych kopii. Dostawca może zaktualizować swój zbiór.
