const modeTabs = [...document.querySelectorAll('[role="tab"]')];

function selectMode(tab) {
  for (const item of modeTabs) {
    const selected = item === tab;
    item.setAttribute("aria-selected", String(selected));
    item.tabIndex = selected ? 0 : -1;
    document.getElementById(item.getAttribute("aria-controls")).hidden = !selected;
  }
}

for (const [index, tab] of modeTabs.entries()) {
  tab.addEventListener("click", () => selectMode(tab));
  tab.addEventListener("keydown", (event) => {
    if (!["ArrowLeft", "ArrowRight", "Home", "End"].includes(event.key)) return;
    event.preventDefault();
    const next = event.key === "Home" ? 0
      : event.key === "End" ? modeTabs.length - 1
        : (index + (event.key === "ArrowRight" ? 1 : modeTabs.length - 1)) % modeTabs.length;
    modeTabs[next].focus();
    selectMode(modeTabs[next]);
  });
}

const isPolish = document.documentElement.lang === "pl";
const steps = isPolish ? [
  { title: "Pobierz wyłącznie zweryfikowany debug APK", description: "GitHub Actions zweryfikował debug APK z commita d182a0a w runie 52861808754: rozmiar 36 446 483 bajtów, SHA-256 3874af2ae1f5d000e8dfd802912a30be8f98e18fb33bb5b975c56ffdd3c50b8c. To nie jest stable release. Nie instaluj odziedziczonego APK z bazowego commita jako wydania MAGIC.", link: "https://github.com/anonymousik/androidtvremote-magicmod/actions/runs/52861808754", label: "Otwórz zweryfikowany run CI" },
  { title: "Połącz oba urządzenia z tą samą siecią", description: "Połącz telefon Android i kompatybilny Android TV z tą samą siecią Wi-Fi i podsiecią. Odkrywanie i parowanie używają istniejącej ścieżki sieci lokalnej." },
  { title: "Otwórz aplikację i sparuj urządzenia", description: "Uruchom zainstalowaną aplikację, otwórz Odkryj, wybierz telewizor i zakończ pokazane na TV pole parowania." },
  { title: "Włącz MAGIC na ekranie pilota", description: "Po połączeniu włącz tryb MAGIC. Czujnik jest rejestrowany tylko przy włączonym trybie, aktywnym ekranie i aktywnym połączeniu z TV." },
  { title: "Skalibruj pozycję neutralną", description: "Utrzymuj telefon w wygodnej, neutralnej pozycji i wybierz Kalibruj pozycję neutralną. Powtórz kalibrację po zmianie trzymania." },
  { title: "Najpierw użyj wyjścia D-pad", description: "W Ustawienia → Sterowanie pilotem wybierz Kierunki D-pad. Ta ścieżka wysyła istniejące polecenia Android TV RemoteKeyInject i nie porusza kursora." },
  { title: "Sprawdź bramkę Virtual Cursor", description: "Virtual Cursor wymaga realnego, aktywnego urządzenia ConnectSDK z MouseControl. Obecne Cast discovery to nie dowodzi. W takim przypadku opcja musi pozostać niedostępna." },
  { title: "Wróć do zwykłego pilota", description: "Wyłącz MAGIC, aby zatrzymać czujnik i wrócić do zwykłego D-pada lub touchpada. Kanał MouseControl jest zamykany przy wyjściu i rozłączeniu." },
  { title: "Rozwiąż typowy problem", description: "Sprawdź Wi-Fi, parowanie, czujnik, kalibrację i czułość/strefę martwą. Przy zgłoszeniu podaj model Android, telefon i TV oraz logi — nigdy nie wysyłaj haseł lub kluczy." }
] : [
  { title: "Download only the verified debug APK", description: "GitHub Actions verified a debug APK from commit d182a0a in run 52861808754: 36,446,483 bytes, SHA-256 3874af2ae1f5d000e8dfd802912a30be8f98e18fb33bb5b975c56ffdd3c50b8c. It is not a stable release. Do not install the inherited base-branch APK as a MAGIC release.", link: "https://github.com/anonymousik/androidtvremote-magicmod/actions/runs/52861808754", label: "Open the verified CI run" },
  { title: "Put both devices on the same network", description: "Connect the Android phone and compatible Android TV to the same Wi-Fi network/subnet. Discovery and pairing use the existing local-network path." },
  { title: "Open the app and pair", description: "Launch the installed app, open discovery, select the TV, and complete the pairing prompt shown by the television." },
  { title: "Enable MAGIC on the remote screen", description: "After connection, enable MAGIC. The sensor listener starts only when MAGIC is enabled, the remote screen is active, and the TV is connected." },
  { title: "Calibrate the neutral position", description: "Hold the phone steady in a comfortable neutral pose, then tap Calibrate neutral position. Recalibrate when the holding position changes." },
  { title: "Use D-pad output first", description: "Choose D-pad directions in Settings → Remote Controls. This mode sends existing Android TV RemoteKeyInject commands and does not move a pointer." },
  { title: "Understand the Virtual Cursor gate", description: "Cursor mode needs a real active ConnectSDK device with MouseControl. Current Cast discovery does not prove support, so the option remains unavailable. No unsupported protocol message is sent." },
  { title: "Return to regular remote controls", description: "Disable MAGIC to stop sensor delivery and use the standard D-pad or touchpad. The MouseControl channel closes on lifecycle exit and disconnect." },
  { title: "Troubleshoot the connection", description: "Check Wi-Fi, pairing, sensor availability, calibration, sensitivity and dead zone. Include Android, phone and TV models and relevant logs in bug reports—never credentials." }
];

