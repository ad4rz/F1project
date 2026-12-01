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

Projekt jest podzielony na trzy warstwy w stylu MVVM z jednokierunkowym przepływem danych:

```
app/src/main/java/com/example/f1project/
├── data/            # repozytoria, klienty Retrofit, DTO, polityka cache
│   └── remote/      #   F1ApiService, OpenF1ApiService, F1Services (OkHttp + cache)
├── domain/          # modele domenowe, mappery DTO → model, logika sesji
├── ui/              # ekrany Compose + ViewModele
│   ├── start/  standings/  calendar/  results/  profile/  settings/
│   └── theme/       #   motyw, układ responsywny, wspólne komponenty
├── notifications/   # alarmy, powiadomienia, koordynator przypomnień, odzyskiwanie po restarcie
├── widget/          # widżet Glance i worker aktualizujący
└── util/            # formatowanie liczb i czasu, LatestRequest
```

Kilka decyzji projektowych:

- **Wynik operacji jako typ** – repozytoria zwracają `RepositoryResult` (sukces / błąd z komunikatem), więc UI nie obsługuje wyjątków.
- **Polityka cache w jednym miejscu** – sezony zakończone są cache'owane 30 dni, bieżący 5 minut; odpowiedzi z błędami nie trafiają do cache. Dostępne są osobne klienty: standardowy, wymuszający sieć (odświeżanie) i tylko-cache (widżet).
- **`LatestRequest`** – nowe zapytanie anuluje poprzednie, dzięki czemu szybka zmiana sezonu nie nadpisze ekranu starszą odpowiedzią.
- **Jeden próg czasu dla odliczania i alarmów** – `nextSessions(races, clock, lead)` obsługuje zarówno licznik na ekranie startowym, jak i przypomnienia z wyprzedzeniem.
- **Wstrzykiwany `Clock`** – logika zależna od czasu jest deterministycznie testowalna.

## Uruchomienie

### Wymagania

- Android Studio (wersja obsługująca AGP 8.13) oraz JDK 17
- Urządzenie lub emulator z Androidem 7.0 (API 24) lub nowszym
- Dostęp do internetu przy pierwszym uruchomieniu

### Kroki

```bash
git clone <adres-repozytorium>
cd F1project
./gradlew assembleDebug        # Windows: gradlew.bat assembleDebug
./gradlew installDebug         # instalacja na podłączonym urządzeniu / emulatorze
```

Możesz też otworzyć projekt w Android Studio i uruchomić konfigurację `app`.

### Uprawnienia

| Uprawnienie | Cel |
| --- | --- |
| `INTERNET`, `ACCESS_NETWORK_STATE` | pobieranie danych i wykrywanie trybu offline |
| `POST_NOTIFICATIONS` | powiadomienia (Android 13+) |
| `SCHEDULE_EXACT_ALARM` | dokładne przypomnienia (Android 12+); bez zgody aplikacja przechodzi na alarmy niedokładne |
| `RECEIVE_BOOT_COMPLETED` | przywrócenie alarmów po restarcie urządzenia |

## Testy

```bash
./gradlew testDebugUnitTest          # testy jednostkowe (JVM)
./gradlew connectedDebugAndroidTest  # testy instrumentalne (wymagają urządzenia)
```

Testy jednostkowe obejmują m.in. parsowanie odpowiedzi API, repozytoria, mappery, logikę harmonogramu i sesji, koordynator przypomnień oraz ViewModele kalendarza, klasyfikacji i profilu kierowcy.

## Autor

Adrian Węglarz
