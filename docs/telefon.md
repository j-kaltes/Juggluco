# Juggluco auf dem Smartphone

[English](phone-ui.md) · [Zurück zur README](../README.md)

Diese Anleitung zeigt den Branch **ui/polish** im [inoffiziellen Fork](https://github.com/nfoerster/Juggluco/tree/ui/polish). Tippe zum Vergrößern auf ein Bild. Die Aufnahmen zeigen Beispieldaten. Welche Einträge du siehst, hängt auch von deiner Android-Version, der App-Variante und der Geräteausstattung ab.

## Hochformat einschalten

Die Sperre ist standardmäßig ausgeschaltet. Im Querformat hast du für längere Verläufe mehr Platz auf der Zeitachse. Im Hochformat kannst du Menüs und die Mengeneingabe leichter mit einer Hand bedienen.

1. Tippe im Querformat ins linke Viertel der Kurve. Wähle **Hauptmenü** für die vollständige Übersicht oder öffne direkt die **Einstellungen**.
2. Wähle **Einstellungen → Anzeige → Hochformat fixieren**. Die Zeitachse der Kurve bleibt waagerecht. Das Beispiel zeigt die vier Menügruppen bei Standardschrift in zwei Spalten. Bei wenig Platz oder großer Schrift stehen die Gruppen untereinander.
3. Hebe die Sperre auf, um wieder deine bisherigen Drehoptionen zu verwenden. Die Sperre gilt nur für Juggluco.

<p>
<a href="phone-ui/de-menu.png"><img src="phone-ui/de-menu.png" alt="Hauptmenü mit getrennten Haken für Original und Kalibriert" width="235"></a>
<a href="phone-ui/de-settings.png"><img src="phone-ui/de-settings.png" alt="Einheit, Untermenüs, Schalter und Hilfe in den Einstellungen" width="235"></a>
<a href="phone-ui/de-portrait.png"><img src="phone-ui/de-portrait.png" alt="Hochformat fixieren unter Anzeige eingeschaltet" width="235"></a>
</p>

Für die Farben aus den Bildern öffnest du **Einstellungen → Anzeige → Design**. Wähle unter **Dunkel** den Eintrag **Default** und tippe auf **Anwenden**. Bei der ersten Einrichtung kann ein anderes Design aktiv sein.

## Kurven ein- und ausblenden

Im Hauptmenü unter **Anzeige** haben **Scans**, **Stream** und **Verlauf** jeweils zwei Haken. **Original** zeigt die aufgezeichnete Reihe. **Kalibriert** blendet die zugehörigen kalibrierten Werte ein, sofern welche vorliegen. Du kannst beide Reihen gleichzeitig betrachten oder beide ausblenden. Die Haken ändern nur die Darstellung und starten keine Kalibrierung. Ist unter **Kalibrierung** die Option **Alle Werte** eingeschaltet, zeigt die kalibrierte Reihe bei fehlender Kalibrierung den Originalwert.

<p>
<a href="phone-ui/de-menu-wide.png"><img src="phone-ui/de-menu-wide.png" alt="Alle vier Menügruppen im Querformat" width="725"></a>
</p>

Im kompakten Menü direkt auf der Kurve erscheint die zweite Spalte bei vorhandenen Kalibrierungen oder wenn **Alle Werte** für den dargestellten Sensor gilt. Die runden Haken gehören zu **Kalibriert**, die eckigen zu **Original**. Im Beispiel sind beim Stream beide Reihen sichtbar, beim Verlauf nur das Original. Die Scans sind ausgeblendet.

<p>
<a href="phone-ui/de-compact.png"><img src="phone-ui/de-compact.png" alt="Kalibriert und Original im kompakten Kurvenmenü" width="180"></a>
</p>

## Empfänger auswählen

Ein Pfeil in den **Einstellungen** öffnet eine weitere Ansicht. Mit einem Schalter änderst du die Auswahl direkt in der Zeile. Unter **Datenaustausch** findest du getrennte Bereiche für Empfänger-Apps, Dienste und Geräte.

1. Wähle **EverSense Broadcast**, **Patched Libre**, **xDrip Broadcast** oder **Glucodata Broadcast** aus.
2. Markiere die Apps, die diesen Broadcast empfangen sollen. Tippe auf **Speichern**. Mit **Abbrechen** behältst du deine bisherige Auswahl. Zum Abschalten entfernst du alle Haken und speicherst erneut.
3. **Aktiv** bedeutet, dass mindestens eine Empfänger-App ausgewählt ist. Findet Juggluco keine passende App, erscheint ein Hinweis und die Auswahl für diesen Broadcast wird geleert.

<p>
<a href="phone-ui/de-exchange.png"><img src="phone-ui/de-exchange.png" alt="Datenaustausch mit Status und Pfeilen" width="235"></a>
<a href="phone-ui/de-receivers.png"><img src="phone-ui/de-receivers.png" alt="Empfänger für den xDrip-Broadcast auswählen" width="235"></a>
<a href="phone-ui/de-libreview.png"><img src="phone-ui/de-libreview.png" alt="LibreView mit Kontodaten und Optionen für die Übertragung" width="235"></a>
</p>

Bei **LibreView** zeigt **Aktiv** an, dass das Senden eingeschaltet ist. Tippe auf die Zeile, um das Konto und die Übertragungsoptionen zu prüfen. Am Status kannst du nicht ablesen, ob Daten angekommen sind. **Health Connect** lässt sich direkt umschalten.

<p>
<a href="phone-ui/de-exchange-wide.png"><img src="phone-ui/de-exchange-wide.png" alt="Datenaustausch im Querformat" width="725"></a>
</p>

## Mengen zuordnen

Über **LibreView → Mengen senden** öffnest du die Kategorien. **Uploader** und **Webserver** verwenden für Nightscout dieselbe Zuordnung. Beide Dienste haben eine eigene Einstellung. Beim Uploader heißt sie **Mengen senden**, beim Webserver **Mengen freigeben**. Tippe auf die Zeile, um die Zuordnung und den Schalter für diesen Dienst zu sehen.

Bei **Dexcom Clarity** stehen der Schalter **Mengen senden** und die Schaltfläche **Kategorien** nebeneinander. Du kannst die Option direkt ändern und die Kategorien getrennt davon öffnen.

<p>
<a href="phone-ui/de-clarity.png"><img src="phone-ui/de-clarity.png" alt="Dexcom Clarity mit dem Schalter neben Kategorien" width="235"></a>
<a href="phone-ui/de-uploader.png"><img src="phone-ui/de-uploader.png" alt="Uploader mit Status für Mengen senden" width="235"></a>
<a href="phone-ui/de-server.png"><img src="phone-ui/de-server.png" alt="Webserver mit Status für Mengen freigeben" width="235"></a>
</p>

## Uhren und Alarme

Öffne **Uhren** im Hauptmenü. Wenn du **Wear OS** einschaltest, erscheint daneben **Konfigurieren**. Der Webserver hat eine eigene Schaltfläche. Bei **Kerfstok** wird der Statusknopf sichtbar, sobald die Verbindung eingeschaltet ist. Der GadgetBridge-Test gehört zur Debug-Version.

Unter **Einstellungen → Alarme** stehen die Alarme bei den zugehörigen Tönen. Auf kleinen Bildschirmen kannst du zu den unteren Einstellungen scrollen. Die Zahlen in den Bildern sind Testwerte.

<p>
<a href="phone-ui/de-watch.png"><img src="phone-ui/de-watch.png" alt="Wear OS mit Schalter und Konfigurieren" width="235"></a>
<a href="phone-ui/de-alarms.png"><img src="phone-ui/de-alarms.png" alt="Alarme und die zugehörigen Töne" width="235"></a>
<a href="phone-ui/de-more-alarms.png"><img src="phone-ui/de-more-alarms.png" alt="Weitere Alarme" width="235"></a>
</p>

## Zu den Bildern

Die Android-Ansichten wurden mit Robolectric unter Android 15 dargestellt. Das kompakte Kurvenmenü stammt direkt aus dem nativen Zeichencode und wurde mit NanoVG gerendert. Die Tests verwenden simulierte Einstellungen, Platzhalterkonten und Beispielnamen für Empfänger-Apps. Ein echter Glukosesensor, Live-Uploads und die Alarmausgabe waren dabei nicht Teil der Prüfung. Die ursprüngliche App findest du im [Originalprojekt](https://github.com/j-kaltes/Juggluco).
