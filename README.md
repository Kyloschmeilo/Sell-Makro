# Sell Macro (Fabric, Minecraft 26.2)

Client-Mod, die die `/sell` GUI eines Servers automatisch immer wieder mit einem Item-Typ füllt.

## Ablauf

1. `/sellmacro <item>` eingeben, z. B. `/sellmacro wheat` oder `/sellmacro minecraft:diamond`.
2. Die Mod schickt `/sell` an den Server und wartet, bis die GUI offen ist.
3. Jeder Stack des gewählten Items aus deinem Inventar (inkl. Hotbar) wird per Shift-Klick in die GUI gelegt.
4. Die Mod schließt die GUI (dabei verkauft der Server die Items) und öffnet sie mit `/sell` erneut.
5. Das wiederholt sich so lange, bis **du** die `/sell` GUI selbst schließt (Esc oder Inventar-Taste).

Hast du gerade keine passenden Items, bleibt die GUI offen und die Mod legt neue Items ein, sobald welche
in deinem Inventar landen.

## Befehle

| Befehl | Beschreibung |
| --- | --- |
| `/sellmacro gui` | Einstellungen und Presets in einer GUI (auch Taste **J**) |
| `/sellmacro <item> [item ...]` | Makro mit bis zu 9 Items starten (Tab-Vervollständigung funktioniert) |
| `/sellmacro hand` | Item in der Hand verkaufen |
| `/sellmacro stop` | Makro sofort beenden |
| `/sellmacro preset save <name>` | Zuletzt gestartete Items als Preset speichern |
| `/sellmacro preset <name>` | Preset starten |
| `/sellmacro preset list` / `delete <name>` | Presets anzeigen / löschen |
| `/sellmacro confirm <true\|false>` | Mit dem grünen Haken in der GUI verkaufen statt sie neu zu öffnen (Standard an) |
| `/sellmacro delay <0-20>` | Ticks zwischen zwei Shift-Klicks (`0` = alles im selben Tick, Standard `1`) |
| `/sellmacro protect <true\|false>` | Umbenannte/verzauberte Items nie verkaufen (Standard an) |
| `/sellmacro damagestop <true\|false>` | Bei Schaden sofort stoppen und die GUI schließen (Standard an) |
| `/sellmacro autoresume <true\|false>` | Nach Server-Neustart/Transfer automatisch weitermachen (Standard an) |
| `/sellmacro idle <minuten>` | Letztes Makro nach so vielen Minuten ohne Eingabe starten (Standard `3`, `0` = aus) |
| `/sellmacro limit rounds <n>` | Nach n Runden stoppen (`0` = aus) |
| `/sellmacro limit money <betrag>` | Ab diesem Verdienst stoppen (`0` = aus) |
| `/sellmacro earnings test <nachricht>` | Prüfen, welcher Betrag in einer Chat-Nachricht erkannt wird |
| `/sellmacro earnings pattern <regex>` / `reset` | Eigenes Muster für die Geld-Erkennung (erste Gruppe = Betrag) |
| `/sellmacro settings` | Alle Einstellungen anzeigen |
| `/sellmacro uuid` | Eigene UUID anzeigen (für die Freischaltung) |

**Bestätigen-Knopf:** Hat die `/sell` GUI einen Knopf zum Verkaufen (z. B. den grünen Haken unten rechts), klickt die
Mod ihn nach dem Befüllen an. Die GUI bleibt offen und wird nur geleert, `/sell` wird nicht jede Runde neu gesendet.
Erkannt wird der Knopf als einziges fremdes Item in der GUI, bei mehreren am Namen (z. B. „Verkaufen“) oder als letztes.

**Auto-Fortsetzen:** Wirst du durch einen Server-Neustart gekickt oder auf einen anderen Server transferiert, wartet
das Makro bis zu 10 Minuten, bis du wieder auf einem Server bist, und macht dann mit denselben Items weiter. Verlässt du
den Server selbst über „Verbindung trennen“, wird das Makro beendet.

**AFK-Start:** Hast du 3 Minuten lang weder eine Taste gedrückt noch die Maus bewegt, startet die Mod das zuletzt
genutzte Makro von selbst. Das klappt auch, wenn Minecraft im Hintergrund läuft.

**Taste K** (änderbar unter Steuerung → Sell Macro) startet/stoppt das Makro mit den zuletzt genutzten Items,
beim ersten Mal mit dem Item in der Hand.

