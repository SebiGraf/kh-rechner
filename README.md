# KH-Rechner

Berechnet die Kohlenhydrate von Speisen und Rezepten. Gedacht für Eltern von Kindern mit Typ-1-Diabetes, damit der Wert für die Insulinpumpe schnell gefunden ist.

**Der KH-Rechner berechnet Kohlenhydrate, keine Insulindosis. Er ist kein Medizinprodukt. Alle Werte sind ohne Gewähr. Es gilt immer die Angabe auf der Packung.**

## Herunterladen

| Gerät | So geht es |
|---|---|
| **Android** | [KH-Rechner.apk herunterladen](https://github.com/SebiGraf/kh-rechner/releases/latest/download/KH-Rechner.apk), öffnen und die Installation erlauben |
| **iPhone, iPad** | [Web-App öffnen](https://sebigraf.github.io/kh-rechner/), dann Teilen → „Zum Home-Bildschirm“ |
| **Windows, Mac, Linux** | [Web-App öffnen](https://sebigraf.github.io/kh-rechner/), in Chrome oder Edge auf „Installieren“ klicken |
| **Ohne Installation** | [KH-Rechner.html](https://github.com/SebiGraf/kh-rechner/releases/latest/download/KH-Rechner.html) speichern und im Browser öffnen |

Nach dem ersten Öffnen läuft alles auch ohne Internet.

## Was die App kann

- Zutat oder Speise suchen, Gramm eingeben, Summe in g Kohlenhydraten, KE und BE ablesen
- Strichcode scannen (rund 17.700 Packungsprodukte aus Österreich)
- Nährwerttabelle fotografieren: liest die Kohlenhydrate je 100 g und je Portion in lateinischer, griechischer und kyrillischer Schrift. Den gelesenen Wert immer mit der Packung vergleichen.
- österreichische Speisen als Richtwerte aus Standardrezepten
- eigene Produkte und Rezepte speichern, sichern und weitergeben
- Gesamtgewicht des fertigen Gerichts und gegessene Menge eingeben: Die App berechnet die gegessenen Kohlenhydrate. Zutaten ohne Kohlenhydrate wie Wasser oder Fleisch muss man nicht eintragen.

## Datenschutz

Eingaben, Rezepte und Fotos bleiben auf dem Gerät. Die Android-App hat keine Internet-Berechtigung.

## Daten und Lizenzen

- **BLS 4.0:** Max Rubner-Institut (2025), Bundeslebensmittelschlüssel, Version 4.0, [DOI 10.25826/Data20251217-134202-0](https://doi.org/10.25826/Data20251217-134202-0), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/deed.de). Übernommen sind Name und verfügbare Kohlenhydrate (`docs/bls.json`).
- **KE-Tabellen:** [VDBD 2017](https://www.diabetesde.org/system/files/documents/kh-tabelle_quelle_vdbd_2017.pdf), [STADA 2017](https://www.stada.de/media/lagpa2zj/kh_be_umrechnungstabelle_mit_beschnitt.pdf) und [B. Braun 2012](https://de.scribd.com/document/175377989/9995678-BE-Tabelle-OPM-03-12-pdf), zusammen 279 Einträge. Die Rechte liegen bei den Herausgebern. Steht eine Speise in mehreren Tabellen, gilt der Mittelwert.
- **Open Food Facts:** [Open Food Facts](https://world.openfoodfacts.org), [Open Database License (ODbL)](https://opendatacommons.org/licenses/odbl/1-0/), Stand 23. Dezember 2026. Bearbeitet: Österreich-Auswahl, widersprüchliche Einträge entfernt, doppelte zusammengefasst. Die bearbeitete Datenbank `docs/off.json` steht ebenfalls unter der ODbL.
- **Programmteile anderer:** siehe [LIZENZEN.md](LIZENZEN.md)

## Mitentwickeln

Die App steckt in `docs/index.html`, die Android-App zeigt genau diese Dateien an. Wer etwas in `docs/` ändert und auf `main` hochlädt, löst alles Weitere aus: GitHub stellt die Web-App online, baut die APK, testet sie in einem Emulator und legt eine neue Version unter „Releases“ ab.

Lokal ausprobieren: `python3 werkzeug/bauen.py`, dann `python3 -m http.server -d docs` und http://localhost:8000 öffnen.
