# GestureFlow

Eine kleine Android-App, die Wisch- und Tipp-Gesten in jeder App ausführt.
Sie nutzt einen AccessibilityService mit `canPerformGestures="true"`.
Die App liest keine Bildschirminhalte.

## Funktionen

- **Scrollen nach unten / oben** – die Geste dauert frei wählbar (80–800 ms).
- **Doppeltipp (Like)** – zwei schnelle Tipps in der Bildschirmmitte.
- **Auto-Scroll** – scrollt immer weiter. Die Pause ist einstellbar und leicht zufällig.
- **Like alle n Scrolls** – optional ein Doppeltipp nach jeder n-ten Wisch-Geste.
- **Zufällige Abweichung** – Startpunkt, Endpunkt und Dauer ändern sich jedes Mal leicht.
- **Dunkel / Hell / System** – eigenes Türkis als Akzentfarbe.

## Von außen starten (Samsung Routines, RegiStar, Tasker)

Die Activity `ActionShortcutActivity` hat kein Fenster. Sie führt eine Aktion aus und schließt sofort.

| Weg | Beispiel |
|---|---|
| Deep-Link | `gestureflow://action/SCROLL_DOWN` |
| Deep-Link | `gestureflow://action/SCROLL_UP` |
| Deep-Link | `gestureflow://action/DOUBLE_TAP_LIKE` |
| Deep-Link | `gestureflow://action/AUTO_SCROLL_TOGGLE` |
| Intent-Action | `com.gestureflow.action.TOGGLE_AUTO_SCROLL` |
| Broadcast (Tasker / adb) | Action `com.gestureflow.action.COMMAND`, Extra `com.gestureflow.extra.COMMAND` mit dem Befehl |

Befehle: `SCROLL_DOWN`, `SCROLL_UP`, `DOUBLE_TAP_LIKE`, `CLICK`, `AUTO_SCROLL_ON`, `AUTO_SCROLL_OFF`, `AUTO_SCROLL_TOGGLE`, `STOP`.

adb-Beispiel:

```bash
adb shell am broadcast -a com.gestureflow.action.COMMAND -p com.gestureflow --es com.gestureflow.extra.COMMAND SCROLL_DOWN
```

## APK bauen

Voraussetzungen: JDK 17 und das Android SDK (Platform 35, Build-Tools 35).

```bash
./gradlew assembleRelease
```

Die Datei liegt danach in `app/build/outputs/apk/release/app-release.apk`.
Die Release-Variante ist mit dem Debug-Schlüssel signiert. So lässt sie sich ohne Keystore installieren.

In Android Studio: **Build → Generate Signed Bundle / APK → APK**, oder einfach **Run**.

## Installieren und einschalten

1. APK auf das Handy kopieren und antippen. Bei der Warnung „Unbekannte Apps installieren“ **Zulassen** wählen.
2. Öffne **Einstellungen → Apps → GestureFlow**.
   Tippe oben auf das Menü (⋮) → **Eingeschränkte Einstellungen zulassen**.
   Das ist bei Samsung nötig, sonst darf die App den Service nicht anbieten.
3. Öffne GestureFlow und tippe auf **Service einschalten**.
4. Wähle in der Liste **GestureFlow – Gesten** und schalte es ein. Bestätige den Hinweis.
5. Zurück in GestureFlow: Der Punkt wird grün. Jetzt funktionieren die Test-Buttons.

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

Gesten in fremden Apps können gegen deren Nutzungsbedingungen verstoßen. Nutze die App nur dort, wo es erlaubt ist.
