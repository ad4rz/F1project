# F1 Project

Aplikacja na Androida dla fanów Formuły 1: odliczanie do najbliższej sesji, klasyfikacje, kalendarz, wyniki wyścigów, kwalifikacji i sprintów, profile kierowców i zespołów, przypomnienia o sesjach oraz widżet na ekran główny.

![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)

## Funkcje

- **Start** – odliczanie do najbliższej sesji (treningi, kwalifikacje, sprint, wyścig) oraz do następnego wyścigu.
- **Klasyfikacja** – tabele kierowców i konstruktorów dla wybranego sezonu.
- **Kalendarz** – harmonogram rund wraz z godzinami wszystkich sesji weekendu.
- **Wyniki** – wyniki wyścigów, kwalifikacji (z czasami Q1/Q2/Q3) i sprintów, w tym kwalifikacji do sprintu.
- **Profile** – karty kierowców i zespołów: dane podstawowe, punkty, zwycięstwa, podia i wyniki w sezonie.
- **Przypomnienia** – powiadomienie 30 minut przed każdą sesją oraz codzienne podsumowanie o wybranej godzinie. Alarmy przeżywają restart urządzenia, zmianę strefy czasowej i aktualizację aplikacji.
- **Widżet** – odliczanie do następnego wydarzenia na ekranie głównym (Jetpack Glance), odświeżane co 30 minut.
- **Sezony** – przełączanie sezonów od 2000 roku do bieżącego.
- **Motyw** – ciemny (domyślny) i jasny, zapamiętywany w DataStore.
- **Układ adaptacyjny** – dolny pasek nawigacji na telefonie w pionie, boczna szyna na szerszych ekranach (tablet, składany telefon, orientacja pozioma).
- **Praca offline** – dane z dysku, gdy brak sieci; czytelne komunikaty o błędach zamiast pustych ekranów.

## Źródła danych

