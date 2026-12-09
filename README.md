<p align="center"><img src="./assets/banner_em.svg" alt="Entre Máscaras — Dedução Social Presencial (Android)" width="100%" /></p>

# Entre Máscaras

> **Jogo presencial (*pass-and-play*) de dedução social em um único celular, desenvolvido em Kotlin nativo + Jetpack Compose + Room, com motor determinístico de regras e múltiplos universos temáticos (estreando com *Noite Carmesim: Drácula*).**

[![CI](https://github.com/JorgeBublitz/Noite-Carmesim/actions/workflows/ci.yml/badge.svg)](https://github.com/JorgeBublitz/Noite-Carmesim/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Classes](https://img.shields.io/badge/Classes-36%20(32%20%2B%204%20P%C3%B3s--Morte)-E11D48)](./app/src/main/java/com/jogodeducao/app/game/themes/dracula/DraculaThemeRoles.kt)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](./LICENSE)

---

## Case em 5 frases

1. **Problema:** Jogos presenciais de dedução social dependem de um narrador fora da partida, e regras complexas costumam quebrar em interações de borda quando ficam acopladas à tela.
2. **Solução:** Construí um motor determinístico em Kotlin puro (`NightResolver` + `VictoryChecker` + `MatchSetupGenerator`) com UI reativa em Jetpack Compose e persistência offline via Room para rodar tudo em um único celular (*pass-and-play*).
3. **Decisão-chave:** Separei a ordem física da roda (passagem do aparelho sem vazar classes) da ordem lógica de resolução noturna (`HostDoorDecision`, bloqueios silenciosos, veneno retardado, fogo e pós-morte), documentada em [docs/decisoes/](./docs/decisoes/).
4. **Prova real de qualidade:** **6 suítes JUnit** no GitHub Actions validam invariantes, distribuição e **8 simulações completas** cobrindo todas as **36 classes**, além de validação em dispositivo físico.
5. **Próximo passo natural:** Expandir o catálogo de temas (*Velho Oeste* / *Personalizado*) sobre o mesmo motor sem alterar a camada de regras.

---

## Visão Geral

**Entre Máscaras** dispensa narrador externo fixo: o próprio aparelho conduz a passagem de turnos na roda com telas cegas (*Pass-the-Phone*), revelação segura de identidades, ações noturnas por prioridade, **Crônicas da Noite**, debate cronometrado e votação secreta.

A arquitetura separa rigorosamente o **motor determinístico de jogo** (`game/engine/`) da interface **Jetpack Compose** (`ui/`) e da persistência local com **Room** (`data/local/`), permitindo simular partidas completas em testes JUnit sem depender de UI.

---

## Telas do App

<p align="center">
  <img src="./assets/demo.gif" alt="Demonstração em vídeo — Pass-the-Phone e Revelação de Funções" width="24%" />
  <img src="./assets/screenshots/01_home.png" alt="Tela Inicial — Entre Máscaras" width="18%" />
  <img src="./assets/screenshots/02_funcoes.png" alt="Catálogo de 32 Classes + 4 Pós-Morte" width="18%" />
  <img src="./assets/screenshots/03_revelacao.png" alt="Revelação de Função" width="18%" />
  <img src="./assets/screenshots/04_noite.png" alt="Ação Noturna" width="18%" />
</p>

---

## Destaques e Mecânicas

| Recurso | Como funciona |
| :--- | :--- |
| **4 Facções & 36 Classes** | **32 classes iniciais** + **4 classes pós-morte** (*Morte*, *Anjo*, *Renascido*, *Morto*), com ícones vetoriais próprios (`game-icons` / custom VectorDrawables). |
| **Máscaras para Blefe (Drácula)** | Na Noite 1, o Drácula recebe de **0 a 3 classes da Vila fora de jogo** para usar como blefe — podendo vir com descrições reais ou trocadas para testar sua atenção (ou *"Sem ajuda"*). |
| **Sistema Pós-Morte Dinâmico** | Se houver quem possa reviver (*Médium do Cemitério*), mortos não ressuscitados participam de um sorteio noturno (50% de chance) para assumir *Morte*, *Anjo*, *Renascido* ou *Morto*. |
| **12 Presságios da Lua** | Eventos globais sorteados a partir da 2ª noite que alteram regras da noite ou votação (*Lua Protetora*, *Sombras Inquietas*, *Ecos do Além*, *Tempestade Arcana*, *Eclipse de Sangue*, etc.). |
| **Voto Fantasma & Eventos de Empate** | Jogadores eliminados guardam 1 voto final para influenciar a urna; empates disparam eventos aleatórios (*Absolvição*, *Roleta das Sombras*, *Julgamento do Silêncio* ou *Desempate do Burgomestre*). |
| **Adivinho Sombrio na Votação** | Aposta a classe exata de um suspeito durante a urna: se acertar, abate o alvo na hora; se errar, morre exposto. |
| **Crônicas & Morte Especial por Fogo** | Relatório matinal com níveis de evidência e selo especial **`🔥 INCINERADO PELO FOGO`** para vítimas do *Incendiário da Cripta*. |
| **Biblioteca & Placar Offline (Room)** | Salva jogadores, fotos, biblioteca reutilizável e histórico de vitórias localmente no aparelho. |

---

## As 4 Facções (Universo *Noite Carmesim: Drácula*)

- **Vampiros:** *Drácula*, *Cria de Sangue*, *Condessa Carmilla*, *Gárgula de Pedra* (+ *Morte* no pós-morte).
- **Assassinos (vitórias individuais):** *Ceifador da Foice*, *Fera da Lua Rubra*, *Alquimista da Peste*, *Carrasco Sombrio*, *Adivinho Sombrio*.
- **Vila:** *Sineiro da Catedral*, *Alquimista*, *Ilusionista*, *Escudeiro Leal*, *Caçador de Relíquias*, *Caçador de Vampiros*, *Bruxa do Grimório*, *Guardião do Relógio*, *Forjador de Almas*, *Vulto das Máscaras*, *Detetive da Cripta*, *Vingador*, *Morador da Casa*, *Diva da Ópera*, *Oráculo da Lua*, *Burgomestre*, *Sacerdote da Capela*, *Médium do Cemitério*, *Camponês da Vila* (+ *Anjo* no pós-morte).
- **Especiais:** *Arauto da Loucura*, *Incendiário da Cripta*, *Caçador de Recompensas*, *Ladrão de Túmulos* (+ *Renascido* e *Morto* no pós-morte).

---

## Arquitetura e Módulos

```text
app/src/main/java/com/jogodeducao/app/
├── data/local/          # Persistência Room (AppDatabase, SavedPlayerEntity/Dao, MatchScoreDao)
├── game/
│   ├── engine/
│   │   ├── setup/       # MatchSetupGenerator (sorteio balanceado e validação de limites)
│   │   ├── phases/      # NightResolver (resolução determinística por prioridade noturna)
│   │   └── victory/     # VictoryChecker (condições de vitória por facção e individuais)
│   ├── shared/          # Modelos imutáveis (PlayerState, RoleDefinition, NightModels, MoonOmen)
│   └── themes/dracula/  # Catálogo completo das 32 classes iniciais + 4 classes pós-morte
└── ui/
    ├── screens/         # SetupWizardScreens, GameFlowScreens, SetupViewModel, MatchViewModel
    ├── components/      # GothicRoleIcons, PlayerAvatar, RoleVisuals, SoundEffects
    └── theme/           # Paleta escura gótica e tipografia
```

---

## Qualidade & Testes Automatizados (JUnit)

O motor de regras e o fluxo completo de partidas são verificados por **6 suítes de testes unitários** executadas automaticamente no GitHub Actions:

- `FullMatchSimulationTest.kt` — **8 simulações de partidas completas** cobrindo **todas as 36 classes** (com verificação tela a tela nos Jogos 1 e 2).
- `DraculaRolesRulesTest.kt` — Regras individuais, prioridades noturnas, sorteio pós-morte, *Morador da Casa* e condições de vitória.
- `NightAndVictoryEngineTest.kt` — Resolução determinística da fase noturna, proteções, espelho, venenos, fogo e vitória.
- `MatchSetupAndRandomizerTest.kt` — Restrições de composição (mínimo 5 jogadores, teto de Vampiros, modo aleatório e manual).
- `RoleDistributionFlowTest.kt` — Fluxo de distribuição e revelação inicial de cartas.
- `FoundationSanityTest.kt` — Invariantes estruturais do domínio.

---

## Como Executar

### Pré-requisitos
- Android Studio (Koala ou superior) com JDK 17+ e Android SDK.

### Comandos
```bash
git clone https://github.com/JorgeBublitz/Noite-Carmesim.git
cd Noite-Carmesim

# Executar todas as 6 suítes de testes unitários
./gradlew testDebugUnitTest

# Compilar APK de debug
./gradlew assembleDebug
```

Consulte também o documento de design em [docs/GDD_MVP.md](./docs/GDD_MVP.md) e os registros de decisão arquitetural:
- [ADR 0001 — Motor determinístico desacoplado da UI](./docs/decisoes/0001-motor-deterministico-offline.md)
- [ADR 0002 — Preservar ordem da roda no Morador da Casa sem vazar identidade](./docs/decisoes/0002-morador-sem-vazar-ordem.md)

---

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](./LICENSE) para mais detalhes.
