[English](README.md) | [Русский](README.ru.md) | [Français](README.fr.md) | **Português** | [Deutsch](README.de.md) | [中文](README.zh.md) | [日本語](README.ja.md)

# mcfriend-advanced

[![CI](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/ci.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/Sollarix-Software/mcfriend-advanced/codeql.yml?branch=main&style=for-the-badge&logo=github&logoColor=white&label=CodeQL)](https://github.com/Sollarix-Software/mcfriend-advanced/actions/workflows/codeql.yml)
[![Version](https://img.shields.io/github/v/tag/Sollarix-Software/mcfriend-advanced?sort=semver&style=for-the-badge&logo=github&logoColor=white&label=Version&color=2b74b8)](https://github.com/Sollarix-Software/mcfriend-advanced/tags)
[![Issues](https://img.shields.io/github/issues/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Issues)](https://github.com/Sollarix-Software/mcfriend-advanced/issues)
[![Stars](https://img.shields.io/github/stars/Sollarix-Software/mcfriend-advanced?style=for-the-badge&logo=github&logoColor=white&label=Stars&color=E3B341)](https://github.com/Sollarix-Software/mcfriend-advanced/stargazers)

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.20.1%20%7C%201.16.5-52A535?style=for-the-badge&logo=minecraft&logoColor=white)](#alvos-de-build)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-E0A575?style=for-the-badge)](#alvos-de-build)
[![Telegram](https://img.shields.io/badge/Telegram-%40sollarixsoftware-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/sollarixsoftware)
[![License](https://img.shields.io/badge/License-Non--commercial-8A2BE2?style=for-the-badge)](LICENSE)
[![Modrinth](https://img.shields.io/modrinth/dt/xRYHBcAy?style=for-the-badge&logo=modrinth&logoColor=white&color=00AF5C&label=Modrinth)](https://modrinth.com/project/xRYHBcAy)
[![CurseForge](https://img.shields.io/badge/CurseForge-mcfriend--advanced-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/mcfriend-advanced)
**mcfriend-advanced** é a continuação do mod **“Borya”** (mcfriend) para Minecraft, feita pela equipe
[Sollarix Software](https://github.com/Sollarix-Software). Um único código comum do mod, com camadas finas
para Fabric, Forge e NeoForge na 1.21.1, além de ramos para a 1.20.1 e a 1.16.5.

O projeto não é comercial: por exigência do autor, o mod não é monetizado.

## De onde vem o projeto

- O mod original “Borya” foi criado por **DoNila** (o canal do mod é [t.me/mcfriend_borya](https://t.me/mcfriend_borya)).
- O port para um código comum e vários loaders é [norwenkenji/mcfriend](https://github.com/norwenkenji/mcfriend).
- Melhorias de qualidade de vida, de bases e de interface estão em [Kenshelent/mcfriend](https://github.com/Kenshelent/mcfriend).
- O mcfriend-advanced continua essa linha: o histórico, a autoria e todos os créditos foram preservados.

## O que há além do port de norwenkenji

Estas mudanças vieram do fork de Kenshelent:

- **`borya-glow` integrado:** um ponteiro localizador passivo, uma busca ativa que destaca o Borya
  e uma tela de configurações dentro do próprio mod, sem addon separado.
- **Sistema inteligente de bases (Casa / Abrigo provisório / Casas antigas):**
  - O Borya reconhece sozinho um **abrigo provisório** aberto (bancada de trabalho + baú/barril/cama), fecha-o
    quando é demolido e distingue um acampamento de uma mudança.
  - Arquivo de **casas antigas**: o detector automático não leva o Borya de volta a uma base abandonada, e quando
    uma nova casa com paredes é habitada, o Borya pergunta por conta própria sobre a mudança.
  - É possível definir a base manualmente: `R` → **Casa… → “Esta é a nossa casa”** (é preciso pelo menos
    uma bancada de trabalho; sem paredes ele resmunga, mas aceita). A zona se ajusta a baús, barris e camas.
  - Suporte a **barris** para guardar o saque.
  - **`F9`** — exibição 3D das zonas: verde é casa, laranja é abrigo provisório, vermelho é casa antiga.
- **Um único menu radial no `R`:** um modelo 3D do Borya no centro (um clique abre a janela `H`),
  um botão **“Habilidades”** com contador `(+N)`, itens em pastas **“Ações…”**
  (com **“Rastreamento…”** dentro), **“Tarefas…”**, **“Casa…”**. A pergunta que ficava pendurada
  *“Entregue / Deixe aí”* sobre a lenha foi removida.
- **Reviver o Borya no modo sobrevivência:** botão direito no Borya caído ou `R` → **“Reviver”** —
  tira 1 coração do jogador e levanta o Borya com 2 corações e 20% de saciedade.
- **Menos spam sobre habilidades:** em vez de um aviso permanente, o próprio Borya fala de um novo ponto
  e, raramente (uma vez a cada 6–10 minutos), lembra se ele não foi gasto.
- **Correção da pré-visualização `H`:** sem tremor do modelo e da cabeça (inclusive com `EntityCulling`),
  o canal azul da cor do céu foi corrigido.

## Idiomas

A interface e as falas do Borya seguem o idioma do jogador: o russo (`ru_*`) recebe russo, o inglês
(`en_us`, `en_gb` e outros `en_*`) recebe inglês. O código está pronto para outros idiomas: a tradução é procurada pelo código do idioma
(`fr_fr` → `fr`, `pt_br` → `pt`…), e o que faltar nela é mostrado em inglês e, depois, em russo.
Em um servidor e em jogo em rede, cada jogador tem o seu idioma: o mesmo Borya fala com cada jogador no idioma dele.
Os detalhes e como adicionar textos estão em [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md#5-тексты-и-перевод) (em russo).
A tradução para o inglês foi feita por **Serj-Kir** no [mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake).
O inglês está disponível em todas as versões: 1.21.1, 1.20.1 e 1.16.5.

## Como o repositório é organizado

**Um único código comum do mod, vários invólucros para os loaders.** A lógica do Borya (consciência, memória, habilidades,
construção, janela, câmera) vive em `common/` e não sabe em qual loader foi iniciada.
Só uma camada fina em `loaders/` conhece o loader; ela implementa seis interfaces de plataforma.

A regra em uma linha: **em `common/` não há `net.fabricmc`, nem `net.minecraftforge`,
nem `net.neoforged`**. Isso é verificado pela tarefa `checkCommonPurity` em cada build:
uma violação derruba o build.

### Alvos de build

| Alvo | MC | Loader | Pasta | Java |
|---|---|---|---|---|
| `common` | 1.21.1 | — (código neutro) | `common/` | 21 |
| Fabric 1.21.1 | 1.21.1 | Fabric Loader 0.16.14, API 0.116.15 | `loaders/fabric-1.21.1/` | 21 |
| Forge 1.21.1 | 1.21.1 | Forge 52.1.20 | `loaders/forge-1.21.1/` | 21 |
| NeoForge 1.21.1 | 1.21.1 | NeoForge 21.1.209 | `loaders/neoforge-1.21.1/` | 21 |
| Forge 1.20.1 | 1.20.1 | Forge 47.4.28 | `versions/forge-1.20.1/forge/` | 17 |
| NeoForge 1.20.1 | 1.20.1 | NeoForge 47.1.106 | `versions/forge-1.20.1/forge/` (`-Ploader=neoforge`) | 17 |
| Fabric 1.16.5 | 1.16.5 | Fabric Loader 0.16.9, API 0.42.0+1.16 | `versions/1.16.5/fabric/` | 21 |
| Forge 1.16.5 | 1.16.5 | Forge 36.2.39 | `versions/1.16.5/forge/` | 8 |

A 1.20.1 tem **uma cópia própria** do código comum (`versions/forge-1.20.1/common/`): as APIs da 1.20.1 e da 1.21.1
diferem demais para uma só pasta. As diferenças estão descritas
em [`versions/forge-1.20.1/DELTA.md`](versions/forge-1.20.1/DELTA.md).

A 1.16.5 também tem cópia própria (`versions/1.16.5/common/`) para dois loaders: o Fabric é compilado com
`gradlew build` no JDK 21, o Forge, pelo pipeline `versions/1.16.5/build.ps1` (transpilação para Java 8,
remapeamento yarn→MCP, `reobfJar`). Detalhes em [`versions/1.16.5/DELTA.md`](versions/1.16.5/DELTA.md).

As falas (`lines/`, traduções `lines_<código>/`) e as traduções (`lang/`) são comuns a todas as versões e ficam apenas na pasta raiz
`common/src/main/resources`: os builds da 1.20.1 e da 1.16.5 as buscam sozinhos. Se uma versão precisar de uma
variante própria de um arquivo, ela é colocada no mesmo caminho em `versions/*/common/src/main/resources` e substitui a comum.

### Estrutura

```
common/                        código comum do mod para a 1.21.1
  src/main/java/net/donila/friend/
    platform/                  SPI: Platform, Registry, Network, Events, Client, ClientOnly
    entity/ mind/ skills/ task/ home/ place/ talk/ diary/ ...
    client/                    janela, câmera, sprites, mixins do cliente
  src/main/resources/          recursos, mcfriend.mixins.json, mcfriend.client.mixins.json

loaders/
  fabric-1.21.1/               entrada, ajustes, rede, eventos, registro
  forge-1.21.1/                nomes oficiais da Mojang, sem reobf
  neoforge-1.21.1/             os mixins são declarados em neoforge.mods.toml

versions/
  forge-1.20.1/                common/ + forge/ + probe/ (busca de incompatibilidades com a API da 1.20.1)
  1.16.5/                      common/ + fabric/ + forge/

docs/                          arquitetura, contribuição, revisão, permissão do autor
tools/                         build-all.ps1, review.ps1
.github/                       CODEOWNERS, modelo de PR, CI
```

## Compilação

É preciso o JDK 21 (para a 1.20.1, o Gradle baixa o 17 sozinho por meio de uma toolchain).

Linux / macOS:

```bash
cd loaders/fabric-1.21.1
./gradlew build
```

Windows (PowerShell):

```powershell
$env:JAVA_HOME = '<caminho>\jdk-21'
cd loaders/neoforge-1.21.1
cmd /c "gradlew.bat build --console=plain"
```

Para compilar de uma vez os quatro alvos Gradle padrão e obter uma tabela com os jars e
os SHA-256: `.\tools\build-all.ps1`. NeoForge 1.20.1 e Fabric 1.16.5 também são alvos
Gradle, mas não estão na lista padrão; Forge 1.16.5 é compilado separadamente com
`.\versions\1.16.5\build.ps1 -Targets forge`.

Execução no jogo (dev):

```powershell
cd loaders/fabric-1.21.1 ;  cmd /c "gradlew.bat runClient"
cd loaders/forge-1.21.1 ;   cmd /c "gradlew.bat runClient"
cd loaders/neoforge-1.21.1; cmd /c "gradlew.bat runClient"
cd versions/forge-1.20.1/forge; cmd /c "gradlew.bat runServer"
```

Não compile o projeto enquanto o `runClient` estiver aberto: o `build` limpa `build/classes`, e o cliente
em execução cai com `NoClassDefFoundError`. Essa é a “quebra” falsa mais comum por aqui.

Os arquivos prontos, as somas de verificação e a matriz de testes estão em [`docs/RELEASES.md`](docs/RELEASES.md).

## Como participar

A `main` é protegida. A ordem é a mesma para todos:

1. Um ramo a partir da `main`: `feature/<o quê>`, `port/<loader>-<mc>`, `fix/<o quê>`.
2. Commits atômicos: um motivo, um commit.
3. Um pull request pelo modelo; a CI compila os alvos.
4. Revisão pelos mantenedores da Sollarix Software; sem um “aprovado” explícito não há merge.
5. Merge por squash, o ramo é excluído.

Detalhes em [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md) e [`docs/REVIEW.md`](docs/REVIEW.md).
Um port para um novo loader ou versão fica em `loaders/` ou `versions/`, e o código comum
não é alterado sem necessidade.

Bugs e sugestões vão nas [Issues](https://github.com/Sollarix-Software/mcfriend-advanced/issues).
Como lançar uma versão e manter o repositório — [`docs/MAINTAINING.md`](docs/MAINTAINING.md).

## Autores e licença

O autor do mod é **DoNila** (`net.donila.friend`); o `LICENSE` na raiz registra os direitos dele.

Em uma declaração pública, o autor **permitiu que a comunidade complemente e porte o mod** —
“façam o que quiserem com o Borya” — com uma única condição: **não monetizar**.
A base, as citações e os limites estão em [`docs/AUTHOR_PERMISSION.md`](docs/AUTHOR_PERMISSION.md),
a captura de tela, em [`docs/author-permission.png`](docs/author-permission.png).

Por isso, aqui não haverá acesso pago aos builds, venda do mod nem anúncios dentro dos builds.

O port e o código comum são de norwenkenji e dos colaboradores; as melhorias de qualidade de vida, de Kenshelent;
o desenvolvimento seguinte, da [Sollarix Software](https://github.com/Sollarix-Software).
A contribuição de cada participante fica preservada no histórico do git.
