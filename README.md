<p align="center">
  <img src="docs/banner.svg" width="100%" alt="GestureFlow">
</p>

<h1 align="center">GestureFlow</h1>

<p align="center">
  <b>Scrollen und liken per Geste – in jeder App.</b><br>
  Ein kleiner AccessibilityService für Android. Kein Konto, keine Werbung, kein Netz.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-11%2B-0FA37F?style=for-the-badge" alt="Android 11+">
  <img src="https://img.shields.io/badge/Kotlin-2.0-0FA37F?style=for-the-badge" alt="Kotlin">
  <img src="https://img.shields.io/badge/Gr%C3%B6%C3%9Fe-9.5_MB-0FA37F?style=for-the-badge" alt="9.5 MB">
  <img src="https://img.shields.io/badge/Preis-kostenlos-0FA37F?style=for-the-badge" alt="kostenlos">
</p>

<p align="center">
  <br>
  <a href="../../releases/latest">
    <img src="https://img.shields.io/badge/Download-APK_herunterladen-16C98D?style=for-the-badge&logo=android&logoColor=white" alt="Download">
  </a>
</p>

---

## Was ist GestureFlow?

GestureFlow führt Wisch- und Tipp-Gesten in anderen Apps aus. Du tippst in GestureFlow auf einen Knopf, die Geste läuft im Hintergrund – zum Beispiel in Instagram, TikTok oder in einer Liste mit vielen Einträgen.

Die Gesten sind bewusst nicht perfekt gleich. Startpunkt, Endpunkt und Dauer ändern sich bei jedem Wisch leicht. Das fühlt sich natürlicher an als ein starrer Ablauf.

GestureFlow liest **keine** Bildschirminhalte. Der Service darf nur Gesten ausführen, sonst nichts.

## Funktionen

| | |
|---|---|
| **Scrollen** | Nach unten und nach oben, Dauer von 80 bis 800 ms. |
| **Doppeltipp** | Zwei schnelle Tipps in der Bildschirmmitte, zum Beispiel für ein Like. |
| **Auto-Scroll** | Scrollt im eingestellten Takt weiter, die Pause schwankt leicht. |
| **Like alle n Scrolls** | Optional ein Doppeltipp nach jeder n-ten Geste. |
| **Natürliche Abweichung** | Zufall von 0 bis 30 Prozent auf Position und Dauer. |
| **Hell und Dunkel** | Eigenes Türkis statt Standard-Lila. Die Wahl bleibt gespeichert. |
| **Externe Trigger** | Samsung Routines, RegiStar und Tasker können jede Aktion starten. |

## Download

Die App liegt bei den **Releases** – dort gibt es die APK für jede Version.

<p align="center">
  <a href="../../releases/latest"><b>Zu den Releases</b></a>
</p>

**Installieren:**

1. APK herunterladen und auf dem Handy antippen. Bei „Unbekannte Apps installieren“ **Zulassen** wählen.
2. **Einstellungen → Apps → GestureFlow → Menü (drei Punkte) → „Eingeschränkte Einstellungen zulassen“.** Ohne diesen Schritt bietet Samsung den Service nicht an.
3. GestureFlow öffnen und **Service einschalten** tippen.
4. In der Liste **GestureFlow – Gesten** einschalten und den Hinweis bestätigen.
5. Der Punkt oben wird grün. Jetzt funktionieren die Test-Knöpfe.

## Von außen starten

Die Activity `ActionShortcutActivity` hat kein Fenster. Sie führt eine Aktion aus und schließt sofort.

| Weg | Beispiel |
|---|---|
| Deep-Link | `gestureflow://action/SCROLL_DOWN` |
| Deep-Link | `gestureflow://action/SCROLL_UP` |
| Deep-Link | `gestureflow://action/DOUBLE_TAP_LIKE` |
| Deep-Link | `gestureflow://action/AUTO_SCROLL_TOGGLE` |
| Intent-Action | `com.gestureflow.action.TOGGLE_AUTO_SCROLL` |
| Broadcast | Action `com.gestureflow.action.COMMAND`, Extra `com.gestureflow.extra.COMMAND` |

```bash
adb shell am broadcast -a com.gestureflow.action.COMMAND -p com.gestureflow \
  --es com.gestureflow.extra.COMMAND SCROLL_DOWN
```

## Selbst bauen

<details>
<summary>Anleitung öffnen</summary>

Voraussetzungen: JDK 17 und das Android SDK (Platform 35, Build-Tools 35).

```bash
gradle assembleRelease
```

Oder das Projekt in Android Studio öffnen und **Run** drücken. Die Release-Variante ist mit dem Debug-Schlüssel signiert, damit sie ohne Keystore installiert werden kann. GitHub baut bei jedem Release-Tag automatisch eine APK (siehe `.github/workflows/release.yml`).

</details>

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
