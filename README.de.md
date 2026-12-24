[English](README.md) | [Русский](README.ru.md) | [Français](README.fr.md) | [Português](README.pt.md) | **Deutsch** | [中文](README.zh.md) | [日本語](README.ja.md)

# mcfriend-advanced

[![CI](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/ci.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/codeql.yml?branch=main&style=for-the-badge&logo=github&logoColor=white&label=CodeQL)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/codeql.yml)
[![Version](https://img.shields.io/github/v/tag/Sollarix-Software/mcfriend-advanced?sort=semver&style=for-the-badge&logo=github&logoColor=white&label=Version&color=2b74b8)](https://github.com/Sollarix-Software/mcfriend-advanced/tags)
[![Issues](https://img.shields.io/github/issues/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Issues)](https://github.com/Sollarix-Software/mcfriend-advanced/issues)
[![Stars](https://img.shields.io/github/stars/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Stars&color=E3B341)](https://github.com/Sollarix-Software/mcfriend-advanced/stargazers)

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.20.1%20%7C%201.16.5-52A535?style=for-the-badge&logo=minecraft&logoColor=white)](#build-ziele)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-E0A575?style=for-the-badge)](#build-ziele)
[![Telegram](https://img.shields.io/badge/Telegram-%40sollarixsoftware-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/sollarixsoftware)
[![License](https://img.shields.io/badge/License-Non--commercial-8A2BE2?style=for-the-badge)](LICENSE)
[![Modrinth](https://img.shields.io/modrinth/dt/xRYHBcAy?style=for-the-badge&logo=modrinth&logoColor=white&color=00AF5C&label=Modrinth)](https://modrinth.com/project/xRYHBcAy)
[![CurseForge](https://img.shields.io/badge/CurseForge-mcfriend--advanced-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/mcfriend-advanced)
**mcfriend-advanced** ist die Weiterentwicklung der Mod **„Borya“** (mcfriend) für Minecraft vom Team
[Sollarix Software](https://github.com/Sollarix-Software). Ein gemeinsamer Mod-Code und dünne Hüllen
für Fabric, Forge und NeoForge in 1.21.1 sowie Zweige für 1.20.1 und 1.16.5.

Das Projekt ist nicht kommerziell: Auf Wunsch des Autors wird die Mod nicht monetarisiert.

## Woher das Projekt kommt

- Die ursprüngliche Mod „Borya“ stammt von **DoNila** (der Kanal der Mod ist [t.me/mcfriend_borya](https://t.me/mcfriend_borya)).
- Die Portierung auf gemeinsamen Code und mehrere Loader ist [norwenkenji/mcfriend](https://github.com/norwenkenji/mcfriend).
- Verbesserungen bei Komfort, Basen und Oberfläche stehen in [Kenshelent/mcfriend](https://github.com/Kenshelent/mcfriend).
- mcfriend-advanced setzt diese Linie fort: Verlauf, Urheberschaft und alle Danksagungen bleiben erhalten.

## Was es zusätzlich zu norwenkenjis Portierung gibt

Diese Änderungen stammen aus dem Fork von Kenshelent:

- **Eingebautes `borya-glow`:** ein passiver Ortungszeiger, eine aktive Suche, die Borya hervorhebt,
  und ein Einstellungsbildschirm direkt in der Mod, ein separates Addon ist nicht nötig.
- **Intelligentes Basissystem (Haus / Provisorium / Alte Häuser):**
  - Borya erkennt ein offenes **Provisorium** (Werkbank + Truhe/Fass/Bett) selbstständig, schließt es ab,
    wenn es abgerissen wird, und unterscheidet ein Feldlager von einem Umzug.
  - Ein Archiv **alter Häuser**: Der Auto-Detektor zieht Borya nicht zu einer verlassenen Basis zurück, und wenn
    ein neues Haus mit Wänden bezogen wird, fragt Borya von sich aus nach dem Umzug.
  - Eine Basis lässt sich von Hand festlegen: `R` → **Haus… → „Das ist unser Haus“** (mindestens eine
    Werkbank ist nötig; ohne Wände brummt er, nimmt es aber an). Die Zone passt sich Truhen, Fässern und Betten an.
  - Unterstützung für **Fässer** zum Einlagern von Beute.
  - **`F9`** — 3D-Anzeige der Zonen: Grün ist das Haus, Orange das Provisorium, Rot ein altes Haus.
- **Ein einziges Radialmenü auf `R`:** ein 3D-Modell von Borya in der Mitte (ein Klick öffnet das `H`-Fenster),
  eine Schaltfläche **„Fähigkeiten“** mit Zähler `(+N)`, Einträge in Ordnern **„Aktionen…“**
  (darin **„Verfolgung…“**), **„Aufgaben…“**, **„Haus…“**. Die hängen gebliebene Frage
  *„Gib her / Lass liegen“* zum Brennholz wurde entfernt.
- **Borya im Überlebensmodus wiederbeleben:** Rechtsklick auf den am Boden liegenden Borya oder `R` → **„Wiederbeleben“** —
  zieht dem Spieler 1 Herz ab und stellt Borya mit 2 Herzen und 20 % Sättigung wieder auf.
- **Weniger Spam zu Fähigkeiten:** Statt einer Dauereinblendung erwähnt Borya einen neuen Punkt selbst
  und erinnert nur selten (alle 6–10 Minuten) daran, falls er nicht ausgegeben wurde.
- **Fix der `H`-Vorschau:** kein Zittern von Modell und Kopf (auch mit `EntityCulling`),
  der Blaukanal der Himmelsfarbe ist korrigiert.

## Sprachen

Oberfläche und Borya-Dialoge richten sich nach der Sprache des Spielers: Russisch (`ru_*`) bekommt Russisch, Englisch
(`en_us`, `en_gb` und andere `en_*`) bekommt Englisch. Der Code ist für weitere Sprachen vorbereitet: Eine Übersetzung wird über den Sprachcode gesucht
(`fr_fr` → `fr`, `pt_br` → `pt` …), und was ihr fehlt, wird auf Englisch angezeigt, danach auf Russisch.
Auf einem Server und im Netzwerkspiel hat jeder Spieler seine eigene Sprache: Derselbe Borya spricht mit jedem Spieler in dessen Sprache.
Einzelheiten und wie man Texte hinzufügt, stehen in [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md#5-тексты-и-перевод) (auf Russisch).
Die englische Übersetzung stammt von **Serj-Kir** aus [mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake).
Englisch gibt es in allen Builds: 1.21.1, 1.20.1 und 1.16.5.

## Aufbau des Repositorys

**Ein gemeinsamer Mod-Code, viele Loader-Hüllen.** Boryas Logik (Bewusstsein, Gedächtnis, Fähigkeiten,
Bauen, Fenster, Kamera) lebt in `common/` und weiß nicht, auf welchem Loader sie gestartet wurde.
Nur eine dünne Schicht in `loaders/` kennt den Loader; sie implementiert sechs Plattform-Schnittstellen.

Die Ein-Zeilen-Regel: **In `common/` gibt es weder `net.fabricmc` noch `net.minecraftforge`
noch `net.neoforged`**. Das prüft die Aufgabe `checkCommonPurity` in jedem Build:
Ein Verstoß lässt den Build scheitern.

### Build-Ziele

| Ziel | MC | Loader | Ordner | Java |
|---|---|---|---|---|
| `common` | 1.21.1 | — (neutraler Code) | `common/` | 21 |
| Fabric 1.21.1 | 1.21.1 | Fabric Loader 0.16.14, API 0.116.15 | `loaders/fabric-1.21.1/` | 21 |
| Forge 1.21.1 | 1.21.1 | Forge 52.1.20 | `loaders/forge-1.21.1/` | 21 |
| NeoForge 1.21.1 | 1.21.1 | NeoForge 21.1.209 | `loaders/neoforge-1.21.1/` | 21 |
| Forge 1.20.1 | 1.20.1 | Forge 47.4.28 | `versions/forge-1.20.1/forge/` | 17 |
| NeoForge 1.20.1 | 1.20.1 | NeoForge 47.1.106 | `versions/forge-1.20.1/forge/` (`-Ploader=neoforge`) | 17 |
| Fabric 1.16.5 | 1.16.5 | Fabric Loader 0.16.9, API 0.42.0+1.16 | `versions/1.16.5/fabric/` | 21 |
| Forge 1.16.5 | 1.16.5 | Forge 36.2.39 | `versions/1.16.5/forge/` | 8 |

1.20.1 hat eine **eigene Kopie** des gemeinsamen Codes (`versions/forge-1.20.1/common/`): Die APIs von 1.20.1 und 1.21.1
weichen für einen einzigen Ordner zu stark voneinander ab. Die Unterschiede sind
in [`versions/forge-1.20.1/DELTA.md`](versions/forge-1.20.1/DELTA.md) beschrieben.

1.16.5 hat ebenfalls eine eigene Kopie (`versions/1.16.5/common/`) für zwei Loader: Fabric wird mit
`gradlew build` unter JDK 21 gebaut, Forge mit der Pipeline `versions/1.16.5/build.ps1` (Transpilierung nach Java 8,
yarn→MCP-Remapping, `reobfJar`). Einzelheiten stehen in [`versions/1.16.5/DELTA.md`](versions/1.16.5/DELTA.md).

Die Dialogzeilen (`lines/`, Übersetzungen `lines_<Code>/`) und Übersetzungen (`lang/`) gelten für alle Versionen und liegen nur im Wurzelordner
`common/src/main/resources`: Die Builds für 1.20.1 und 1.16.5 holen sie sich selbst. Braucht eine Version eine eigene
Variante einer Datei, wird sie unter demselben Pfad in `versions/*/common/src/main/resources` abgelegt und überlagert die gemeinsame.

### Struktur

```
common/                        gemeinsamer Mod-Code für 1.21.1
  src/main/java/net/donila/friend/
    platform/                  SPI: Platform, Registry, Network, Events, Client, ClientOnly
    entity/ mind/ skills/ task/ home/ place/ talk/ diary/ ...
    client/                    Fenster, Kamera, Sprites, Client-Mixins
  src/main/resources/          Assets, mcfriend.mixins.json, mcfriend.client.mixins.json

loaders/
  fabric-1.21.1/               Einstieg, Tweaks, Netzwerk, Ereignisse, Registry
  forge-1.21.1/                offizielle Mojang-Namen, ohne reobf
  neoforge-1.21.1/             Mixins werden in neoforge.mods.toml deklariert

versions/
  forge-1.20.1/                common/ + forge/ + probe/ (Suche nach Inkompatibilitäten mit der 1.20.1-API)
  1.16.5/                      common/ + fabric/ + forge/

docs/                          Architektur, Mitwirken, Review, Erlaubnis des Autors
tools/                         build-all.ps1, review.ps1
.github/                       CODEOWNERS, PR-Vorlage, CI
```

## Bauen

Es wird JDK 21 benötigt (für 1.20.1 lädt Gradle per Toolchain selbst 17 nach).

Linux / macOS:

```bash
cd loaders/fabric-1.21.1
./gradlew build
```

Windows (PowerShell):

```powershell
$env:JAVA_HOME = '<Pfad>\jdk-21'
cd loaders/neoforge-1.21.1
cmd /c "gradlew.bat build --console=plain"
```

Die vier Standard-Gradle-Ziele auf einmal bauen und eine Tabelle mit den JARs und
SHA-256-Summen erhalten: `.\tools\build-all.ps1`. NeoForge 1.20.1 und Fabric 1.16.5 sind
ebenfalls Gradle-Ziele, stehen aber nicht in der Standardliste; Forge 1.16.5 wird separat
mit `.\versions\1.16.5\build.ps1 -Targets forge` gebaut.

Start im Spiel (Dev):

```powershell
cd loaders/fabric-1.21.1 ;  cmd /c "gradlew.bat runClient"
cd loaders/forge-1.21.1 ;   cmd /c "gradlew.bat runClient"
cd loaders/neoforge-1.21.1; cmd /c "gradlew.bat runClient"
cd versions/forge-1.20.1/forge; cmd /c "gradlew.bat runServer"
```

Bauen Sie das Projekt nicht, solange `runClient` läuft: `build` räumt `build/classes` auf, und der laufende
Client stürzt mit `NoClassDefFoundError` ab. Das ist die häufigste scheinbare „Panne“ hier.

Fertige Dateien, Prüfsummen und die Prüfmatrix stehen in [`docs/RELEASES.md`](docs/RELEASES.md).

## Mitmachen

`main` ist geschützt. Der Ablauf ist für alle derselbe:

1. Ein Zweig von `main`: `feature/<was>`, `port/<Loader>-<mc>`, `fix/<was>`.
2. Atomare Commits: ein Grund, ein Commit.
3. Ein Pull Request nach Vorlage; die CI baut die Ziele.
4. Review durch die Maintainer von Sollarix Software; ohne ein ausdrückliches „Freigegeben“ gibt es keinen Merge.
5. Squash-Merge, der Zweig wird gelöscht.

Einzelheiten stehen in [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md) und [`docs/REVIEW.md`](docs/REVIEW.md).
Eine Portierung auf einen neuen Loader oder eine neue Version liegt in `loaders/` oder `versions/`, und der gemeinsame Code
wird nicht ohne Not angefasst.

Fehler und Vorschläge gehören in die [Issues](https://github.com/Sollarix-Software/mcfriend-advanced/issues).
Wie man ein Release veröffentlicht und das Repository pflegt — [`docs/MAINTAINING.md`](docs/MAINTAINING.md).

## Autoren und Lizenz

Der Autor der Mod ist **DoNila** (`net.donila.friend`); die `LICENSE` im Wurzelordner hält seine Rechte fest.

In einer öffentlichen Erklärung hat der Autor **der Community erlaubt, die Mod zu erweitern und zu portieren** —
„macht mit Borya, was ihr wollt“ — unter der einzigen Bedingung: **nicht monetarisieren**.
Grundlage, Zitate und Grenzen stehen in [`docs/AUTHOR_PERMISSION.md`](docs/AUTHOR_PERMISSION.md),
der Screenshot in [`docs/author-permission.png`](docs/author-permission.png).

Deshalb wird es hier keinen kostenpflichtigen Zugang zu Builds, keinen Verkauf der Mod und keine Werbung in den Builds geben.

Portierung und gemeinsamer Code stammen von norwenkenji und Mitwirkenden; die Komfortverbesserungen von Kenshelent;
die weitere Entwicklung von [Sollarix Software](https://github.com/Sollarix-Software).
Der Beitrag jedes Mitwirkenden bleibt im Git-Verlauf erhalten.
