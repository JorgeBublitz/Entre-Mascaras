<p align="center"><img src="./assets/banner.svg" alt="Noite Carmesim — Gothic Social Deduction (Android)" width="100%" /></p>

# Noite Carmesim

> **Jogo mobile nativo de dedução social com ambientação gótica (Drácula), motor determinístico de regras e arquitetura MVVM em Kotlin + Jetpack Compose + Room.**

[![CI](https://github.com/JorgeBublitz/Noite-Carmesim/actions/workflows/ci.yml/badge.svg)](https://github.com/JorgeBublitz/Noite-Carmesim/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](./LICENSE)

---

## Visão Geral

**Noite Carmesim** é um jogo presencial (*pass-and-play*) de dedução social desenvolvido em **Kotlin nativo para Android**, inspirado na estética gótica clássica de *Drácula*. A arquitetura separa rigorosamente o **motor determinístico de jogo** (`game/engine/`) da interface **Jetpack Compose** (`ui/`) e da persistência local com **Room** (`data/local/`), garantindo testabilidade unitária de todas as regras de noite, papéis, distribuição e condições de vitória.

---

## Arquitetura e Módulos

```text
app/src/main/java/com/jogodeducao/app/
├── data/local/          # Persistência Room (AppDatabase, SavedPlayerEntity/Dao, PlayerLibraryRepository)
├── game/
│   ├── engine/
│   │   ├── setup/       # MatchSetupGenerator (sorteio balanceado e validação de limites)
│   │   ├── phases/      # NightResolver (resolução determinística das ações noturnas)
│   │   └── victory/     # VictoryChecker (condições de vitória: Vila, Antagonistas, Neutro)
│   ├── shared/          # Modelos imutáveis (PlayerState, RoleDefinition, NightModels, Faction)
│   └── themes/dracula/  # Catálogo de papéis góticos (Drácula, Servo, Vidente, Alquimista, Feiticeira, Inquisidor, Viajante do Tempo, Bobo)
└── ui/
    ├── screens/         # SetupWizardScreens, GameFlowScreens, SetupViewModel, MatchViewModel
    ├── components/      # GothicRoleIcons, PlayerAvatar, RoleVisuals, SoundEffects
    └── theme/           # Paleta gótica escura e tipografia
```

---

## Qualidade & Testes Automatizados (JUnit)

O motor de regras é verificado por **5 suítes de testes unitários** executadas automaticamente no GitHub Actions:

- `DraculaRolesRulesTest.kt` — Regras individuais de papéis (proteção, investigação, poções, relíquia, reversão).
- `NightAndVictoryEngineTest.kt` — Resolução determinística da fase noturna e verificação de vitória.
- `MatchSetupAndRandomizerTest.kt` — Restrições de composição (mínimo 5 jogadores, teto de 3 antagonistas, máx. 1 Drácula).
- `RoleDistributionFlowTest.kt` — Fluxo completo de distribuição e revelação de cartas.
- `FoundationSanityTest.kt` — Invariantes estruturais do domínio.

---

## Como Executar

### Pré-requisitos
- Android Studio (Koala ou superior) com JDK 17+ e Android SDK.

### Comandos
```bash
git clone https://github.com/JorgeBublitz/Noite-Carmesim.git
cd Noite-Carmesim

# Executar testes unitários do motor de regras
./gradlew testDebugUnitTest

# Compilar APK de debug
./gradlew assembleDebug
```

Consulte também o documento de design em [docs/GDD_MVP.md](./docs/GDD_MVP.md).

---

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](./LICENSE) para mais detalhes.

