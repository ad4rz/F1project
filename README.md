# F1 Project

Aplikacja na Androida dla fanów Formuły 1: odliczanie do najbliższej sesji, klasyfikacje, kalendarz, wyniki wyścigów, kwalifikacji i sprintów, profile kierowców i zespołów, przypomnienia o sesjach oraz widżet na ekran główny.

![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1.21-7F52FF?logo=kotlin&logoColor=white)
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

Aplikacja nie wymaga kluczy API.

## Stos technologiczny

| Obszar | Technologie |
| --- | --- |
| Język i UI | Kotlin 2.1.21, Jetpack Compose (BOM 2025.05.01), Material 3, Navigation Compose |
| Sieć | Retrofit 3, OkHttp 4.12 (cache dyskowy 10 MB), Gson |
| Praca w tle | WorkManager, AlarmManager (dokładne alarmy z fallbackiem), Jetpack Glance |
| Dane lokalne | DataStore Preferences |
| Asynchroniczność | Kotlin Coroutines, StateFlow |
| Testy | JUnit 4, MockK, kotlinx-coroutines-test, Espresso, Compose UI Test |
| Build | Gradle 8.14.6, Android Gradle Plugin 8.13.0, `compileSdk` / `targetSdk` 36, `minSdk` 24 |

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

`ProfileViewModel` udostępnia trzy stany ekranu — ładowanie, błąd lub dane. `ProfileScreen` pokazuje wspólny nagłówek i statystyki. Kierowca i zespół mają osobne karty z wynikami. Kwalifikacje do sprintu z OpenF1 mogą pojawić się później. O liczbie punktów pokazywanej na ekranie decyduje oficjalna klasyfikacja. Brak punktacji jest oznaczony kreską.

### Dane offline i przypomnienia

OkHttp przechowuje poprawne odpowiedzi dla zakończonych sezonów przez 30 dni, a dla bieżącego sezonu przez 5 minut. Ręczne odświeżenie wymusza próbę pobrania danych z sieci, jeśli jest dostępna. Widżet najpierw sprawdza pamięć podręczną. Ekran startowy i przypomnienia wybierają najbliższą sesję za pomocą `nextSessions`. Parametry `Clock` i `lead` pozwalają sprawdzić w testach konkretną godzinę i wyprzedzenie alarmu.

## Uruchomienie

Otwórz w Android Studio katalog zawierający `settings.gradle.kts`. Do budowania projektu użyj JDK 17 i Android SDK 36. Projekt zawiera Gradle Wrapper.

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

Testy jednostkowe obejmują m.in. parsowanie odpowiedzi API, repozytoria, mappery, logikę harmonogramu i sesji, koordynator przypomnień oraz ViewModele harmonogramu, klasyfikacji i obu profili.

## Autor

Adrian Węglarz
