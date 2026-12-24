[English](README.md) | [Русский](README.ru.md) | [Français](README.fr.md) | [Português](README.pt.md) | [Deutsch](README.de.md) | [中文](README.zh.md) | **日本語**

# mcfriend-advanced

[![CI](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/ci.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/codeql.yml?branch=main&style=for-the-badge&logo=github&logoColor=white&label=CodeQL)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/codeql.yml)
[![Version](https://img.shields.io/github/v/tag/Sollarix-Software/mcfriend-advanced?sort=semver&style=for-the-badge&logo=github&logoColor=white&label=Version&color=2b74b8)](https://github.com/Sollarix-Software/mcfriend-advanced/tags)
[![Issues](https://img.shields.io/github/issues/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Issues)](https://github.com/Sollarix-Software/mcfriend-advanced/issues)
[![Stars](https://img.shields.io/github/stars/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Stars&color=E3B341)](https://github.com/Sollarix-Software/mcfriend-advanced/stargazers)

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.20.1%20%7C%201.16.5-52A535?style=for-the-badge&logo=minecraft&logoColor=white)](#ビルドターゲット)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-E0A575?style=for-the-badge)](#ビルドターゲット)
[![Telegram](https://img.shields.io/badge/Telegram-%40sollarixsoftware-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/sollarixsoftware)
[![License](https://img.shields.io/badge/License-Non--commercial-8A2BE2?style=for-the-badge)](LICENSE)
[![Modrinth](https://img.shields.io/modrinth/dt/xRYHBcAy?style=for-the-badge&logo=modrinth&logoColor=white&color=00AF5C&label=Modrinth)](https://modrinth.com/project/xRYHBcAy)
[![CurseForge](https://img.shields.io/badge/CurseForge-mcfriend--advanced-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/mcfriend-advanced)
**mcfriend-advanced** は、[Sollarix Software](https://github.com/Sollarix-Software) チームによる Minecraft 用 MOD **「Borya」**（mcfriend）の発展版です。
MOD のコードは共通の 1 本で、1.21.1 では Fabric・Forge・NeoForge 向けの薄いラッパーを用意しています。
そのほか 1.20.1 と 1.16.5 向けのブランチもあります。

本プロジェクトは非営利です。作者の条件により、この MOD で収益を得ることはありません。

## プロジェクトの由来

- オリジナルの MOD「Borya」は **DoNila** が作りました（MOD のチャンネル：[t.me/mcfriend_borya](https://t.me/mcfriend_borya)）。
- 共通コード化と複数ローダー対応の移植版：[norwenkenji/mcfriend](https://github.com/norwenkenji/mcfriend)。
- 使い勝手・拠点・インターフェースの改良：[Kenshelent/mcfriend](https://github.com/Kenshelent/mcfriend)。
- mcfriend-advanced はこの流れを引き継いでおり、履歴・作者表記・クレジットはすべて保たれています。

## norwenkenji 版の移植に加えて入っているもの

以下の変更は Kenshelent のフォークから取り込んだものです。

- **`borya-glow` を内蔵：** 受動的な位置表示ポインター、Borya を光らせて探す能動的な捜索、
  そして MOD 内の設定画面。別のアドオンは不要です。
- **スマートな拠点システム（家 / 仮拠点 / 旧家）：**
  - Borya は開かれた**仮拠点**（作業台 + チェスト/樽/ベッド）を自分で見分け、
    撤去されると閉じ、キャンプと引っ越しを区別します。
  - **旧家**のアーカイブ：自動検出が放棄された拠点へ Borya を引き戻すことはなく、
    壁のある新しい家に住み始めると、Borya が自分から引っ越しについて尋ねます。
  - 拠点は手動でも指定できます：`R` → **家… → 「ここが私たちの家」**（作業台が最低 1 つ必要です。
    壁がないとぶつぶつ言いますが、受け入れます）。範囲はチェスト・樽・ベッドに合わせて調整されます。
  - 戦利品をしまうための**樽**に対応。
  - **`F9`** — 範囲の 3D 表示：緑は家、オレンジは仮拠点、赤は旧家です。
- **`R` キーの統一ラジアルメニュー：** 中央に Borya の 3D モデル（クリックで `H` ウィンドウが開く）、
  `(+N)` のカウンター付き **「スキル」** ボタン、フォルダー分けされた **「アクション…」**
  （中に **「追跡…」**）、**「タスク…」**、**「家…」**。薪についての、
  出たまま消えなかった質問 *「渡して / そのままにして」* は廃止されました。
- **サバイバルでの Borya の蘇生：** 倒れている Borya を右クリック、または `R` → **「蘇生」** ——
  プレイヤーのハートを 1 つ消費して、ハート 2 つ・満腹度 20% の状態で Borya を立ち上がらせます。
- **スキルに関する通知の削減：** 常時表示ではなく、Borya 自身が新しいポイントを知らせ、
  使われていない場合はたまに（6〜10 分に 1 回）思い出させます。
- **`H` プレビューの修正：** モデルと頭の揺れがなくなりました（`EntityCulling` 使用時も含む）。
  空の色の青チャンネルも修正されています。

## 言語

インターフェースと Borya のセリフは、プレイヤーの言語に合わせて選ばれます。ロシア語（`ru_*`）にはロシア語、
英語（`en_us`、`en_gb` などの `en_*`）には英語が表示されます。他の言語にも対応できるようコードは準備済みです。翻訳は言語コードで探され
（`fr_fr` → `fr`、`pt_br` → `pt` …）、足りない部分は英語、次にロシア語で表示されます。
サーバーやネットワークプレイでは、プレイヤーごとに言語が異なります。同じ Borya が、それぞれのプレイヤーにそのプレイヤーの言語で話しかけます。
詳細とテキストの追加方法は [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md#5-тексты-и-перевод)（ロシア語）をご覧ください。
英語訳は **Serj-Kir** が [mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake) で作成しました。
英語はすべてのビルドで利用できます：1.21.1、1.20.1、1.16.5。

## リポジトリの構成

**共通の MOD コード 1 本と、ローダーごとのラッパー。** Borya のロジック（意識、記憶、スキル、
建築、ウィンドウ、カメラ）は `common/` にあり、どのローダーで動いているかを知りません。
ローダーを知っているのは `loaders/` の薄い層だけで、6 つのプラットフォームインターフェースを実装しています。

1 行のルール：**`common/` に `net.fabricmc`、`net.minecraftforge`、
`net.neoforged` は存在しません**。これは各ビルドの `checkCommonPurity` タスクが検査します。
違反するとビルドが失敗します。

### ビルドターゲット

| ターゲット | MC | ローダー | フォルダー | Java |
|---|---|---|---|---|
| `common` | 1.21.1 | —（中立なコード） | `common/` | 21 |
| Fabric 1.21.1 | 1.21.1 | Fabric Loader 0.16.14、API 0.116.15 | `loaders/fabric-1.21.1/` | 21 |
| Forge 1.21.1 | 1.21.1 | Forge 52.1.20 | `loaders/forge-1.21.1/` | 21 |
| NeoForge 1.21.1 | 1.21.1 | NeoForge 21.1.209 | `loaders/neoforge-1.21.1/` | 21 |
| Forge 1.20.1 | 1.20.1 | Forge 47.4.28 | `versions/forge-1.20.1/forge/` | 17 |
| NeoForge 1.20.1 | 1.20.1 | NeoForge 47.1.106 | `versions/forge-1.20.1/forge/` (`-Ploader=neoforge`) | 17 |
| Fabric 1.16.5 | 1.16.5 | Fabric Loader 0.16.9、API 0.42.0+1.16 | `versions/1.16.5/fabric/` | 21 |
| Forge 1.16.5 | 1.16.5 | Forge 36.2.39 | `versions/1.16.5/forge/` | 8 |

1.20.1 には共通コードの**専用コピー**（`versions/forge-1.20.1/common/`）があります。1.20.1 と 1.21.1 の API は
差が大きすぎて、1 つのフォルダーにまとめられないためです。差分は
[`versions/forge-1.20.1/DELTA.md`](versions/forge-1.20.1/DELTA.md) に記載しています。

1.16.5 にも 2 つのローダー用の専用コピー（`versions/1.16.5/common/`）があります。Fabric は JDK 21 上の
`gradlew build` で、Forge は `versions/1.16.5/build.ps1` のパイプライン（Java 8 へのトランスパイル、
yarn→MCP のリマップ、`reobfJar`）でビルドします。詳細は [`versions/1.16.5/DELTA.md`](versions/1.16.5/DELTA.md) をご覧ください。

セリフ（`lines/`、翻訳 `lines_<コード>/`）と翻訳（`lang/`）は全バージョン共通で、ルートの
`common/src/main/resources` にのみ置かれます。1.20.1 と 1.16.5 のビルドは自動的にそれを取り込みます。あるバージョンに専用の
ファイルが必要な場合は、`versions/*/common/src/main/resources` の同じパスに置くと、共通のものを上書きします。

### 構造

```
common/                        1.21.1 用の共通 MOD コード
  src/main/java/net/donila/friend/
    platform/                  SPI：Platform、Registry、Network、Events、Client、ClientOnly
    entity/ mind/ skills/ task/ home/ place/ talk/ diary/ ...
    client/                    ウィンドウ、カメラ、スプライト、クライアントの Mixin
  src/main/resources/          アセット、mcfriend.mixins.json、mcfriend.client.mixins.json

loaders/
  fabric-1.21.1/               エントリーポイント、調整、ネットワーク、イベント、レジストリ
  forge-1.21.1/                Mojang 公式名、reobf なし
  neoforge-1.21.1/             Mixin は neoforge.mods.toml で宣言

versions/
  forge-1.20.1/                common/ + forge/ + probe/（1.20.1 API との非互換の探索）
  1.16.5/                      common/ + fabric/ + forge/

docs/                          アーキテクチャ、貢献方法、レビュー、作者の許可
tools/                         build-all.ps1、review.ps1
.github/                       CODEOWNERS、PR テンプレート、CI
```

## ビルド

JDK 21 が必要です（1.20.1 では Gradle がツールチェーン経由で 17 を自動取得します）。

Linux / macOS：

```bash
cd loaders/fabric-1.21.1
./gradlew build
```

Windows (PowerShell)：

```powershell
$env:JAVA_HOME = '<パス>\jdk-21'
cd loaders/neoforge-1.21.1
cmd /c "gradlew.bat build --console=plain"
```

デフォルトの4つの Gradle ターゲットを一度にビルドして、jar と SHA-256 の表を得るには：
`.\tools\build-all.ps1`。NeoForge 1.20.1 と Fabric 1.16.5 も Gradle ターゲットですが、
デフォルトリストには含まれません。Forge 1.16.5 は
`.\versions\1.16.5\build.ps1 -Targets forge` で別途ビルドします。

ゲーム内での実行（開発用）：

```powershell
cd loaders/fabric-1.21.1 ;  cmd /c "gradlew.bat runClient"
cd loaders/forge-1.21.1 ;   cmd /c "gradlew.bat runClient"
cd loaders/neoforge-1.21.1; cmd /c "gradlew.bat runClient"
cd versions/forge-1.20.1/forge; cmd /c "gradlew.bat runServer"
```

`runClient` を起動している間はプロジェクトをビルドしないでください。`build` は `build/classes` を消去するため、
動作中のクライアントが `NoClassDefFoundError` で落ちます。これはここで最もよくある「偽の不具合」です。

完成したファイル、チェックサム、検証マトリクスは [`docs/RELEASES.md`](docs/RELEASES.md) にあります。

## 参加方法

`main` は保護されています。手順は全員同じです。

1. `main` からブランチを作る：`feature/<内容>`、`port/<ローダー>-<mc>`、`fix/<内容>`。
2. アトミックなコミット：1 つの理由に 1 つのコミット。
3. テンプレートに沿ったプルリクエスト。CI が各ターゲットをビルドします。
4. Sollarix Software のメンテナーによるレビュー。明示的な「承認」がなければマージされません。
5. squash マージを行い、ブランチは削除します。

詳細は [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md) と [`docs/REVIEW.md`](docs/REVIEW.md) をご覧ください。
新しいローダーやバージョンへの移植は `loaders/` または `versions/` に置き、共通コードは
必要がない限り変更しません。

バグや提案は [Issues](https://github.com/Sollarix-Software/mcfriend-advanced/issues) へお寄せください。
リリースの出し方とリポジトリの保守については [`docs/MAINTAINING.md`](docs/MAINTAINING.md) をご覧ください。

## 作者とライセンス

MOD の作者は **DoNila**（`net.donila.friend`）です。ルートの `LICENSE` に彼の権利が記されています。

作者は公開声明で、**コミュニティがこの MOD を拡張・移植することを許可**しました——
「Borya で好きにやっていい」——ただし条件は 1 つだけ：**収益化しないこと**。
根拠、引用、範囲は [`docs/AUTHOR_PERMISSION.md`](docs/AUTHOR_PERMISSION.md)、
スクリーンショットは [`docs/author-permission.png`](docs/author-permission.png) をご覧ください。

そのため、ビルドの有料配布、MOD の販売、ビルド内の広告は行いません。

移植と共通コードは norwenkenji と貢献者、使い勝手の改良は Kenshelent、
今後の開発は [Sollarix Software](https://github.com/Sollarix-Software) によるものです。
各参加者の貢献は git の履歴に残ります。
