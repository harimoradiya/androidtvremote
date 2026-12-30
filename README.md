# Android TV Remote — polski przewodnik

To repozytorium to **niezależny fork** projektu **TV Remote for Android TV** autorstwa **Hari Moradiya**:

- upstream: https://github.com/harimoradiya/androidtvremote
- ten fork: https://github.com/anonymousik/androidtvremote-magicmod
- gałąź rozwojowa: `feature/magic-gyroscope`
- licencja: [Apache License 2.0](LICENSE)

Fork zachowuje historię, licencję i autorstwo projektu upstream. Projekt nie jest oficjalnie powiązany z LG, Google ani żadnym producentem telewizorów. Nazwa „MAGIC” oznacza wyłącznie tryb ruchowy tego forka.

**Język angielski:** [README.en.md](README.en.md)

## Co robi aplikacja

Android TV Remote to natywna aplikacja Android łącząca się z kompatybilnymi telewizorami w lokalnej sieci Wi-Fi. Oferuje:

- D-pad, touchpad, klawiaturę i przyciski systemowe;
- odkrywanie urządzeń i parowanie;
- sterowanie multimediami i głośnością;
- natywny tryb **MAGIC** oparty na czujniku orientacji telefonu;
- tryb D-pad ruchu;
- opcjonalny wirtualny kursor tylko dla urządzenia faktycznie udostępniającego ConnectSDK `MouseControl`.

## MAGIC i ograniczenie protokołu

Android TV Remote Protocol w tej implementacji obsługuje `RemoteKeyInject`, a nie komunikaty względnego ruchu kursora.

- **D-pad:** domyślna, działająca ścieżka. Ruch telefonu jest mapowany na kierunki D-pad i wysyłany przez istniejący `TvRemoteViewModel.sendKey`.
- **Wirtualny kursor:** dostępny tylko dla aktywnego urządzenia, które faktycznie zgłasza ConnectSDK `MouseControl`.
- **Cast discovery:** samo wykrycie Cast nie potwierdza obsługi `MouseControl`. Normalne połączenie Android TV nie powinno oferować kursora.
- **Kliknięcie Select:** działa wyłącznie przez faktyczny `MouseControl.click()`.
- **Bez symulacji:** aplikacja nie wysyła nieobsługiwanych komunikatów protokołu Android TV ani nie udaje działania kursora.

Polecenia kursora są ograniczone co do kroku i częstotliwości. Kanał mouse jest zamykany po wyłączeniu MAGIC, rozłączeniu, zatrzymaniu ekranu i zwolnieniu ekranu.

## Czujnik i kalibracja

MAGIC preferuje `TYPE_GAME_ROTATION_VECTOR`, a następnie `TYPE_ROTATION_VECTOR`. Niezależny fallback surowego żyroskopu nie jest implementowany.

1. Włącz MAGIC na ekranie pilota.
2. Utrzymuj telefon w wygodnej pozycji neutralnej.
3. Wybierz **Kalibruj pozycję neutralną**.
4. Odpowiednio ustaw czułość i strefę martwą w **Ustawienia → Sterowanie pilotem**.
5. Wyłącz MAGIC, aby natychmiast zatrzymać czujnik i wrócić do zwykłego D-pada lub touchpada.

Ekran pilota jest zablokowany do pionu. Dane czujnika są przetwarzane lokalnie i nie są wysyłane do telewizora.

## Wymagania

- Android 7.0+ / `minSdk 24`;
- JDK 21 do uruchomienia Gradle Wrapper;
- źródło pozostaje zgodne z Java 17 i Kotlin;
- Android SDK 36 i Build Tools 36.0.0;
- telefon i telewizor w tej samej sieci Wi-Fi;
- czujnik rotation vector lub game rotation vector;
- rzeczywiste połączenie i sparowanie z telewizorem.

## Instalacja i budowanie

```bash
git clone https://github.com/anonymousik/androidtvremote-magicmod.git
cd androidtvremote-magicmod
git checkout feature/magic-gyroscope
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"

./gradlew :app:testDebugUnitTest --stacktrace
./gradlew :app:lintDebug --stacktrace
./gradlew :app:assembleDebug --stacktrace
```

Aplikacja wymaga ignorowanego, lokalnego `app/google-services.json`. Nie commituj prawdziwych danych Firebase. CI może użyć sekretu `GOOGLE_SERVICES_JSON`; bez niego może utworzyć wyłącznie nieprodukcyjny mock do weryfikacji debug.

