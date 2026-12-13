# Design System — VerdeHubSkills

Versão 1.0 — 10/12/2026. Tela padrão: branca (claro), com botão "Modo escuro" no topo de cada tela.

## 1. Princípios
1. Clareza antes de enfeite: o dado que decide é o Skill Match, em %.
2. Prova antes de promessa: evidência validada sempre visível, ao lado do número.
3. Sem viés na primeira triagem: código, cidade e evidência — nunca nome, foto ou gênero.
4. Uma ação por tela: cada tela tem um botão principal só.
5. O mesmo verde, em todo lugar: um verde principal, um azul de apoio, um âmbar de aviso.

## 2. Cores — modo claro (padrão)
| Token | Hex | Uso |
|---|---|---|
| `--verde-700` | `#15803D` | Texto de destaque, links, ícones |
| `--verde-600` | `#16A34A` | Botão principal, fundo de destaque |
| `--verde-500` | `#22C55E` | Gráficos, progresso |
| `--verde-100` | `#DCFCE7` | Fundo de badge Aprovado / sucesso |
| `--verde-900` | `#14532D` | Texto sobre verde claro |
| `--azul-600` | `#0284C7` | Informação, link secundário |
| `--ambar-600` | `#D97706` | Aviso, Pendente |
| `--vermelho-600` | `#DC2626` | Erro, Reprovado |
| `--fundo` | `#FFFFFF` | Fundo da página |
| `--superficie` | `#F8FAFC` | Fundo de card, tabela |
| `--borda` | `#E2E8F0` | Borda de card, input, tabela |
| `--texto` | `#0F172A` | Texto principal |
| `--texto-secundario` | `#64748B` | Texto secundário, legenda |

## 3. Cores — modo escuro
| Token | Hex | Uso |
|---|---|---|
| `--fundo` | `#0F172A` | Fundo da página |
| `--superficie` | `#1E293B` | Fundo de card |
| `--borda` | `#334155` | Borda |
| `--texto` | `#F1F5F9` | Texto principal |
| `--texto-secundario` | `#94A3B8` | Texto secundário |
| `--verde-600` | `#22C55E` | Botão principal |
| `--verde-400` | `#4ADE80` | Destaque, ícones |
| `--verde-100` | `#14532D` | Fundo de badge Aprovado |
| `--azul-400` | `#38BDF8` | Informação |
| `--ambar-400` | `#FBBF24` | Aviso |

O botão "Modo escuro" fica no topo de cada tela, à direita do header. Troca claro ↔ escuro e mantém a escolha.

## 4. Tipografia
Família: **Inter**, fallback `system-ui, -apple-system, "Segoe UI", sans-serif`. Títulos em negrito, texto em regular.
| Estilo | Tamanho / Altura | Peso | Uso |
|---|---|---|---|
| Display | 28px / 34px | 700 | Título da landing |
| H1 | 24px / 30px | 700 | Título da tela |
| H2 | 20px / 26px | 700 | Título de seção |
| H3 | 16px / 22px | 600 | Título de card |
| Corpo | 14px / 20px | 400 | Texto, tabela |
| Corpo grande | 16px / 24px | 400 | Texto de destaque |
| Legenda | 12px / 16px | 400 | Legenda, rodapé |
| Número grande | 32px / 36px | 700 | Skill Match, XP |

Não use mais que 2 pesos por tela. Não use caixa alta em texto corrido, só em rótulos curtos (ex.: "SKILL MATCH").

## 5. Espaçamento, raio e sombra
Escala: 4, 8, 12, 16, 24, 32, 48 px. Margem da página: 24 px no desktop, 16 px no mobile. Espaço entre seções: 32 px. Entre cards: 16 px. Dentro do card: 16 px.
- Raio: botão 8 px, card 12 px, badge 999 px (pílula), input 8 px.
- Sombra: card `0 1px 3px rgba(15,23,42,0.08)`; card em destaque `0 4px 12px rgba(15,23,42,0.10)`. Sem sombra no modo escuro, só borda.
- Borda: 1 px, cor `--borda`.

## 6. Componentes
### Botão principal
Fundo `--verde-600`, texto branco, 14px, peso 600, altura 40 px, padding 0 16 px, raio 8 px. Hover: `--verde-700`. Foco: contorno 2 px `--verde-500` a 2 px de distância. Desabilitado: fundo `#E2E8F0`, texto `#94A3B8`.
### Botão secundário
Fundo branco (ou transparente no escuro), borda 1 px `--borda`, texto `--texto`. Hover: fundo `--superficie`.
### Botão fantasma
Sem fundo, sem borda, texto `--verde-700`. Uso: "Ver detalhes", "Voltar".
### Card
Fundo `--superficie` ou branco, borda 1 px, raio 12 px, padding 16 px. Título H3, legenda em `--texto-secundario`.
### Badge
Pílula, 12px, peso 600, padding 2 px 8 px. Aprovado: fundo `--verde-100`, texto `--verde-900`. Pendente: fundo `#FEF3C7`, texto `#92400E`. Ativa: fundo `#DBEAFE`, texto `#1E40AF`. Erro: fundo `#FEE2E2`, texto `#991B1B`.
### Input
Altura 40 px, borda 1 px `--borda`, raio 8 px, padding 0 12 px, fundo branco. Foco: borda `--verde-600` + contorno 2 px `#BBF7D0`. Erro: borda `--vermelho-600`, mensagem em vermelho, 12px.
### Tabela de ranking
Cabeçalho em `--texto-secundario`, 12px, maiúsculas. Linha: 48 px de altura, borda inferior 1 px. Posição em negrito, código do talento em `--verde-700`, match em negrito 16px. Primeira linha com fundo `--verde-100` claro.
### Kanban de entrevistas
3 colunas: Aguardando, Confirmada, Concluída / Contratada. Coluna com fundo `--superficie`, raio 12 px. Card da entrevista com código, vaga e data.
### Header
Altura 64 px, fundo branco, borda inferior 1 px. Logo "VerdeHubSkills" em verde, 18px, peso 700. À direita: navegação e o botão "Modo escuro".

## 7. Telas
- **Landing:** display 28px, botão principal "Ver vagas", 3 cards de trilha, selo "Qualquer cidade · Qualquer empresa".
- **Painel do Talento:** XP grande, barra de progresso verde, lista de desafios com status.
- **Arena de Desafios:** cards de desafio com XP (+25 / +35 / +50) e badge de status.
- **Vagas e Ranking:** tabela de ranking, sem nome, foto ou gênero na triagem.
- **Triagem às cegas:** só código, cidade, XP, competências e entregas com URL.

## 8. Acessibilidade
Contraste mínimo 4.5:1 para texto, 3:1 para texto grande. Foco sempre visível. Não use cor sozinha para dizer o status: sempre texto + cor (ex.: badge "Aprovado", não só um ponto verde). Botão mínimo 40 px de altura. Texto mínimo 12 px.

## 9. O que não fazer
- Não usar outro verde como principal.
- Não usar Petrobras, Instituto Eldorado ou qualquer parceria no header.
- Não usar Canoas e Esteio como foco ou filtro padrão. Filtro padrão: "Todas as cidades".
- Não mostrar nome, foto ou gênero na triagem às cegas.
- Não usar fundo escuro como padrão. Padrão é branco, com botão para modo escuro.
- Não inventar número grande de usuários. Dados de demonstração são rotulados como demonstração.
