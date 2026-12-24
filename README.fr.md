[English](README.md) | [Русский](README.ru.md) | **Français** | [Português](README.pt.md) | [Deutsch](README.de.md) | [中文](README.zh.md) | [日本語](README.ja.md)

# mcfriend-advanced

[![CI](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/ci.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/codeql.yml?branch=main&style=for-the-badge&logo=github&logoColor=white&label=CodeQL)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/codeql.yml)
[![Version](https://img.shields.io/github/v/tag/Sollarix-Software/mcfriend-advanced?sort=semver&style=for-the-badge&logo=github&logoColor=white&label=Version&color=2b74b8)](https://github.com/Sollarix-Software/mcfriend-advanced/tags)
[![Issues](https://img.shields.io/github/issues/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Issues)](https://github.com/Sollarix-Software/mcfriend-advanced/issues)
[![Stars](https://img.shields.io/github/stars/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Stars&color=E3B341)](https://github.com/Sollarix-Software/mcfriend-advanced/stargazers)

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.20.1%20%7C%201.16.5-52A535?style=for-the-badge&logo=minecraft&logoColor=white)](#cibles-de-build)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-E0A575?style=for-the-badge)](#cibles-de-build)
[![Telegram](https://img.shields.io/badge/Telegram-%40sollarixsoftware-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/sollarixsoftware)
[![License](https://img.shields.io/badge/License-Non--commercial-8A2BE2?style=for-the-badge)](LICENSE)
[![Modrinth](https://img.shields.io/modrinth/dt/xRYHBcAy?style=for-the-badge&logo=modrinth&logoColor=white&color=00AF5C&label=Modrinth)](https://modrinth.com/project/xRYHBcAy)
[![CurseForge](https://img.shields.io/badge/CurseForge-mcfriend--advanced-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/mcfriend-advanced)
**mcfriend-advanced** est la suite du mod **« Borya »** (mcfriend) pour Minecraft, développée par l'équipe
[Sollarix Software](https://github.com/Sollarix-Software). Un seul code commun pour le mod, avec de fines couches
d'adaptation pour Fabric, Forge et NeoForge en 1.21.1, ainsi que des branches pour 1.20.1 et 1.16.5.

Le projet est non commercial : à la demande de l'auteur, le mod n'est pas monétisé.

## D'où vient le projet

- Le mod original « Borya » a été créé par **DoNila** (la chaîne du mod : [t.me/mcfriend_borya](https://t.me/mcfriend_borya)).
- Le portage vers un code commun et plusieurs chargeurs de mods : [norwenkenji/mcfriend](https://github.com/norwenkenji/mcfriend).
- Améliorations de confort, des bases et de l'interface : [Kenshelent/mcfriend](https://github.com/Kenshelent/mcfriend).
- mcfriend-advanced poursuit cette lignée : l'historique, la paternité et tous les crédits sont conservés.

## Ce qui s'ajoute au portage de norwenkenji

Ces changements viennent du fork de Kenshelent :

- **`borya-glow` intégré :** un pointeur-localisateur passif, une recherche active qui met Borya en surbrillance
  et un écran de réglages directement dans le mod, sans addon séparé.
- **Système de bases intelligent (Maison / Abri provisoire / Anciennes maisons) :**
  - Borya reconnaît tout seul un **abri provisoire** ouvert (établi + coffre/tonneau/lit), le ferme
    quand il est démoli et distingue un campement d'un déménagement.
  - Archive des **anciennes maisons** : le détecteur automatique n'entraîne pas Borya vers une base
    abandonnée, et quand une nouvelle maison avec des murs est aménagée, Borya demande de lui-même s'il faut déménager.
  - On peut désigner une base à la main : `R` → **Maison… → « C'est notre maison »** (il faut au moins
    un établi ; sans murs il grogne, mais accepte). La zone s'adapte aux coffres, aux tonneaux et aux lits.
  - Prise en charge des **tonneaux** pour ranger le butin.
  - **`F9`** — affichage 3D des zones : vert pour la maison, orange pour l'abri provisoire, rouge pour une ancienne maison.
- **Un seul menu circulaire sur `R` :** un modèle 3D de Borya au centre (un clic ouvre la fenêtre `H`),
  un bouton **« Compétences »** avec un compteur `(+N)`, des entrées regroupées en dossiers **« Actions… »**
  (avec **« Suivi… »** à l'intérieur), **« Tâches… »**, **« Maison… »**. La question qui restait affichée
  *« Donne-le / Laisse-le là »* à propos du bois a disparu.
- **Réanimer Borya en survie :** clic droit sur Borya à terre ou `R` → **« Ranimer »** —
  retire 1 cœur au joueur et relève Borya avec 2 cœurs et 20 % de satiété.
- **Moins de spam sur les compétences :** au lieu d'une inscription permanente, Borya annonce lui-même un nouveau point
  et, rarement (une fois toutes les 6 à 10 minutes), le rappelle s'il n'est pas dépensé.
- **Correction de l'aperçu `H` :** plus de tremblement du modèle ni de la tête (y compris avec `EntityCulling`),
  le canal bleu de la couleur du ciel est corrigé.

## Langues

L'interface et les répliques de Borya suivent la langue du joueur : le russe (`ru_*`) reçoit le russe, l'anglais
(`en_us`, `en_gb` et les autres `en_*`) reçoit l'anglais. Le code est prêt pour d'autres langues : la traduction est cherchée par code de langue
(`fr_fr` → `fr`, `pt_br` → `pt`…), et ce qui y manque s'affiche en anglais, puis en russe.
Sur un serveur et en jeu en réseau, chaque joueur a sa propre langue : le même Borya parle à chaque joueur dans sa langue.
Les détails et la façon d'ajouter des textes se trouvent dans [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md#5-тексты-и-перевод) (en russe).
La traduction anglaise a été réalisée par **Serj-Kir** dans [mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake).
L'anglais est disponible dans toutes les versions : 1.21.1, 1.20.1 et 1.16.5.

## Organisation du dépôt

**Un seul code commun pour le mod, de nombreuses couches pour les chargeurs.** La logique de Borya (conscience, mémoire, compétences,
construction, fenêtre, caméra) vit dans `common/` et ignore sur quel chargeur elle tourne.
Seule une fine couche dans `loaders/` connaît le chargeur ; elle implémente six interfaces de plateforme.

La règle en une ligne : **`common/` ne contient ni `net.fabricmc`, ni `net.minecraftforge`,
ni `net.neoforged`**. C'est vérifié par la tâche `checkCommonPurity` dans chaque build :
une violation fait échouer le build.

### Cibles de build

| Cible | MC | Chargeur | Dossier | Java |
|---|---|---|---|---|
| `common` | 1.21.1 | — (code neutre) | `common/` | 21 |
| Fabric 1.21.1 | 1.21.1 | Fabric Loader 0.16.14, API 0.116.15 | `loaders/fabric-1.21.1/` | 21 |
| Forge 1.21.1 | 1.21.1 | Forge 52.1.20 | `loaders/forge-1.21.1/` | 21 |
| NeoForge 1.21.1 | 1.21.1 | NeoForge 21.1.209 | `loaders/neoforge-1.21.1/` | 21 |
| Forge 1.20.1 | 1.20.1 | Forge 47.4.28 | `versions/forge-1.20.1/forge/` | 17 |
| NeoForge 1.20.1 | 1.20.1 | NeoForge 47.1.106 | `versions/forge-1.20.1/forge/` (`-Ploader=neoforge`) | 17 |
| Fabric 1.16.5 | 1.16.5 | Fabric Loader 0.16.9, API 0.42.0+1.16 | `versions/1.16.5/fabric/` | 21 |
| Forge 1.16.5 | 1.16.5 | Forge 36.2.39 | `versions/1.16.5/forge/` | 8 |

La 1.20.1 a **sa propre copie** du code commun (`versions/forge-1.20.1/common/`) : les API de la 1.20.1 et de la 1.21.1
diffèrent trop pour un seul dossier. Les différences sont décrites
dans [`versions/forge-1.20.1/DELTA.md`](versions/forge-1.20.1/DELTA.md).

La 1.16.5 a aussi sa propre copie (`versions/1.16.5/common/`) pour deux chargeurs : Fabric se compile avec
`gradlew build` sous JDK 21, Forge avec la chaîne `versions/1.16.5/build.ps1` (transpilation vers Java 8,
remappage yarn→MCP, `reobfJar`). Détails dans [`versions/1.16.5/DELTA.md`](versions/1.16.5/DELTA.md).

Les répliques (`lines/`, traductions `lines_<code>/`) et les traductions (`lang/`) sont communes à toutes les versions et se trouvent uniquement dans le dossier racine
`common/src/main/resources` : les builds 1.20.1 et 1.16.5 les récupèrent d'elles-mêmes. Si une version a besoin de sa propre
variante d'un fichier, celle-ci se place au même chemin dans `versions/*/common/src/main/resources` et remplace le fichier commun.

### Structure

```
common/                        code commun du mod pour la 1.21.1
  src/main/java/net/donila/friend/
    platform/                  SPI : Platform, Registry, Network, Events, Client, ClientOnly
    entity/ mind/ skills/ task/ home/ place/ talk/ diary/ ...
    client/                    fenêtre, caméra, sprites, mixins client
  src/main/resources/          ressources, mcfriend.mixins.json, mcfriend.client.mixins.json

loaders/
  fabric-1.21.1/               point d'entrée, ajustements, réseau, événements, registre
  forge-1.21.1/                noms officiels de Mojang, sans reobf
  neoforge-1.21.1/             les mixins sont déclarés dans neoforge.mods.toml

versions/
  forge-1.20.1/                common/ + forge/ + probe/ (recherche d'incompatibilités avec l'API 1.20.1)
  1.16.5/                      common/ + fabric/ + forge/

docs/                          architecture, contribution, relecture, autorisation de l'auteur
tools/                         build-all.ps1, review.ps1
.github/                       CODEOWNERS, modèle de PR, CI
```

## Compilation

Il faut le JDK 21 (pour la 1.20.1, Gradle télécharge lui-même le 17 via une toolchain).

Linux / macOS :

```bash
cd loaders/fabric-1.21.1
./gradlew build
```

Windows (PowerShell) :

```powershell
$env:JAVA_HOME = '<chemin>\jdk-21'
cd loaders/neoforge-1.21.1
cmd /c "gradlew.bat build --console=plain"
```

Pour compiler d'un coup les quatre cibles Gradle par défaut et obtenir un tableau des jar
et de leurs sommes SHA-256 : `.\tools\build-all.ps1`. NeoForge 1.20.1 et Fabric 1.16.5 sont
aussi des cibles Gradle, mais pas des cibles par défaut ; Forge 1.16.5 est compilé séparément
avec `.\versions\1.16.5\build.ps1 -Targets forge`.

Lancement dans le jeu (dev) :

```powershell
cd loaders/fabric-1.21.1 ;  cmd /c "gradlew.bat runClient"
cd loaders/forge-1.21.1 ;   cmd /c "gradlew.bat runClient"
cd loaders/neoforge-1.21.1; cmd /c "gradlew.bat runClient"
cd versions/forge-1.20.1/forge; cmd /c "gradlew.bat runServer"
```

Ne compilez pas le projet tant que `runClient` est ouvert : `build` nettoie `build/classes`, et le client
en cours d'exécution plante avec `NoClassDefFoundError`. C'est la fausse « panne » la plus fréquente ici.

Les fichiers prêts à l'emploi, les sommes de contrôle et la matrice de vérifications se trouvent dans [`docs/RELEASES.md`](docs/RELEASES.md).

## Participer

`main` est protégée. L'ordre est le même pour tous :

1. Une branche à partir de `main` : `feature/<quoi>`, `port/<chargeur>-<mc>`, `fix/<quoi>`.
2. Des commits atomiques : une raison, un commit.
3. Une pull request selon le modèle ; la CI compile les cibles.
4. Relecture par les mainteneurs de Sollarix Software ; sans un « approuvé » explicite, pas de fusion.
5. Fusion par squash, la branche est supprimée.

Détails dans [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md) et [`docs/REVIEW.md`](docs/REVIEW.md).
Un portage vers un nouveau chargeur ou une nouvelle version vit dans `loaders/` ou `versions/`, et le code commun
n'est pas touché sans nécessité.

Bugs et suggestions : dans les [Issues](https://github.com/Sollarix-Software/mcfriend-advanced/issues).
Comment publier une version et assurer la maintenance du dépôt : [`docs/MAINTAINING.md`](docs/MAINTAINING.md).

## Auteurs et licence

L'auteur du mod est **DoNila** (`net.donila.friend`) ; le fichier `LICENSE` à la racine consigne ses droits.

Dans une déclaration publique, l'auteur a **autorisé la communauté à compléter et à porter le mod** —
« faites ce que vous voulez avec Borya » — à une seule condition : **ne pas le monétiser**.
Le fondement, les citations et les limites se trouvent dans [`docs/AUTHOR_PERMISSION.md`](docs/AUTHOR_PERMISSION.md),
la capture d'écran dans [`docs/author-permission.png`](docs/author-permission.png).

C'est pourquoi il n'y aura ici ni accès payant aux builds, ni vente du mod, ni publicité dans les builds.

Le portage et le code commun sont l'œuvre de norwenkenji et des contributeurs ; les améliorations de confort, celle de Kenshelent ;
la suite du développement, celle de [Sollarix Software](https://github.com/Sollarix-Software).
L'apport de chaque participant est conservé dans l'historique git.
