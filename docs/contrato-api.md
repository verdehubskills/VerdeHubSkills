# Contrato de API — VerdeHubSkills

Não crie endpoint novo, não mude nome de campo e não mude o formato de resposta sem decisão da equipe.

## Base e formato

- Back-end Java com Spring Boot, porta 8080
- REST, JSON, UTF-8
- Respostas de sucesso: `200 OK`
- Erros: `404` quando o recurso não existe, `500` em erro interno. Mensagem de erro em JSON, sem expor stack trace.
- Pacote Java da versão 2: `com.verdehubskills.api`
- Banco: PostgreSQL, `localhost:5432/verdehubskills`

## Endpoints — 5, exatamente estes

### 1. `GET /actuator/health` — saúde da API
Resposta 200:
```json
{"status": "UP"}
```
Primeiro teste de integração. Se não responder UP, o back não está no ar.

### 2. `GET /api/talentos/{id}` — perfil e competências validadas
Parâmetro: `id` é o id numérico do talento no banco (ex.: `1`, `2`, `3`), não o código `#087`.

Resposta 200, exemplo do talento #087:
```json
{
  "id": 1,
  "codigo": "TALENTO-#087",
  "nome": "Mariana Machado",
  "municipio": "Canoas",
  "xp": 290,
  "nivel": 3,
  "competencias": [
    {"nome": "Organização", "proficiencia": 95, "validada": true},
    {"nome": "Comunicação", "proficiencia": 96, "validada": true}
  ]
}
```
Só devolve competências com `validada = true`. 404 se o id não existir.

### 3. `GET /api/desafios` — lista de micro-desafios
Resposta 200:
```json
[
  {"id": 101, "trilhaId": 2, "titulo": "Auditoria Básica de Consumo Solar", "nivel": 1, "xpRecompensa": 25},
  {"id": 102, "trilhaId": 1, "titulo": "Mapeie o impacto ambiental", "nivel": 2, "xpRecompensa": 35},
  {"id": 103, "trilhaId": 1, "titulo": "Crie um painel de indicadores ESG", "nivel": 3, "xpRecompensa": 50}
]
```
Campos obrigatórios: `id`, `trilhaId`, `titulo`, `xpRecompensa`. Não invente desafio novo.

### 4. `GET /api/vagas` — vagas abertas com requisitos
Resposta 200:
```json
[
  {"id": 10, "titulo": "Técnico em Eficiência Energética & Solar", "empresa": "Nexo Tecnologia & Sustentabilidade", "municipio": "Canoas", "modalidade": "híbrido", "status": "ativa"},
  {"id": 11, "titulo": "Assistente de Dados & Sustentabilidade", "empresa": "Raiz Circular", "municipio": "Esteio", "modalidade": "presencial", "status": "ativa"}
]
```
Só devolve vagas com `status = "ativa"`.

### 5. `GET /api/ranking?vaga={id}` — ranking por Skill Match, sem dados pessoais
Parâmetro obrigatório: `vaga` é o id da vaga (ex.: `?vaga=10`).

Resposta 200, exemplo da vaga 10:
```json
[
  {"posicao": 1, "codigo": "TALENTO-#087", "municipio": "Canoas", "xp": 290, "match": 95.5},
  {"posicao": 2, "codigo": "TALENTO-#042", "municipio": "Canoas", "xp": 350, "match": 86.7},
  {"posicao": 3, "codigo": "TALENTO-#115", "municipio": "Esteio", "xp": 410, "match": 86.5}
]
```
Este endpoint **nunca** devolve `nome`, `foto`, `genero` ou `cep`. Só `codigo`, `municipio`, `xp` e `match`.
Cálculo do `match`: média das proficiências validadas (RN-05). Ordenado do maior para o menor.

## Banco de dados — 9 tabelas

`talentos`, `competencias`, `talento_competencias`, `trilhas`, `desafios`, `vagas`, `vagas_competencias`, `submissoes`, `solicitacoes_entrevista`.

- `talentos`: id, codigo, nome, municipio, xp, nivel
- `competencias`: id, nome, categoria (Tecnica / Verde / Socio-emocional)
- `talento_competencias`: talento_id, competencia_id, proficiencia (0-100), validada (boolean)
- `trilhas`: id, titulo, area
- `desafios`: id, trilha_id, titulo, nivel, xp_recompensa, descricao
- `vagas`: id, titulo, empresa, municipio, modalidade, status
- `vagas_competencias`: vaga_id, competencia_id, peso_exigido (usado só no próximo passo, não no cálculo atual)
- `submissoes`: id, talento_id, desafio_id, url_entrega, status (Pendente / Aprovado)
- `solicitacoes_entrevista`: id, vaga_id, talento_id, status, desbloqueado_em

## Arquitetura

Front (React.js) chama a API REST por HTTP/JSON. O front **nunca** fala direto com o banco. Back (Java / Spring Boot, JPA) fala com o PostgreSQL.

Fluxo completo, em 6 passos: 1. Trilha → 2. Desafio → 3. Validação → 4. Skill Match → 5. Triagem às cegas → 6. Entrevista (Kanban: Aguardando, Confirmada, Concluída / Contratada).

## Estado atual

- O back-end da versão 2 já tem os 5 endpoints implementados, com 33 arquivos Java, pacote `com.verdehubskills.api`.
- A compilação **não foi verificada**. Não afirme que compila ou que o demo funciona antes do teste da sexta, 11/12, passar (health UP + 5 endpoints respondendo).
- O front-end da versão 2 é só o protótipo HTML, não um app React. React é o alvo, HTML adaptado é aceito para o MVP.
