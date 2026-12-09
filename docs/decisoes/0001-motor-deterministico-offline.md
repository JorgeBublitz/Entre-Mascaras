# ADR 0001 — Motor determinístico desacoplado da UI (Kotlin puro + Room offline)

- **Status:** Aceita
- **Contexto:** O *Entre Máscaras* é um jogo presencial (*pass-and-play*) em um único celular, com **36 classes** (32 iniciais + 4 pós-morte), **12 Presságios da Lua**, bloqueios de ação/voto, veneno retardado, fogo, espelho e condições de vitória por facção ou individuais. Se a lógica ficasse dentro dos `ViewModel`s ou telas Compose, testar interações entre múltiplas noites e classes exigiria emulador e seria frágil.
- **Decisão:** Isolar todo o cálculo de regras em `game/engine/` (`MatchSetupGenerator`, `NightResolver.resolve`, `VictoryChecker`) usando modelos imutáveis em `game/shared/models/` e semente `Random` injetável, mantendo a persistência de jogadores e placar no `Room` (`data/local/AppDatabase`).
- **Alternativas descartadas:**
  - *Regras acopladas ao `MatchViewModel` / Compose:* inviabilizaria simular partidas completas em milissegundos no CI.
  - *Backend online obrigatório:* quebraria o caso de uso principal (rodas presenciais sem internet ou conta).
- **Consequências:**
  - As **6 suítes JUnit** (incluindo `FullMatchSimulationTest` com 8 partidas completas cobrindo 36/36 classes) rodam em segundos no GitHub Actions (`./gradlew testDebugUnitTest`).
  - Novos universos temáticos além de *Noite Carmesim: Drácula* podem reutilizar o mesmo motor trocando apenas o catálogo de classes em `game/themes/`.