**Verdienst:** Während das Makro läuft, werden Geldbeträge aus Server-Nachrichten (z. B. `$1,234`, `500 Coins`)
zusammengezählt und mit Betrag pro Stunde angezeigt. Erkennt die Mod die Verkaufsnachricht deines Servers nicht,
mit `/sellmacro earnings test` prüfen und notfalls ein eigenes Muster setzen.

Falls der Server dich wegen zu schneller Klicks kickt, die Verzögerung erhöhen. Einstellungen und Presets werden in
`config/sellmacro.json` gespeichert.

## Auto-Kauf im Auktionshaus

| Befehl | Beschreibung |
| --- | --- |
| `/ahbuy gui` | Regeln und Einstellungen in einer GUI (auch über die Sell-Macro-GUI) |
| `/ahbuy add <höchstpreis> <mindestzeit> <name>` | Regel anlegen, z. B. `/ahbuy add 95m 2d star pickaxe` |
| `/ahbuy list` / `remove <nr>` | Regeln anzeigen / löschen |
| `/ahbuy start` / `stop` | Auto-Kauf starten / stoppen (auch Taste K oder Auktionshaus schließen) |
| `/ahbuy test <true\|false>` | Testmodus: nur anzeigen statt kaufen (Standard **an**) |
| `/ahbuy budget <betrag>` | Höchstens so viel pro Lauf ausgeben (`0` = kein Limit) |
| `/ahbuy refresh <50-60000>` | Millisekunden zwischen zwei Aktualisierungen (Standard `5000`, schnellstes `50` = 1 Tick) |

Die Mod öffnet `/ah`, liest bei jedem Angebot aus dem Tooltip `Preis`, `Verkäufer` und `Star-Tool läuft ab in` und kauft
nur, wenn Name, Höchstpreis und Mindest-Restzeit einer Regel passen. Mehrere Regeln sind mehrere Fälle, es reicht,
wenn eine passt. Aktualisiert wird mit dem Knopf unten links im Auktionshaus. Gelesen wird nur die
erste Seite. Preise: `95000000`, `95.000.000` oder `95m`. Zeiten: `2d`, `36h`, `2d12h`, `0` = egal.

## Auto-Werkzeugwechsel

Hat das Item in deiner Hand nur noch 50 Haltbarkeit oder weniger, wechselt die Mod automatisch zum nächsten gleichen
Item in der Hotbar (z. B. von einer Diamant-Spitzhacke zur nächsten). Gibt es keinen Ersatz, kommt eine Warnung im Chat.

| Befehl | Beschreibung |
| --- | --- |
| `/sellmacro toolswap <true\|false>` | An/aus (Standard **an**, auch in der GUI: „Werkzeugwechsel“) |
| `/sellmacro toolswap durability <wert>` | Ab welcher Rest-Haltbarkeit gewechselt wird (Standard `50`) |

## Block-Schutz

Blöcke auf dieser Liste kannst du nicht abbauen, auch nicht im Kreativmodus oder mit gedrückter Maustaste.

| Befehl | Beschreibung |
| --- | --- |
| `/sellmacro blocks add [block]` | Block schützen, ohne Angabe der Block, auf den du schaust |
| `/sellmacro blocks remove [block]` | Block wieder freigeben |
| `/sellmacro blocks list` / `clear` | Geschützte Blöcke anzeigen / alle entfernen |
| `/sellmacro blocks enabled <true\|false>` | Schutz an/aus, die Liste bleibt gespeichert |
| `/sellmacro blocks gui` | Liste in einer GUI bearbeiten (auch Knopf „Block-Schutz ...“ in der Sell-Macro-GUI) |

## Download

Die fertige `sellmacro-<version>.jar` gibt es unter
[Releases](https://github.com/Kyloschmeilo/Sell-Makro/releases).

## Installation

Benötigt [Fabric Loader](https://fabricmc.net/use/) ≥ 0.19.5, [Fabric API](https://modrinth.com/mod/fabric-api)
für 26.2 und Java 25. Die `sellmacro-<version>.jar` in den `mods` Ordner legen. Die Mod läuft nur auf dem
Client, auf dem Server muss nichts installiert werden.

## Selbst bauen

```sh
./gradlew build
```

Die Jar liegt danach in `build/libs/`.
