[English](README.md) | [Русский](README.ru.md) | [Français](README.fr.md) | [Português](README.pt.md) | [Deutsch](README.de.md) | **中文** | [日本語](README.ja.md)

# mcfriend-advanced

[![CI](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/ci.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/codeql.yml?branch=main&style=for-the-badge&logo=github&logoColor=white&label=CodeQL)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/codeql.yml)
[![Version](https://img.shields.io/github/v/tag/Sollarix-Software/mcfriend-advanced?sort=semver&style=for-the-badge&logo=github&logoColor=white&label=Version&color=2b74b8)](https://github.com/Sollarix-Software/mcfriend-advanced/tags)
[![Issues](https://img.shields.io/github/issues/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Issues)](https://github.com/Sollarix-Software/mcfriend-advanced/issues)
[![Stars](https://img.shields.io/github/stars/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Stars&color=E3B341)](https://github.com/Sollarix-Software/mcfriend-advanced/stargazers)

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.20.1%20%7C%201.16.5-52A535?style=for-the-badge&logo=minecraft&logoColor=white)](#构建目标)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-E0A575?style=for-the-badge)](#构建目标)
[![Telegram](https://img.shields.io/badge/Telegram-%40sollarixsoftware-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/sollarixsoftware)
[![License](https://img.shields.io/badge/License-Non--commercial-8A2BE2?style=for-the-badge)](LICENSE)
[![Modrinth](https://img.shields.io/modrinth/dt/xRYHBcAy?style=for-the-badge&logo=modrinth&logoColor=white&color=00AF5C&label=Modrinth)](https://modrinth.com/project/xRYHBcAy)
[![CurseForge](https://img.shields.io/badge/CurseForge-mcfriend--advanced-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/mcfriend-advanced)
**mcfriend-advanced** 是 [Sollarix Software](https://github.com/Sollarix-Software) 团队对 Minecraft 模组 **“Borya”**（mcfriend）的延续开发。
模组只有一份通用代码，外面套着很薄的一层适配，分别面向 1.21.1 上的 Fabric、Forge 和 NeoForge，另有 1.20.1 和 1.16.5 的分支。

本项目是非商业项目：按照原作者的要求，模组不会被用于盈利。

## 项目的由来

- 原版模组 “Borya” 由 **DoNila** 创作（模组频道：[t.me/mcfriend_borya](https://t.me/mcfriend_borya)）。
- 移植为通用代码并支持多个加载器的版本：[norwenkenji/mcfriend](https://github.com/norwenkenji/mcfriend)。
- 便利性、基地和界面方面的改进：[Kenshelent/mcfriend](https://github.com/Kenshelent/mcfriend)。
- mcfriend-advanced 延续这条脉络：历史记录、作者署名和所有致谢均予保留。

## 在 norwenkenji 移植版之上新增的内容

以下改动来自 Kenshelent 的分支：

- **内置 `borya-glow`：**被动定位指针、会高亮显示 Borya 的主动搜索，
  以及直接在模组内的设置界面，无需另装附属模组。
- **智能基地系统（家 / 临时据点 / 旧家）：**
  - Borya 能自己识别开放的**临时据点**（工作台 + 箱子/木桶/床），在据点被拆除时将其关闭，
    并能区分野外营地和搬家。
  - **旧家**存档：自动检测不会把 Borya 拉回已废弃的基地；当玩家在带墙的新房子里安顿下来时，
    Borya 会主动问是否要搬家。
  - 可以手动指定基地：`R` → **家… → “这就是我们的家”**（至少需要一张工作台；
    没有墙他会嘟囔几句，但还是会接受）。区域会根据箱子、木桶和床自动调整。
  - 支持用**木桶**存放战利品。
  - **`F9`** — 区域的 3D 显示：绿色为家，橙色为临时据点，红色为旧家。
- **`R` 键统一的环形菜单：**中央是 Borya 的 3D 模型（点击打开 `H` 窗口），
  带 `(+N)` 计数的 **“技能”** 按钮，按文件夹分组的 **“动作…”**
  （其中含 **“追踪…”**）、**“任务…”**、**“家…”**。关于木头的那个卡住不消失的问题
  *“给我 / 放着吧”* 已被移除。
- **在生存模式中复活 Borya：**右键倒地的 Borya，或按 `R` → **“复活”** ——
  扣除玩家 1 颗心，并让 Borya 带着 2 颗心和 20% 饱食度站起来。
- **减少技能提示刷屏：**不再常驻显示文字，而是由 Borya 自己说出新的技能点，
  若技能点一直没花，则很少（每 6–10 分钟一次）提醒一下。
- **`H` 预览修复：**模型和头部不再抖动（包括配合 `EntityCulling` 时），
  并修正了天空颜色的蓝色通道。

## 语言

界面和 Borya 的台词会根据玩家的语言选择：俄语（`ru_*`）显示俄语，英语
（`en_us`、`en_gb` 及其他 `en_*`）显示英语。代码已为其他语言做好准备：翻译按语言代码查找
（`fr_fr` → `fr`，`pt_br` → `pt`……），缺失的部分先显示英语，再显示俄语。
在服务器和联机游戏中，每位玩家使用各自的语言：同一个 Borya 会用每位玩家自己的语言与其交谈。
详细说明以及如何添加文本，请见 [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md#5-тексты-и-перевод)（俄语）。
英文翻译由 **Serj-Kir** 在 [mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake) 中完成。
所有构建均提供英语：1.21.1、1.20.1 和 1.16.5。

## 仓库结构

**一份通用的模组代码，多个加载器适配层。** Borya 的逻辑（意识、记忆、技能、
建造、窗口、相机）都在 `common/` 中，并不知道自己运行在哪个加载器上。
只有 `loaders/` 中很薄的一层了解加载器，它实现了六个平台接口。

一句话规则：**`common/` 中不得出现 `net.fabricmc`、`net.minecraftforge`
或 `net.neoforged`**。每次构建中的 `checkCommonPurity` 任务都会检查这一点：
违反规则会使构建失败。

### 构建目标

| 目标 | MC | 加载器 | 目录 | Java |
|---|---|---|---|---|
| `common` | 1.21.1 | —（中立代码） | `common/` | 21 |
| Fabric 1.21.1 | 1.21.1 | Fabric Loader 0.16.14，API 0.116.15 | `loaders/fabric-1.21.1/` | 21 |
| Forge 1.21.1 | 1.21.1 | Forge 52.1.20 | `loaders/forge-1.21.1/` | 21 |
| NeoForge 1.21.1 | 1.21.1 | NeoForge 21.1.209 | `loaders/neoforge-1.21.1/` | 21 |
| Forge 1.20.1 | 1.20.1 | Forge 47.4.28 | `versions/forge-1.20.1/forge/` | 17 |
| NeoForge 1.20.1 | 1.20.1 | NeoForge 47.1.106 | `versions/forge-1.20.1/forge/` (`-Ploader=neoforge`) | 17 |
| Fabric 1.16.5 | 1.16.5 | Fabric Loader 0.16.9，API 0.42.0+1.16 | `versions/1.16.5/fabric/` | 21 |
| Forge 1.16.5 | 1.16.5 | Forge 36.2.39 | `versions/1.16.5/forge/` | 8 |

1.20.1 有**自己的一份**通用代码副本（`versions/forge-1.20.1/common/`）：1.20.1 与 1.21.1 的 API
差异太大，无法共用一个目录。差异见
[`versions/forge-1.20.1/DELTA.md`](versions/forge-1.20.1/DELTA.md)。

1.16.5 同样有自己的副本（`versions/1.16.5/common/`），供两个加载器使用：Fabric 在 JDK 21 上用
`gradlew build` 构建，Forge 则通过 `versions/1.16.5/build.ps1` 流水线构建（转译为 Java 8、
yarn→MCP 重映射、`reobfJar`）。详情见 [`versions/1.16.5/DELTA.md`](versions/1.16.5/DELTA.md)。

台词（`lines/`、翻译 `lines_<代码>/`）和翻译（`lang/`）为所有版本共用，只存放在根目录的
`common/src/main/resources` 中：1.20.1 和 1.16.5 的构建会自行获取。如果某个版本需要文件的专属
变体，就把它放在 `versions/*/common/src/main/resources` 下的同一路径，它会覆盖通用文件。

### 目录结构

```
common/                        1.21.1 的通用模组代码
  src/main/java/net/donila/friend/
    platform/                  SPI：Platform、Registry、Network、Events、Client、ClientOnly
    entity/ mind/ skills/ task/ home/ place/ talk/ diary/ ...
    client/                    窗口、相机、精灵、客户端 mixin
  src/main/resources/          资源、mcfriend.mixins.json、mcfriend.client.mixins.json

loaders/
  fabric-1.21.1/               入口、调整、网络、事件、注册表
  forge-1.21.1/                Mojang 官方映射名，无 reobf
  neoforge-1.21.1/             mixin 在 neoforge.mods.toml 中声明

versions/
  forge-1.20.1/                common/ + forge/ + probe/（查找与 1.20.1 API 的不兼容之处）
  1.16.5/                      common/ + fabric/ + forge/

docs/                          架构、贡献指南、评审、作者许可
tools/                         build-all.ps1、review.ps1
.github/                       CODEOWNERS、PR 模板、CI
```

## 构建

需要 JDK 21（对于 1.20.1，Gradle 会通过 toolchain 自动获取 17）。

Linux / macOS：

```bash
cd loaders/fabric-1.21.1
./gradlew build
```

Windows (PowerShell)：

```powershell
$env:JAVA_HOME = '<路径>\jdk-21'
cd loaders/neoforge-1.21.1
cmd /c "gradlew.bat build --console=plain"
```

一次构建四个默认 Gradle 目标并得到包含 jar 和 SHA-256 的表格：`.\tools\build-all.ps1`。
NeoForge 1.20.1 和 Fabric 1.16.5 也是 Gradle 目标，但不在默认列表中；Forge 1.16.5 使用
`.\versions\1.16.5\build.ps1 -Targets forge` 单独构建。

在游戏中运行（开发）：

```powershell
cd loaders/fabric-1.21.1 ;  cmd /c "gradlew.bat runClient"
cd loaders/forge-1.21.1 ;   cmd /c "gradlew.bat runClient"
cd loaders/neoforge-1.21.1; cmd /c "gradlew.bat runClient"
cd versions/forge-1.20.1/forge; cmd /c "gradlew.bat runServer"
```

`runClient` 开着时不要构建项目：`build` 会清空 `build/classes`，正在运行的
客户端会因 `NoClassDefFoundError` 崩溃。这是这里最常见的“假故障”。

现成的文件、校验和以及验证矩阵见 [`docs/RELEASES.md`](docs/RELEASES.md)。

## 参与贡献

`main` 受保护。所有人遵循同一流程：

1. 从 `main` 创建分支：`feature/<内容>`、`port/<加载器>-<mc>`、`fix/<内容>`。
2. 原子提交：一个原因，一次提交。
3. 按模板提交 Pull Request，CI 会构建各个目标。
4. 由 Sollarix Software 的维护者评审，没有明确的“批准”就不能合并。
5. 使用 squash 合并，合并后删除分支。

详情见 [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md) 和 [`docs/REVIEW.md`](docs/REVIEW.md)。
面向新加载器或新版本的移植放在 `loaders/` 或 `versions/` 中，无必要时
不改动通用代码。

错误报告和建议请提交到 [Issues](https://github.com/Sollarix-Software/mcfriend-advanced/issues)。
如何发布版本和维护仓库，见 [`docs/MAINTAINING.md`](docs/MAINTAINING.md)。

## 作者与许可

模组作者是 **DoNila**（`net.donila.friend`）；根目录的 `LICENSE` 记录了他的权利。

作者在公开声明中**允许社区继续开发并移植本模组**——
“想怎么玩 Borya 就怎么玩”——唯一的条件是：**不得盈利**。
依据、引文和边界见 [`docs/AUTHOR_PERMISSION.md`](docs/AUTHOR_PERMISSION.md)，
截图见 [`docs/author-permission.png`](docs/author-permission.png)。

因此这里不会有付费获取构建、出售模组或在构建中投放广告的做法。

移植与通用代码来自 norwenkenji 及贡献者；便利性改进来自 Kenshelent；
后续开发由 [Sollarix Software](https://github.com/Sollarix-Software) 负责。
每位参与者的贡献都保存在 git 历史中。
