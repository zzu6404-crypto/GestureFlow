# GestureFlow

**Wisch- und Tipp-Gesten für jede Android-App.**

GestureFlow scrollt und tippt für dich – in Instagram, TikTok, in Einstellungen oder in jeder anderen App. Die App nutzt einen Android AccessibilityService und führt echte Gesten aus. Sie liest keine Bildschirminhalte und sendet nichts ins Netz.

## Screenshots

| Hell | Auto-Scroll läuft | Dunkel |
|---|---|---|
| ![Hell](docs/01-light.jpg) | ![Auto-Scroll](docs/02-run.jpg) | ![Dunkel](docs/03-dark.jpg) |

## Funktionen

- **Nach unten und nach oben scrollen** – die Wisch-Geste dauert 80–800 ms.
- **Doppeltipp (Like)** – zwei schnelle Tipps in der Bildschirmmitte.
- **Auto-Scroll** – scrollt im eingestellten Takt weiter, mit leicht zufälliger Pause.
- **Like alle n Scrolls** – optional ein Doppeltipp nach jeder n-ten Wisch-Geste.
- **Natürliche Gesten** – Startpunkt, Endpunkt und Dauer ändern sich bei jedem Wisch leicht (einstellbar von 0 bis 30 %).
- **Dunkel, Hell oder System** – eigenes Türkis, kein Standard-Lila. Die Wahl bleibt gespeichert.
- **Von außen startbar** – Samsung Routines, RegiStar und Tasker können jede Aktion direkt auslösen.

## Installieren

Die fertige APK liegt bei den [Releases](../../releases/latest).

1. APK auf das Handy laden und antippen. Bei „Unbekannte Apps installieren“ **Zulassen** wählen.
2. **Einstellungen → Apps → GestureFlow → Menü (drei Punkte) → „Eingeschränkte Einstellungen zulassen“.** Ohne diesen Schritt bietet Samsung den Service nicht an.
3. GestureFlow öffnen und auf **Service einschalten** tippen.
4. In der Liste **GestureFlow – Gesten** einschalten und den Hinweis bestätigen.
5. Der Punkt oben wird grün. Jetzt funktionieren die Test-Buttons.

Android 11 oder neuer.

## Von außen starten

Die Activity `ActionShortcutActivity` hat kein Fenster. Sie führt eine Aktion aus und schließt sofort.

| Weg | Beispiel |
|---|---|
| Deep-Link | `gestureflow://action/SCROLL_DOWN` |
| Deep-Link | `gestureflow://action/SCROLL_UP` |
| Deep-Link | `gestureflow://action/DOUBLE_TAP_LIKE` |
| Deep-Link | `gestureflow://action/AUTO_SCROLL_TOGGLE` |
| Intent-Action | `com.gestureflow.action.TOGGLE_AUTO_SCROLL` |
| Broadcast (Tasker / adb) | Action `com.gestureflow.action.COMMAND`, Extra `com.gestureflow.extra.COMMAND` |

Befehle: `SCROLL_DOWN`, `SCROLL_UP`, `DOUBLE_TAP_LIKE`, `CLICK`, `AUTO_SCROLL_ON`, `AUTO_SCROLL_OFF`, `AUTO_SCROLL_TOGGLE`, `STOP`.

```bash
adb shell am broadcast -a com.gestureflow.action.COMMAND -p com.gestureflow \
  --es com.gestureflow.extra.COMMAND SCROLL_DOWN
```

## Selbst bauen

Voraussetzungen: JDK 17 und das Android SDK (Platform 35, Build-Tools 35).

```bash
gradle assembleRelease
```

Oder das Projekt in Android Studio öffnen und **Run** drücken. Die Release-Variante ist mit dem Debug-Schlüssel signiert, damit sie ohne Keystore installiert werden kann. GitHub baut bei jedem Release-Tag automatisch eine APK (siehe `.github/workflows/release.yml`).

## Projektstruktur

```
app/src/main/
├── AndroidManifest.xml
├── java/com/gestureflow/
│   ├── GestureControllerService.kt   # AccessibilityService, Gesten, Auto-Scroll
│   ├── GestureContract.kt            # Aktionen, Extras, Standardwerte
│   ├── GestureCommands.kt            # Befehl per Broadcast senden
│   ├── ServiceUtils.kt               # Prüfen, ob der Service an ist
│   ├── Prefs.kt                      # Einstellungen
│   ├── MainActivity.kt               # Steuerungs-App
│   └── ActionShortcutActivity.kt     # Trigger ohne Fenster für Routines & Co.
└── res/
    ├── layout/activity_main.xml
    ├── xml/accessibility_service_config.xml
    ├── values/{colors,strings,themes}.xml
    └── values-night/themes.xml
```

## Hinweis

Die App führt Gesten in fremden Apps aus. Prüfe vorher, ob das dort erlaubt ist. Automatisches Liken und Scrollen kann gegen die Nutzungsbedingungen einer Plattform verstoßen.
