# ADR 0002 — Preservar ordem da roda no *Morador da Casa* sem vazar identidade

- **Status:** Aceita
- **Contexto:** O *Morador da Casa* recebe um visitante à noite e decide abrir ou recusar a porta (`NightAction.HostDoorDecision`). Uma tentativa inicial de colocar o *Morador* sempre por último na fila noturna para saber antes quem o atacou gerou um problema grave de UX em *pass-and-play*: ao pular o assento dele e chamá-lo no final da noite, os demais jogadores na roda descobriam quem era o *Morador da Casa*.
- **Decisão:** Manter a passagem do aparelho estritamente na ordem física da roda no `MatchViewModel`, coletando `HostDoorDecision(actorId, visitorId, accepted)` no turno normal do jogador e cruzando os alvos reais de Vampiros/Assassinos apenas na resolução em `NightResolver.resolve`. Quando um atacante (exceto *Carrasco Sombrio*) mira o *Morador* e ele abre a porta para um visitante inocente, apenas o visitante morre na noite — preservando o sigilo e criando dúvida estratégica na mesa.
- **Alternativas descartadas:**
  - *Reordenar a fila de entrega do celular por prioridade de classe:* entrega a classe pela ordem em que o aparelho circula na roda.
  - *Matar apenas o Morador sem consequência ao visitante:* reduzia a tensão social e não punia a abertura imprudente da porta quando havia um ataque paralelo.
- **Consequências:**
  - Nenhuma classe pode ser inferida pela ordem em que o celular passa na mão dos jogadores.
  - Regras de interação noturna ficam concentradas e testadas em `DraculaRolesRulesTest.kt` e `NightAndVictoryEngineTest.kt`.
