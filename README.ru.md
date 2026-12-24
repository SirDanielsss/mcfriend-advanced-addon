[English](README.md) | **Русский** | [Français](README.fr.md) | [Português](README.pt.md) | [Deutsch](README.de.md) | [中文](README.zh.md) | [日本語](README.ja.md)

# mcfriend-advanced

> [!IMPORTANT]
> **Этот мод полностью завайбкоден.** Код и большая часть документации написаны ИИ-агентами под руководством человека, с минимальной ручной проверкой. Относитесь к нему соответственно и проверяйте в игре, прежде чем на него полагаться.

[![CI](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/ci.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/codeql.yml?branch=main&style=for-the-badge&logo=github&logoColor=white&label=CodeQL)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/codeql.yml)
[![Version](https://img.shields.io/github/v/tag/Sollarix-Software/mcfriend-advanced?sort=semver&style=for-the-badge&logo=github&logoColor=white&label=Version&color=2b74b8)](https://github.com/Sollarix-Software/mcfriend-advanced/tags)
[![Issues](https://img.shields.io/github/issues/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Issues)](https://github.com/Sollarix-Software/mcfriend-advanced/issues)
[![Stars](https://img.shields.io/github/stars/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Stars&color=E3B341)](https://github.com/Sollarix-Software/mcfriend-advanced/stargazers)

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.20.1%20%7C%201.16.5-52A535?style=for-the-badge&logo=minecraft&logoColor=white)](#цели-сборки)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-E0A575?style=for-the-badge)](#цели-сборки)
[![Telegram](https://img.shields.io/badge/Telegram-%40sollarixsoftware-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/sollarixsoftware)
[![License](https://img.shields.io/badge/License-Non--commercial-8A2BE2?style=for-the-badge)](LICENSE)
[![Modrinth](https://img.shields.io/modrinth/dt/xRYHBcAy?style=for-the-badge&logo=modrinth&logoColor=white&color=00AF5C&label=Modrinth)](https://modrinth.com/project/xRYHBcAy)
[![CurseForge](https://img.shields.io/badge/CurseForge-mcfriend--advanced-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/mcfriend-advanced)

**mcfriend-advanced** — развитие мода **«Боря»** (mcfriend) для Minecraft от команды
[Sollarix Software](https://github.com/Sollarix-Software). Один общий код мода и обёртки
под Fabric, Forge и NeoForge для 1.21.1, а также ветки для 1.20.1 и 1.16.5.

Проект некоммерческий: по условию автора мод не монетизируется.

## Откуда проект

- Оригинальный мод «Боря» создал **DoNila** (канал мода — [t.me/mcfriend_borya](https://t.me/mcfriend_borya)).
- Порт на общий код и лоадеры — [norwenkenji/mcfriend](https://github.com/norwenkenji/mcfriend).
- Улучшения QoL, баз и интерфейса — [Kenshelent/mcfriend](https://github.com/Kenshelent/mcfriend).
- mcfriend-advanced продолжает эту линию: история, авторство и все кредиты сохранены.

## Что уже есть сверх порта norwenkenji

Эти изменения пришли из форка Kenshelent:

- **Встроенный `borya-glow`:** пассивный локатор-указатель, активный поиск с подсветкой Бори
  и экран настроек прямо в моде, отдельный аддон не нужен.
- **Умная система баз (Дом / Времянка / Старые дома):**
  - Боря сам распознаёт открытую **времянку** (верстак + сундук/бочка/кровать), закрывает её
    при сносе и отличает походный лагерь от переезда.
  - Архив **старых домов**: автодетектор не тянет Борю в заброшенную базу, а при обживании
    нового дома со стенами Боря сам спрашивает о переезде.
  - Базу можно назначить вручную: `R` → **Дом… → «Это наш дом»** (нужен хотя бы верстак;
    без стен ворчит, но принимает). Зона подстраивается под сундуки, бочки и кровати.
  - Поддержка **бочек** для складывания лута.
  - **`F9`** — 3D-показ зон: зелёный — дом, оранжевый — времянка, красный — старый дом.
- **Единое круговое меню на `R`:** 3D-моделька Бори в центре (клик открывает окно `H`),
  кнопка **«Навыки»** со счётчиком `(+N)`, пункты по папкам **«Действие…»**
  (внутри **«Отслеживание…»**), **«Поручения…»**, **«Дом…»**. Убран зависавший вопрос
  *«Отдай / Пусть лежит»* про дрова.
- **Оживление Бори в выживании:** ПКМ по лежащему Боре или `R` → **«Воскресить»** —
  снимает у игрока 1 сердце и поднимает Борю с 2 сердцами и 20% сытости.
- **Меньше спама о навыках:** вместо постоянной надписи Боря сам говорит о новом очке
  и редко (раз в 6–10 минут) напоминает, если оно не потрачено.
- **Фикс превью `H`:** нет тряски модели и головы (в том числе с `EntityCulling`),
  исправлен синий канал цвета неба.

## Языки

Интерфейс и реплики Бори выбираются по языку игрока: русский (`ru_*`) получает русский, английский
(`en_us`, `en_gb` и другие `en_*`) — английский. Под другие языки код готов: перевод ищется по коду языка
(`fr_fr` → `fr`, `pt_br` → `pt`…), а чего в нём нет, показывается по-английски, затем по-русски.
На сервере и в игре по сети язык у каждого игрока свой: один и тот же Боря говорит каждому игроку на его языке.
Подробности и как добавлять тексты — в [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md#5-тексты-и-перевод). Английский перевод
сделал **Serj-Kir** в [mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake).
Английский есть на всех сборках: 1.21.1, 1.20.1 и 1.16.5.

## Как устроен репозиторий

**Один общий код мода, много обёрток под лоадеры.** Логика Бори (сознание, память, навыки,
стройка, окно, камера) живёт в `common/` и не знает, на каком лоадере её запустили.
Лоадер знает только тонкий слой в `loaders/`, который реализует шесть интерфейсов платформы.

Правило одной строки: **в `common/` нет ни `net.fabricmc`, ни `net.minecraftforge`,
ни `net.neoforged`**. Это проверяет задача `checkCommonPurity` в каждой сборке:
нарушение валит сборку.

### Цели сборки

| Цель | MC | Лоадер | Папка | Java |
|---|---|---|---|---|
| `common` | 1.21.1 | — (нейтральный код) | `common/` | 21 |
| Fabric 1.21.1 | 1.21.1 | Fabric Loader 0.16.14, API 0.116.15 | `loaders/fabric-1.21.1/` | 21 |
| Forge 1.21.1 | 1.21.1 | Forge 52.1.20 | `loaders/forge-1.21.1/` | 21 |
| NeoForge 1.21.1 | 1.21.1 | NeoForge 21.1.209 | `loaders/neoforge-1.21.1/` | 21 |
| Forge 1.20.1 | 1.20.1 | Forge 47.4.28 | `versions/forge-1.20.1/forge/` | 17 |
| NeoForge 1.20.1 | 1.20.1 | NeoForge 47.1.106 | `versions/forge-1.20.1/forge/` (`-Ploader=neoforge`) | 17 |
| Fabric 1.16.5 | 1.16.5 | Fabric Loader 0.16.9, API 0.42.0+1.16 | `versions/1.16.5/fabric/` | 21 |
| Forge 1.16.5 | 1.16.5 | Forge 36.2.39 | `versions/1.16.5/forge/` | 8 |

У 1.20.1 **своя копия** общего кода (`versions/forge-1.20.1/common/`): API 1.20.1 и 1.21.1
расходятся слишком сильно для одной папки. Расхождение описано
в [`versions/forge-1.20.1/DELTA.md`](versions/forge-1.20.1/DELTA.md).

У 1.16.5 тоже своя копия (`versions/1.16.5/common/`) на два лоадера: Fabric собирается
`gradlew build` на JDK 21, Forge — конвейером `versions/1.16.5/build.ps1` (транспайл в Java 8,
ремап yarn→MCP, `reobfJar`). Подробности — [`versions/1.16.5/DELTA.md`](versions/1.16.5/DELTA.md).

Реплики (`lines/`, переводы `lines_<код>/`) и переводы (`lang/`) у всех версий общие и лежат только в корневом
`common/src/main/resources`: сборки 1.20.1 и 1.16.5 подтягивают их сами. Если версии нужен свой
вариант файла, он кладётся по тому же пути в `versions/*/common/src/main/resources` и перекрывает общий.

### Структура

```
common/                        общий код мода для 1.21.1
  src/main/java/net/donila/friend/
    platform/                  SPI: Platform, Registry, Network, Events, Client, ClientOnly
    entity/ mind/ skills/ task/ home/ place/ talk/ diary/ ...
    client/                    окно, камера, спрайты, миксины клиента
  src/main/resources/          ассеты, mcfriend.mixins.json, mcfriend.client.mixins.json

loaders/
  fabric-1.21.1/               вход, твики, сеть, события, реестр
  forge-1.21.1/                официальные имена Mojang, без reobf
  neoforge-1.21.1/             миксины объявляются в neoforge.mods.toml

versions/
  forge-1.20.1/                common/ + forge/ + probe/ (поиск несовместимостей с API 1.20.1)
  1.16.5/                      common/ + fabric/ + forge/

docs/                          архитектура, вклад, ревью, разрешение автора
tools/                         build-all.ps1, review.ps1
.github/                       CODEOWNERS, шаблон PR, CI
```

## Сборка

Нужен JDK 21 (для 1.20.1 Gradle сам подтянет 17 через toolchain).

Linux / macOS:

```bash
cd loaders/fabric-1.21.1
./gradlew build
```

Windows (PowerShell):

```powershell
$env:JAVA_HOME = '<путь>\jdk-21'
cd loaders/neoforge-1.21.1
cmd /c "gradlew.bat build --console=plain"
```

Собрать четыре Gradle-цели по умолчанию сразу и получить таблицу с jar-ами и SHA-256:
`.\tools\build-all.ps1`. NeoForge 1.20.1 и Fabric 1.16.5 тоже собираются Gradle, но не входят
в набор целей по умолчанию; Forge 1.16.5 собирается отдельно:
`.\versions\1.16.5\build.ps1 -Targets forge`.

Запуск в игре (dev):

```powershell
cd loaders/fabric-1.21.1 ;  cmd /c "gradlew.bat runClient"
cd loaders/forge-1.21.1 ;   cmd /c "gradlew.bat runClient"
cd loaders/neoforge-1.21.1; cmd /c "gradlew.bat runClient"
cd versions/forge-1.20.1/forge; cmd /c "gradlew.bat runServer"
```

Не собирайте проект, пока открыт `runClient`: `build` чистит `build/classes`, и живой
клиент падает с `NoClassDefFoundError`. Это самая частая ложная «поломка» здесь.

Готовые файлы, контрольные суммы и матрица проверок — [`docs/RELEASES.md`](docs/RELEASES.md).

## Как участвовать

`main` защищена. Порядок один для всех:

1. Ветка от `main`: `feature/<что>`, `port/<loader>-<mc>`, `fix/<что>`.
2. Атомарные коммиты: одна причина — один коммит.
3. Pull request по шаблону, CI собирает цели.
4. Ревью мейнтейнеров Sollarix Software, без явного «одобрено» слияния нет.
5. Слияние squash-ом, ветка удаляется.

Подробно — [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md) и [`docs/REVIEW.md`](docs/REVIEW.md).
Порт на новый лоадер или версию живёт в `loaders/` или `versions/`, общий код при этом
не трогается без необходимости.

Баги и предложения — в [Issues](https://github.com/Sollarix-Software/mcfriend-advanced/issues).
Как выпускать релиз и сопровождать репозиторий — [`docs/MAINTAINING.md`](docs/MAINTAINING.md).

## Авторы и лицензия

Автор мода — **DoNila** (`net.donila.friend`); `LICENSE` в корне фиксирует его права.

Публичным заявлением автор **разрешил сообществу дописывать и портировать мод** —
«делайте что хотите с борей» — с единственным условием: **не монетизировать**.
Основание, цитаты и границы — [`docs/AUTHOR_PERMISSION.md`](docs/AUTHOR_PERMISSION.md),
скриншот — [`docs/author-permission.png`](docs/author-permission.png).

Поэтому здесь не будет платного доступа к сборкам, продажи мода и рекламы внутри сборок.

Порт и общий код — norwenkenji и участники; улучшения QoL — Kenshelent;
дальнейшее развитие — [Sollarix Software](https://github.com/Sollarix-Software).
Вклад каждого участника сохраняется в истории git.