| Źródło | Zastosowanie |
| --- | --- |
| [Jolpica F1 API](https://api.jolpi.ca/ergast/) (następca Ergast) | harmonogram, klasyfikacje, wyniki wyścigów, sprintów i kwalifikacji, profile |
| [OpenF1](https://api.openf1.org/) | wyniki kwalifikacji do sprintu i dane sesji uzupełniające archiwum |

Aplikacja nie wymaga kluczy API. Pokazuje czasy wyścigów i sprintów bez zmian z pola `Time.time` w Jolpica. Gdy brakuje czasu, pokazuje `status` z tej samej odpowiedzi. Przykład rozbieżności w danych dostawcy opisano w [analizie GP Kanady 2008](docs/GP-Kanady-2008.md).

## Stos technologiczny

| Obszar | Technologie |
| --- | --- |
| Język i UI | Kotlin 2.3.21, Jetpack Compose (BOM 2025.05.01), Material 3, Navigation Compose |
| Sieć | Retrofit 3, OkHttp 4.12 (cache dyskowy 10 MB), Gson |
| Praca w tle | WorkManager, AlarmManager (dokładne alarmy z fallbackiem), Jetpack Glance |
| Dane lokalne | DataStore Preferences |
| Asynchroniczność | Kotlin Coroutines, StateFlow |
| Testy | JUnit 4, MockK, kotlinx-coroutines-test, Espresso, Compose UI Test |
| Build | Gradle 9.2.1, Android Gradle Plugin 8.13.2, `compileSdk` / `targetSdk` 36, `minSdk` 24 |

## Architektura

Aplikacja korzysta z MVVM. Ekrany Compose przekazują zdarzenia do ViewModeli i obserwują ich `StateFlow` przez `collectAsStateWithLifecycle()`. ViewModele zarządzają stanem ekranu, a repozytoria odpowiadają za pobieranie danych i obsługę pamięci podręcznej.

| Pakiet | Odpowiedzialność |
| --- | --- |
| `data` i `data.remote` | Klienci Retrofit, DTO, walidacja JSON, cache oraz łączenie odpowiedzi z API |
| `domain` | Modele, mapowanie wyników, obliczenia statystyk i terminów sesji |
| `ui` | Ekrany Compose, ViewModele i komponenty wspólne |
| `notifications` | Ustawienia powiadomień, alarmy i przywracanie przypomnień |
| `widget` | Widżet Glance i aktualizacje w tle |
| `util` | Formatowanie liczb i czasu oraz anulowanie poprzedniego żądania |

### Sezony i harmonogram

`SeasonViewModel` przechowuje wybrany sezon w `SavedStateHandle`. Kalendarz i lista wyników mają osobne instancje `ScheduleViewModel` przypisane do swoich ekranów w nawigacji. Kalendarz pokazuje wszystkie rundy, a wyniki pokazują rundy z dostępnymi rezultatami, zaczynając od najnowszej. `LatestRequest` anuluje poprzednie pobranie przy zmianie sezonu. Po nieudanym odświeżeniu pozostają widoczne dane z tego samego sezonu.

### Profile kierowców i zespołów

`F1Repository.getProfile` pobiera równolegle szczegóły, klasyfikację, wyniki wyścigów, kwalifikacje i sprinty. Błąd pobierania wyników wyścigów przerywa ładowanie. Gdy zabraknie danych o kwalifikacjach lub sprintach, aplikacja może wyświetlić częściowy profil.

`ProfileViewModel` udostępnia trzy stany ekranu — ładowanie, błąd lub dane. `ProfileScreen` pokazuje wspólny nagłówek i statystyki. Kierowca i zespół mają osobne karty z wynikami. Kwalifikacje do sprintu z OpenF1 mogą pojawić się później. Punkty sezonowe pochodzą wyłącznie z klasyfikacji. Widok odczytuje je z `seasonStats.points`. W klasyfikacji i podsumowaniu sezonu kreska oznacza brak poprawnej wartości, a zero oznacza wynik podany przez API.

Profil kierowcy pobiera numer startowy z pola `Results[].number` dla danego kierowcy i sezonu. Gdy w wynikach brakuje numeru lub występują różne numery, aplikacja ukrywa to pole. Numer stały z `Driver.permanentNumber` nie jest używany.

### Dane offline i przypomnienia

OkHttp przechowuje poprawne odpowiedzi dla zakończonych sezonów przez 30 dni, a dla bieżącego sezonu przez 5 minut. Ręczne odświeżenie wymusza próbę pobrania danych z sieci, jeśli jest dostępna. Gdy brakuje segmentu `f1`, numer sezonu może pochodzić z parametru `year` albo ze znacznika żądania. Domyślny czas przechowywania wynosi 5 minut.

Widżet najpierw sprawdza pamięć podręczną. Przy braku danych na dysku wszystkie instancje widżetu współdzielą limit jednej próby odświeżenia przez sieć na godzinę. DataStore Preferences sprawdza i zapisuje czas próby w jednej transakcji. Przy pierwszym odczycie przenosi poprzedni znacznik czasu z SharedPreferences.

Ekran startowy i przypomnienia wybierają najbliższą sesję za pomocą `nextSessions`. Parametry `Clock` i `lead` pozwalają sprawdzić w testach konkretną godzinę i wyprzedzenie alarmu.

## Uruchomienie

Otwórz w Android Studio katalog zawierający `settings.gradle.kts`. Zainstaluj Android SDK 36 i użyj dołączonego Gradle Wrappera. W Android Studio w **Settings → Build, Execution, Deployment → Build Tools → Gradle** jako **Gradle JDK** możesz wybrać JDK 25. Minimalna wersja dla wtyczki Androida to JDK 17. Jeśli uruchamiasz polecenia w terminalu, ustaw `JAVA_HOME` na katalog wybranego JDK. Docelowy poziom kodu bajtowego aplikacji pozostaje ustawiony na 11.

### Wymagania aplikacji

- Urządzenie lub emulator z Androidem 7.0 (API 24) lub nowszym
- Dostęp do internetu przy pierwszym uruchomieniu

### Uprawnienia

| Uprawnienie | Cel |
| --- | --- |
| `INTERNET`, `ACCESS_NETWORK_STATE` | pobieranie danych i wykrywanie trybu offline |
| `POST_NOTIFICATIONS` | powiadomienia (Android 13+) |
| `SCHEDULE_EXACT_ALARM` | dokładne przypomnienia (Android 12+); bez zgody aplikacja przechodzi na alarmy niedokładne |
| `RECEIVE_BOOT_COMPLETED` | przywrócenie alarmów po restarcie urządzenia |

## Budowanie i testy

Na Windowsie użyj `.\gradlew.bat` zamiast `./gradlew`.

```bash
./gradlew assembleDebug              # kompilacja APK do testów
./gradlew lintDebug                  # analiza statyczna Android Lint
./gradlew testDebugUnitTest          # testy jednostkowe (JVM)
./gradlew connectedDebugAndroidTest  # testy instrumentalne (wymagają urządzenia)
```

Gradle uruchamia agenta Byte Buddy używanego przez MockK przy starcie testowej JVM. Agent nie trafia do aplikacji.

Testy jednostkowe obejmują m.in. parsowanie odpowiedzi API, repozytoria, mappery, logikę harmonogramu i sesji, koordynator przypomnień oraz ViewModele harmonogramu, klasyfikacji i obu profili. Testy na zapisanych odpowiedziach Jolpica sprawdzają numery startowe Kubicy w latach 2008 i 2019, czasy 70 okrążeń w Kanadzie oraz zgodność wyświetlanych czasów i statusów z odpowiedzią API. Testy widżetu korzystają z tymczasowego pliku DataStore.

## Autor

Adrian Węglarz
