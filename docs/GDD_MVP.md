# GDD Inicial — MVP (Fase 1)

> Documento vivo com as decisões consolidadas para o MVP antes da implementação das telas e do motor determinístico.

---

## 1. Universo Temático e Direção
* **Tema:** Fantasia gótica sombria — **Vila próxima ao Castelo do Drácula** (vampiros, caçadores, alquimistas, relíquias e criaturas da noite).
* **Originalidade:** Ambientação e mecânicas inspiradas no clima gótico clássico de *Drácula / Castlevania*, utilizando **nomes em domínio público ou originais** para evitar conflitos de marca/direitos autorais.

---

## 2. Jogadores, Composição e Aleatorização
* **Mínimo de jogadores:** 5.
* **Máximo de jogadores:** Sem teto rígido no cadastro.
* **Seleção de papéis:**
  * O organizador pode **ativar e desativar** cada classe manualmente.
  * Modo **aleatório** sorteia os papéis respeitando as classes ativadas e os limites da partida.
* **Limite de Antagonistas:**
  * Máximo de **3 antagonistas** por partida.
  * **Drácula:** no máximo **1** por partida.
  * As vagas restantes de antagonista (até o limite de 3) podem ser preenchidas por **Servos / Criaturas** habilitadas.

---

## 3. Primeiro Corte Jogável do MVP (Núcleo de Papéis)
*Baseado nas mecânicas das 46 funções de referência, começamos com um núcleo enxuto para validar o loop completo (Noite -> Resolução -> Crônicas da Noite -> Dia -> Votação) antes de liberar o restante do catálogo em pacotes.*

| Papel (Tema Gótico) | Facção | Limite | Mecânica adaptada |
| :--- | :--- | :---: | :--- |
| **Drácula** | Antagonista | Máx. 1 | Escolhe uma vítima à noite junto com seus servos; pode ter habilidade de conversão (respeitando teto de 3 antagonistas). |
| **Servo Vampiro** | Antagonista | Até 2 | Age à noite em conjunto com o Drácula para eliminar um alvo. |
| **Aldeão** | Vila | Variável | Completa as vagas; participa da discussão e votação diurna. |
| **Vidente / Oráculo** | Vila | 1 | Toda noite investiga um jogador para descobrir sua função (gera pista privada nas *Crônicas*). |
| **Alquimista** | Vila | 1 | Protege um jogador contra ataques naquela noite (não pode repetir o mesmo alvo em noites seguidas). |
| **Feiticeira** | Vila | 1 | Possui poções limitadas (salvar, eliminar ou pular a ação). |
| **Inquisidor / Caçador** | Vila | 1 | Pode usar relíquia sagrada 1x na partida: elimina se o alvo for antagonista; se errar, o Inquisidor morre. |
| **Viajante do Tempo** | Vila | 1 | Uso limitado: pode reverter um assassinato ou transformação ocorrida na rodada. |
| **Bobo Amaldiçoado** | Neutro | 1 | Vence se conseguir ser eliminado pela vila na votação do dia. |

*(Expansão futura planejada para os próximos lotes: Detetive, Vidente de Aura, Guarda-costas, Prefeito, Vingador, Médium, Pistoleiro, Líder da Seita, Assassino Solo, Cupido, Criaturas/Monstros extras como Ceifador, Lobisomem, Medusa, etc.)*

---

## 4. Regras de Dia e Votação
* **Empate na votação:** **Ninguém é eliminado**.
* **Crônicas da Noite:** Transformam os eventos resolvidos da rodada em *Fatos confirmados*, *Evidências parciais* e *Interpretações incertas*, respeitando a Regra de Confiança (sem inventar falsidades aleatórias).