## Parowanie i pierwsze uruchomienie

1. Połącz telefon i telewizor z tą samą siecią.
2. Otwórz aplikację i wybierz **Odkryj**.
3. Wybierz telewizor z listy.
4. Jeśli telewizor poprosi o kod, wpisz kod parowania.
5. Po połączeniu użyj pilota, touchpada lub D-pada.
6. Aby użyć MAGIC, włącz tryb, skalibruj pozycję i wybierz D-pad.
7. Tryb Virtual Cursor będzie dostępny tylko po rzeczywistym zgłoszeniu `MouseControl`.

## Pobieranie APK i status wydania

GitHub Actions potwierdziło debug APK z commitu `d182a0a6ba88fc71e62000e99d44c9fbdc1dd220`: [Actions run 52861808754](https://github.com/anonymousik/androidtvremote-magicmod/actions/runs/52861808754). Artefakt ma nazwę `android-debug-non-production-d182a0a…`, rozmiar 36 446 483 bajtów i SHA-256 `3874af2ae1f5d000e8dfd802912a30be8f98e18fb33bb5b975c56ffdd3c50b8c`. Jest podpisany standardowym kluczem Android Debug, wykorzystuje nieprodukcyjną konfigurację Google Services i nie jest stabilnym ani produkcyjnym wydaniem.

Nie ma jeszcze stable release ani prerelease/tagu. Nie należy instalować odziedziczonego APK z bazowego commita jako artefaktu nowych zmian. Aktualny status sprawdzaj w:

- [Actions](https://github.com/anonymousik/androidtvremote-magicmod/actions)
- [Releases](https://github.com/anonymousik/androidtvremote-magicmod/releases)

Niepublikowany debug APK nie jest release'em produkcyjnym i może korzystać z nieprodukcyjnej konfiguracji Firebase.

## Prywatność i telemetria

- Próbki orientacji MAGIC są przetwarzane lokalnie.
- Surowe dane czujnika nie są wysyłane do telewizora ani serwera.
- Telewizor otrzymuje tylko kierunki D-pad lub potwierdzoną operację MouseControl.
- Aplikacja zachowuje również integracje Firebase Analytics i Crashlytics z projektu upstream.
- Analityka może rejestrować widoki ekranów, wyniki połączeń, nazwy urządzeń i komunikaty błędów oraz typy mediów.
- Crashlytics może rejestrować logi i wyjątki niekrytyczne w wydaniu.
- Statyczna strona projektu nie ma backendu, analityki ani sterowania telewizorem.

## Strona projektu

Folder [`site/`](site/) zawiera statyczną, responsywną stronę dokumentacyjną. Nie jest to webowy pilot i nie wysyła komunikatów do telewizora. Domyślny język strony to polski; angielska wersja: [`en.html`](site/en.html).

GitHub Pages nie ma potwierdzonego, publicznego deploymentu do czasu zielonego runu CI i włączenia Pages przez właściciela repozytorium.

## Dokumentacja i wsparcie

- [Dokumentacja techniczna MAGIC](docs/MAGIC_MODE.md)
- [Historia zmian](CHANGELOG.md)
- [Licencja Apache 2.0](LICENSE)
- [Zgłaszanie problemów w tym forku](https://github.com/anonymousik/androidtvremote-magicmod/issues)
- [Projekt upstream](https://github.com/harimoradiya/androidtvremote)

## Znane ograniczenia

- Android TV Remote Protocol nie dostarcza kursora;
- Virtual Cursor działa tylko z realnym ConnectSDK `MouseControl`;
- obecne Cast discovery nie gwarantuje obsługi MouseControl;
- czujnik rotation vector jest wymagany;
- UI pilota jest zablokowany w orientacji pionowej;
- fisyczne wyposażenie i ekran połączenia są wymagane do weryfikacji działania;
- produkcyjny release nie został potwierdzony;
- build lokalny jest zależny od dostępności Google Maven i Android SDK.

## Autorstwo i licencja

Autor projektu upstream: **Hari Moradiya**.

Projekt upstream: https://github.com/harimoradiya/androidtvremote

Niezależny fork MAGIC: https://github.com/anonymousik/androidtvremote-magicmod

Kod jest dostępny na licencji Apache 2.0. Zachowano licencję, historię i noty projektowe upstream.
