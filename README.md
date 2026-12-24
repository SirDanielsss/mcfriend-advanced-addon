**English** | [Русский](README.ru.md) | [Français](README.fr.md) | [Português](README.pt.md) | [Deutsch](README.de.md) | [中文](README.zh.md) | [日本語](README.ja.md)

# mcfriend-advanced

> [!IMPORTANT]
> **This mod is fully vibe-coded.** The code and most of the documentation were written by AI coding agents under human direction, with minimal manual review. Treat it accordingly and test in game before relying on it.

[![CI](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/ci.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/codeql.yml?branch=main&style=for-the-badge&logo=github&logoColor=white&label=CodeQL)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/codeql.yml)
[![Version](https://img.shields.io/github/v/tag/Sollarix-Software/mcfriend-advanced?sort=semver&style=for-the-badge&logo=github&logoColor=white&label=Version&color=2b74b8)](https://github.com/Sollarix-Software/mcfriend-advanced/tags)
[![Issues](https://img.shields.io/github/issues/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Issues)](https://github.com/Sollarix-Software/mcfriend-advanced/issues)
[![Stars](https://img.shields.io/github/stars/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Stars&color=E3B341)](https://github.com/Sollarix-Software/mcfriend-advanced/stargazers)

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.20.1%20%7C%201.16.5-52A535?style=for-the-badge&logo=minecraft&logoColor=white)](#build-targets)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-E0A575?style=for-the-badge)](#build-targets)
[![Telegram](https://img.shields.io/badge/Telegram-%40sollarixsoftware-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/sollarixsoftware)
[![License](https://img.shields.io/badge/License-Non--commercial-8A2BE2?style=for-the-badge)](LICENSE)
[![Modrinth](https://img.shields.io/modrinth/dt/xRYHBcAy?style=for-the-badge&logo=modrinth&logoColor=white&color=00AF5C&label=Modrinth)](https://modrinth.com/project/xRYHBcAy)
[![CurseForge](https://img.shields.io/badge/CurseForge-mcfriend--advanced-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/mcfriend-advanced)

**mcfriend-advanced** is a continuation of the **“Borya”** (mcfriend) mod for Minecraft by the
[Sollarix Software](https://github.com/Sollarix-Software) team. One shared mod codebase with thin wrappers
for Fabric, Forge and NeoForge on 1.21.1, plus branches for 1.20.1 and 1.16.5.

The project is non-commercial: by the author's condition, the mod is not monetized.

## Where the project comes from

- The original “Borya” mod was created by **DoNila** (the mod's channel is [t.me/mcfriend_borya](https://t.me/mcfriend_borya)).
- The port to a shared codebase and multiple loaders is [norwenkenji/mcfriend](https://github.com/norwenkenji/mcfriend).
- QoL, base and interface improvements are in [Kenshelent/mcfriend](https://github.com/Kenshelent/mcfriend).
- mcfriend-advanced continues this line: history, authorship and all credits are preserved.

## What it has on top of norwenkenji's port

These changes came from the Kenshelent fork:

- **Built-in `borya-glow`:** a passive locator pointer, an active search that highlights Borya,
  and a settings screen right in the mod, no separate addon needed.
- **Smart base system (Home / Temporary place / Old homes):**
  - Borya recognizes an open **temporary place** on his own (crafting table + chest/barrel/bed), closes it
    when it is torn down, and tells a camp from a move.
  - An archive of **old homes**: the auto-detector does not drag Borya back to an abandoned base, and when
    a new home with walls is settled in, Borya asks about moving on his own.
  - You can assign a base by hand: `R` → **Home… → “This is our home”** (at least a crafting table is
    required; without walls he grumbles but accepts). The zone adapts to chests, barrels and beds.
  - Support for **barrels** for storing loot.
  - **`F9`** — 3D display of the zones: green is home, orange is a temporary place, red is an old home.
- **A single radial menu on `R`:** a 3D model of Borya in the center (a click opens the `H` window),
  a **“Skills”** button with a `(+N)` counter, items grouped into folders **“Actions…”**
  (with **“Tracking…”** inside), **“Tasks…”**, **“Home…”**. The hanging question
  *“Give it / Let it lie”* about firewood is gone.
- **Reviving Borya in survival:** right-click the fallen Borya or `R` → **“Revive”** —
  takes 1 heart from the player and raises Borya with 2 hearts and 20% saturation.
- **Less skill spam:** instead of a permanent label, Borya himself mentions a new point
  and rarely (once every 6–10 minutes) reminds you if it is unspent.
- **`H` preview fix:** no shaking of the model and head (including with `EntityCulling`),
  the blue channel of the sky color is fixed.

## Languages

The interface and Borya's lines follow the player's language: Russian (`ru_*`) gets Russian, English
(`en_us`, `en_gb` and other `en_*`) gets English. The code is ready for other languages: a translation is looked up by the language code
(`fr_fr` → `fr`, `pt_br` → `pt`…), and whatever it lacks is shown in English, then in Russian.
On a server and in network play every player has their own language: the same Borya talks to each player in their own language.
Details and how to add texts are in [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md#5-тексты-и-перевод) (in Russian).
The English translation was made by **Serj-Kir** in [mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake).
English is available on all builds: 1.21.1, 1.20.1 and 1.16.5.

## How the repository is organized

**One shared mod codebase, many loader wrappers.** Borya's logic (mind, memory, skills,
building, window, camera) lives in `common/` and does not know which loader it was launched on.
Only a thin layer in `loaders/` knows the loader; it implements six platform interfaces.

The one-line rule: **`common/` contains no `net.fabricmc`, no `net.minecraftforge`
and no `net.neoforged`**. This is checked by the `checkCommonPurity` task in every build:
a violation fails the build.

### Build targets

| Target | MC | Loader | Folder | Java |
|---|---|---|---|---|
| `common` | 1.21.1 | — (neutral code) | `common/` | 21 |
| Fabric 1.21.1 | 1.21.1 | Fabric Loader 0.16.14, API 0.116.15 | `loaders/fabric-1.21.1/` | 21 |
| Forge 1.21.1 | 1.21.1 | Forge 52.1.20 | `loaders/forge-1.21.1/` | 21 |
| NeoForge 1.21.1 | 1.21.1 | NeoForge 21.1.209 | `loaders/neoforge-1.21.1/` | 21 |
| Forge 1.20.1 | 1.20.1 | Forge 47.4.28 | `versions/forge-1.20.1/forge/` | 17 |
| NeoForge 1.20.1 | 1.20.1 | NeoForge 47.1.106 | `versions/forge-1.20.1/forge/` (`-Ploader=neoforge`) | 17 |
| Fabric 1.16.5 | 1.16.5 | Fabric Loader 0.16.9, API 0.42.0+1.16 | `versions/1.16.5/fabric/` | 21 |
| Forge 1.16.5 | 1.16.5 | Forge 36.2.39 | `versions/1.16.5/forge/` | 8 |

1.20.1 has **its own copy** of the shared code (`versions/forge-1.20.1/common/`): the 1.20.1 and 1.21.1 APIs
differ too much for one folder. The differences are described
in [`versions/forge-1.20.1/DELTA.md`](versions/forge-1.20.1/DELTA.md).

1.16.5 also has its own copy (`versions/1.16.5/common/`) for two loaders: Fabric is built with
`gradlew build` on JDK 21, Forge with the `versions/1.16.5/build.ps1` pipeline (transpile to Java 8,
yarn→MCP remap, `reobfJar`). Details are in [`versions/1.16.5/DELTA.md`](versions/1.16.5/DELTA.md).

The lines (`lines/`, translations `lines_<code>/`) and translations (`lang/`) are shared by all versions and live only in the root
`common/src/main/resources`: the 1.20.1 and 1.16.5 builds pick them up on their own. If a version needs its own
variant of a file, it is placed at the same path in `versions/*/common/src/main/resources` and overrides the shared one.

### Structure

```
common/                        shared mod code for 1.21.1
  src/main/java/net/donila/friend/
    platform/                  SPI: Platform, Registry, Network, Events, Client, ClientOnly
    entity/ mind/ skills/ task/ home/ place/ talk/ diary/ ...
    client/                    window, camera, sprites, client mixins
  src/main/resources/          assets, mcfriend.mixins.json, mcfriend.client.mixins.json

loaders/
  fabric-1.21.1/               entry point, tweaks, network, events, registry
  forge-1.21.1/                official Mojang names, no reobf
  neoforge-1.21.1/             mixins are declared in neoforge.mods.toml

versions/
  forge-1.20.1/                common/ + forge/ + probe/ (looking for incompatibilities with the 1.20.1 API)
  1.16.5/                      common/ + fabric/ + forge/

docs/                          architecture, contributing, review, the author's permission
tools/                         build-all.ps1, review.ps1
.github/                       CODEOWNERS, PR template, CI
```

## Building

You need JDK 21 (for 1.20.1 Gradle fetches 17 itself via a toolchain).

Linux / macOS:

```bash
cd loaders/fabric-1.21.1
./gradlew build
```

Windows (PowerShell):

```powershell
$env:JAVA_HOME = '<path>\jdk-21'
cd loaders/neoforge-1.21.1
cmd /c "gradlew.bat build --console=plain"
```

To build the four default Gradle targets at once and get a table of jars and SHA-256 sums:
`.\tools\build-all.ps1`. NeoForge 1.20.1 and Fabric 1.16.5 are also Gradle targets, but are not
included in the script's default list; Forge 1.16.5 is built separately by
`.\versions\1.16.5\build.ps1 -Targets forge`.

Running in game (dev):

```powershell
cd loaders/fabric-1.21.1 ;  cmd /c "gradlew.bat runClient"
cd loaders/forge-1.21.1 ;   cmd /c "gradlew.bat runClient"
cd loaders/neoforge-1.21.1; cmd /c "gradlew.bat runClient"
cd versions/forge-1.20.1/forge; cmd /c "gradlew.bat runServer"
```

Do not build the project while `runClient` is open: `build` cleans `build/classes`, and the running
client crashes with `NoClassDefFoundError`. This is the most common false “breakage” here.

Ready-made files, checksums and the test matrix are in [`docs/RELEASES.md`](docs/RELEASES.md).

## Contributing

`main` is protected. The process is the same for everyone:

1. A branch from `main`: `feature/<what>`, `port/<loader>-<mc>`, `fix/<what>`.
2. Atomic commits: one reason, one commit.
3. A pull request from the template; CI builds the targets.
4. Review by Sollarix Software maintainers; without an explicit “approved” there is no merge.
5. Squash merge, the branch is deleted.

Details are in [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md) and [`docs/REVIEW.md`](docs/REVIEW.md).
A port to a new loader or version lives in `loaders/` or `versions/`, and the shared code
is not touched without need.

Bugs and suggestions go to [Issues](https://github.com/Sollarix-Software/mcfriend-advanced/issues).
How to cut a release and maintain the repository — [`docs/MAINTAINING.md`](docs/MAINTAINING.md).

## Authors and license

The author of the mod is **DoNila** (`net.donila.friend`); `LICENSE` in the root records his rights.

In a public statement the author **allowed the community to extend and port the mod** —
“do whatever you want with Borya” — on the single condition: **do not monetize it**.
The basis, quotes and limits are in [`docs/AUTHOR_PERMISSION.md`](docs/AUTHOR_PERMISSION.md),
the screenshot is [`docs/author-permission.png`](docs/author-permission.png).

That is why there will be no paid access to builds, no selling of the mod and no ads inside the builds.

The port and shared code are by norwenkenji and contributors; QoL improvements by Kenshelent;
further development by [Sollarix Software](https://github.com/Sollarix-Software).
Every contributor's work is preserved in the git history.