const stepList = document.getElementById("step-list");
const stepCount = document.getElementById("step-count");
const stepTitle = document.getElementById("step-title");
const stepDescription = document.getElementById("step-description");
const stepLink = document.getElementById("step-link");
const stepProgress = document.getElementById("step-progress");
const stepAnnouncement = document.getElementById("step-announcement");

function selectStep(index, moveFocus = false) {
  const step = steps[index];
  for (const [buttonIndex, button] of [...stepList.querySelectorAll("button")].entries()) {
    if (buttonIndex === index) button.setAttribute("aria-current", "step");
    else button.removeAttribute("aria-current");
    if (moveFocus && buttonIndex === index) button.focus();
  }
  stepCount.textContent = isPolish
    ? `KROK ${String(index + 1).padStart(2, "0")} / ${String(steps.length).padStart(2, "0")}`
    : `STEP ${String(index + 1).padStart(2, "0")} / ${String(steps.length).padStart(2, "0")}`;
  stepTitle.textContent = step.title;
  stepDescription.textContent = step.description;
  stepLink.href = step.link ?? "#calibration";
  stepLink.textContent = `${step.label ?? (isPolish ? "Przejdź do kalibracji" : "Review calibration guidance")} ↗`;
  stepProgress.style.width = `${((index + 1) / steps.length) * 100}%`;
  stepAnnouncement.textContent = isPolish
    ? `Krok ${index + 1} z ${steps.length}: ${step.title}`
    : `Step ${index + 1} of ${steps.length}: ${step.title}`;
}

for (const [index, step] of steps.entries()) {
  const item = document.createElement("li");
  const button = document.createElement("button");
  button.type = "button";
  button.innerHTML = `<span class="step-no">${String(index + 1).padStart(2, "0")}</span><span class="step-label"></span>`;
  button.querySelector(".step-label").textContent = step.title;
  button.addEventListener("click", () => selectStep(index));
  button.addEventListener("keydown", (event) => {
    if (!["ArrowDown", "ArrowUp", "Home", "End"].includes(event.key)) return;
    event.preventDefault();
    const next = event.key === "Home" ? 0
      : event.key === "End" ? steps.length - 1
        : (index + (event.key === "ArrowDown" ? 1 : steps.length - 1)) % steps.length;
    selectStep(next, true);
  });
  item.append(button);
  stepList.append(item);
}
selectStep(0);

const themeToggle = document.getElementById("theme-toggle");
themeToggle.addEventListener("click", () => {
  const useLight = document.documentElement.dataset.theme !== "light";
  document.documentElement.dataset.theme = useLight ? "light" : "dark";
  themeToggle.setAttribute("aria-pressed", String(useLight));
  if (isPolish) {
    themeToggle.setAttribute("aria-label", useLight ? "Przełącz na ciemny motyw" : "Przełącz na jasny motyw");
  } else {
    themeToggle.setAttribute("aria-label", `Switch to ${useLight ? "dark" : "light"} theme`);
  }
});
