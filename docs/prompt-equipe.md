# PROMPT DA EQUIPE — VerdeHubSkills 

> Copie este prompt inteiro para uma nova conversa com o Muse, ou para o seu assistente de IA, sempre que for trabalhar no projeto. Se surgir qualquer dúvida, a resposta deve ser baseada nas regras de negócio, no contrato de API e nos dados abaixo — não invente dados, nomes, parcerias ou números novos.

## 1. O que é o projeto

VerdeHubSkills é uma plataforma de empregabilidade verde e digital, para **qualquer empresa, em qualquer cidade**. Canoas e Esteio (RS) são apenas o piloto e a origem dos dados do seed, **não** são o limite do mercado. Não use Canoas e Esteio como foco da plataforma, nem como slogan.

O jovem talento aprende em trilhas curtas, faz um micro-desafio prático, tem a entrega validada e vira uma competência comprovada no perfil. A empresa publica a vaga com as competências exigidas e recebe um ranking por Skill Match, com triagem inicial às cegas.

**Nome:** VerdeHubSkills. Nome final decidido em 10/12/2026, sem alteração. 
## 2. Regras de negócio — completas, não negociáveis

A IA que receber este prompt já sabe estas regras. Use-as como fonte da verdade. Se uma sugestão contrariar uma regra abaixo, a regra vence.

### RN-01 — Prova prática, não currículo
Nenhum talento entra no ranking só por currículo. Só entra competência validada por entrega aprovada em um micro-desafio. Currículo, foto e texto livre não geram proficiência.

### RN-02 — Validação hoje é manual
Uma submissão nasce com status `Pendente`. Um mentor valida e muda para `Aprovado` ou mantém pendente. Não existe validação automática por IA no MVP. Não afirme que existe.

### RN-03 — Submissão aprovada vira competência comprovada
Quando a submissão é aprovada, a competência do desafio vira `TalentoCompetencia` com `validada = true` e `proficiencia` de 0 a 100. Submissão pendente não gera competência validada e não conta no match.

### RN-04 — XP por desafio
Cada desafio tem XP fixo, dado na conclusão aprovada: 101 = +25 XP, 102 = +35 XP, 103 = +50 XP. XP é soma das entregas aprovadas, não é nota. Não invente XP de outros desafios.

### RN-05 — Skill Match hoje é a média das proficiências validadas
`Skill Match = média das proficiências validadas do talento` (0 a 100, em %). Exemplo: Mariana, Organização 95 e Comunicação 96, média 95,5%. Não afirme que é ponderado pelo peso exigido da vaga. A ponderação por `peso_exigido` da tabela `vagas_competencias` é o próximo passo, não o estado atual. O cálculo atual no `queries.sql` também é essa média simples, ignorando vaga e peso.

### RN-06 — Ranking
O ranking de uma vaga ordena os talentos por Skill Match, do maior para o menor. Empate não está definido no seed — não invente regra de desempate. Top 3 da vaga 10: #087 95,5%, #042 86,7%, #115 86,5%. Média do top 3: 89,6%.

### RN-07 — Triagem às cegas
Na primeira triagem, o recrutador vê apenas: código do talento (ex.: `TALENTO-#087`), cidade, XP, competências validadas com proficiência e entregas dos desafios (com URL). Ele **não** vê: nome, foto, gênero, CEP, idade, escola ou endereço. Nenhum endpoint de ranking pode devolver nome, foto ou gênero.

### RN-08 — Desbloqueio do nome
O nome só é desbloqueado quando a entrevista é solicitada (`SolicitacaoEntrevista`). Antes disso, só o código. Depois da solicitação, o status vai para o Kanban: Aguardando agendamento → Confirmada → Concluída / Contratada.

### RN-09 — Transparência de status
O talento sempre sabe o status da submissão: `Pendente` ou `Aprovado`. O recrutador sempre vê o match em % e as evidências. Nunca esconda o status ou mostre um match sem evidência.

### RN-10 — Trilhas e desafios
Uma trilha tem vários desafios (1-N). Um desafio pertence a uma única trilha. Um talento pode fazer vários desafios, um por submissão. Trilhas do piloto: 1. Tecnologia para um Futuro Sustentável; 2. Eficiência Energética & Solar; 3. Comunicação e Resolução de Problemas.

### RN-11 — Vagas
Uma vaga tem título, empresa, cidade, modalidade (presencial, híbrido ou remoto) e status (ativa ou não). Uma vaga exige várias competências (`vagas_competencias`, com `peso_exigido`). Vagas do seed: 10 e 11, ambas ativas.

### RN-12 — Escopo genérico
A plataforma é para qualquer empresa, em qualquer cidade. Canoas e Esteio (RS) são apenas o piloto e a origem dos dados do seed, **não** são o limite do mercado. Não use Canoas e Esteio como foco, slogan ou filtro padrão. Filtro padrão de cidade: "Todas as cidades".

### RN-13 — Sem parceria inventada
Não existe parceria formal com Petrobras, Instituto Eldorado ou qualquer outra empresa. Não cite nenhuma parceria. Empresas de exemplo no seed: Nexo Tecnologia & Sustentabilidade (vaga 10) e Raiz Circular (vaga 11).

### RN-14 — Todos os talentos do seed e do MVP são fictícios
O seed tem 3 talentos (seção 3), mas **ninguém é um usuário real**. Os 3 são personas fictícias de demonstração, com os nomes da equipe usados só como exemplo no pitch: Mariana Machado, Andrey Gomes Goulart e Ronaldo Silva. Não afirme que são usuários reais da plataforma, nem que se cadastraram.
Para o MVP parecer mais completo na demonstração, o dataset de demonstração tem **20 talentos por estado**. Esses 20 por estado também são **fictícios, gerados para demonstração**, e devem ser rotulados como demonstração em todas as telas, no pitch e no README. Nunca afirme que são usuários reais.
Os 3 talentos do seed continuam no topo do ranking e são os do pitch: #087 95,5%, #042 86,7%, #115 86,5%. Os outros 17 por estado são talentos gerados, com código, cidade, XP e competências plausíveis, sem nome de pessoa real, e com match abaixo do top 3, para não mudar o ranking do pitch.
Se um estado não tiver os 20 gerados ainda, mostre só os que existem e diga que é demonstração. Não invente vaga ou empresa nova para esses talentos gerados: use as vagas 10 e 11 do seed.

### RN-15 — O que é "pronto"
"Pronto" significa: fluxo completo e funcional (trilha → desafio → validação → match → triagem às cegas → entrevista), com front chamando a API e back falando com o banco. "Pronto" não significa todas as funções imagináveis, nem 100% dos testes.

## 3. Dados do seed — usar exatamente estes números

**Talentos (3):**
- #087 Mariana Machado — 290 XP — Organização 95, Comunicação 96 — média 95,5%
- #042 Andrey Gomes Goulart — 350 XP — Resolução de Problemas 90, Eficiência Energética 88, Análise de Dados 82 — média 86,7%
- #115 Ronaldo Silva — 410 XP — Automação 89, Energia Solar 84 — média 86,5%

**Ranking (vaga 10):** 1º #087 95,5% | 2º #042 86,7% | 3º #115 86,5% | média do top 3: 89,6%

**Vagas de exemplo do seed original (o dataset atual tem 20, ids 10 a 29):**
- 10 — Técnico em Eficiência Energética & Solar — Nexo Tecnologia & Sustentabilidade — híbrido
- 11 — Assistente de Dados & Sustentabilidade — Raiz Circular — presencial

**Trilhas de exemplo do seed original (o dataset atual tem 14):**
1. Tecnologia para um Futuro Sustentável
2. Eficiência Energética & Solar
3. Comunicação e Resolução de Problemas

**Desafios (3):**
- 101 — Auditoria Básica de Consumo Solar — +25 XP — aprovado
- 102 — Mapeie o impacto ambiental — +35 XP
- 103 — Crie um painel de indicadores ESG — +50 XP

**Outros números do seed:** 2 submissões registradas. 1 solicitação de entrevista (vaga 10, TALENTO-#042).

**Exemplo do pitch:** Mariana faz o desafio 102, tem a entrega validada e chega a 95,5% de match na vaga 10, com triagem às cegas no meio.

## 4. Contrato de API — completo, para a IA já saber

A IA que receber este prompt já sabe este contrato. Não crie endpoint novo, não mude nome de campo e não mude o formato de resposta sem decisão da equipe.

### 4.1 Base e formato
- Base: back-end Java com Spring Boot, porta 8080. Front-end em React.js (para o MVP até domingo, o protótipo HTML adaptado é aceito, desde que chame a API ou use o JSON do seed como mock).
- Formato: REST, JSON, UTF-8. Todas as respostas de sucesso são `200 OK`, exceto erro.
- Erros: `404` quando o recurso não existe (ex.: talento inexistente), `500` em erro interno. Mensagem de erro em JSON, sem expor stack trace.
- Pacote Java da versão 2: `com.verdehubskills.api`. Banco: PostgreSQL, `localhost:5432/verdehubskills`.

### 4.2 Endpoints — 5, exatamente estes

**1. `GET /actuator/health` — saúde da API**
- Resposta 200: `{"status": "UP"}`
- Uso: primeiro teste de integração. Se não responder UP, o back não está no ar.

**2. `GET /api/talentos/{id}` — perfil e competências validadas**
- Parâmetro: `id` é o id numérico do talento no banco (ex.: `1`, `2`, `3`), não o código `#087`.
- Resposta 200, exemplo do talento #087:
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
- Regra: só devolve competências com `validada = true`. Competência não validada não aparece.
- 404 se o id não existir.

**3. `GET /api/desafios` — lista de micro-desafios**
- Resposta 200, exemplo:
```json
[
  {"id": 101, "trilhaId": 2, "titulo": "Auditoria Básica de Consumo Solar", "nivel": 1, "xpRecompensa": 25},
  {"id": 102, "trilhaId": 1, "titulo": "Mapeie o impacto ambiental", "nivel": 2, "xpRecompensa": 35},
  {"id": 103, "trilhaId": 1, "titulo": "Crie um painel de indicadores ESG", "nivel": 3, "xpRecompensa": 50}
]
```
- Campos obrigatórios: `id`, `trilhaId`, `titulo`, `xpRecompensa`. Não invente desafio novo.

**4. `GET /api/vagas` — vagas abertas com requisitos**
- Resposta 200, exemplo:
```json
[
  {"id": 10, "titulo": "Técnico em Eficiência Energética & Solar", "empresa": "Nexo Tecnologia & Sustentabilidade", "municipio": "Canoas", "modalidade": "híbrido", "status": "ativa"},
  {"id": 11, "titulo": "Assistente de Dados & Sustentabilidade", "empresa": "Raiz Circular", "municipio": "Esteio", "modalidade": "presencial", "status": "ativa"}
]
```
- Só devolve vagas com `status = "ativa"`.

**5. `GET /api/ranking?vaga={id}` — ranking por Skill Match, sem dados pessoais**
- Parâmetro obrigatório: `vaga` é o id da vaga (ex.: `?vaga=10`).
- Resposta 200, exemplo da vaga 10:
```json
[
  {"posicao": 1, "codigo": "TALENTO-#087", "municipio": "Canoas", "xp": 290, "match": 95.5},
  {"posicao": 2, "codigo": "TALENTO-#042", "municipio": "Canoas", "xp": 350, "match": 86.7},
  {"posicao": 3, "codigo": "TALENTO-#115", "municipio": "Esteio", "xp": 410, "match": 86.5}
]
```
- Regra da RN-07: este endpoint **nunca** devolve `nome`, `foto`, `genero` ou `cep`. Só `codigo`, `municipio`, `xp` e `match`, mais as evidências quando pedidas.
- Cálculo do `match`: média das proficiências validadas (RN-05). Ordenado do maior para o menor.

### 4.3 Banco de dados — 9 tabelas
`talentos`, `competencias`, `talento_competencias`, `trilhas`, `desafios`, `vagas`, `vagas_competencias`, `submissoes`, `solicitacoes_entrevista`.

Campos principais:
- `talentos`: id, codigo, nome, municipio, xp, nivel
- `competencias`: id, nome, categoria (Tecnica / Verde / Socio-emocional)
- `talento_competencias`: talento_id, competencia_id, proficiencia (0-100), validada (boolean)
- `trilhas`: id, titulo, area
- `desafios`: id, trilha_id, titulo, nivel, xp_recompensa, descricao
- `vagas`: id, titulo, empresa, municipio, modalidade, status
- `vagas_competencias`: vaga_id, competencia_id, peso_exigido (usado só no próximo passo, não no cálculo atual)
- `submissoes`: id, talento_id, desafio_id, url_entrega, status (Pendente / Aprovado)
- `solicitacoes_entrevista`: id, vaga_id, talento_id, status, desbloqueado_em

### 4.4 Arquitetura
Front (React.js) chama a API REST por HTTP/JSON. O front **nunca** fala direto com o banco. Back (Java / Spring Boot, JPA) fala com o PostgreSQL.

**Fluxo completo, em 6 passos:** 1. Trilha → 2. Desafio → 3. Validação → 4. Skill Match → 5. Triagem às cegas → 6. Entrevista (Kanban: Aguardando, Confirmada, Concluída / Contratada).

### 4.5 Estado atual — o que a IA precisa saber antes de afirmar
- O back-end da versão 2 já tem os 5 endpoints implementados, com 33 arquivos Java, pacote `com.verdehubskills.api`.
- A compilação **não foi verificada**. Não afirme que compila ou que o demo funciona antes do teste da sexta, 11/12, passar (health UP + 5 endpoints respondendo).
- O front-end da versão 2 é só o protótipo HTML, não um app React. React é o alvo, HTML adaptado é aceito para o MVP.

## 5. Funções da equipe — trabalho completo, dividido entre os 3

Ninguém faz só uma tarefa simples. O trabalho é completo e dividido por área. Cada um entrega a sua parte inteira, com código no GitHub, e todos entendem o todo.

### Andrey — Front-end (completo)
- Responsável: todo o front-end.
- Tarefas:
  1. Landing, Painel do Talento, Arena de Desafios, Vagas e Ranking, em React.js (para o MVP, o protótipo HTML adaptado é aceito, desde que chame a API).
  2. Consumo da API: health, talentos, desafios, vagas e ranking, por HTTP/JSON.
  3. Plano B com JSON do seed entregue pela Mariana, se a API não responder.
  4. Triagem às cegas no front: não mostrar nome, foto ou gênero no ranking.
  5. Deploy do site na Vercel e teste de todas as telas no navegador.
  6. Subir o front no repositório novo, na organização verdehubskills.
- Prazo: front chamando a API na sexta, 11/12. Integração e deploy na Vercel no sábado, 12/12. Ajuste final no domingo, 13/12.

### Ronaldo — Back-end (completo)
- Responsável: todo o back-end.
- Tarefas:
  1. Instalar Maven e JDK 17 ou superior.
  2. Rodar `mvn spring-boot:run` na pasta `backend` e corrigir erros de compilação.
  3. Implementar e testar os 5 endpoints do contrato (seção 4): health, talentos, desafios, vagas e ranking.
  4. Implementar o Skill Match como média das proficiências validadas (RN-05).
  5. Ligar o PostgreSQL, carregar o seed e testar a integração back-banco.
  6. Subir o back no repositório novo, na organização verdehubskills.
  7. Subir o diagrama do produto em `docs/`, commit "docs: adiciona diagrama completo do produto".
- Prazo: back rodando e respondendo na sexta, 11/12. Sábado, 12/12, está ocupado o dia todo — sem tarefa no sábado.
- **Apresenta o pitch sozinho na terça, 15/12**, na Universidade La Salle, Esteio, Auditório Azul, prédio 1, 5º andar, até 10 minutos, alvo de ensaio 9:30. Ensaios: domingo, 13/12, e segunda, 14/12 (ensaio geral). Deve saber explicar também o front e os dados, não só o back.

### Mariana — Dados (completo)
- Responsável: todo o banco de dados e os dados.
- Tarefas:
  1. Modelagem e revisão das 9 tabelas (seção 4.3).
  2. Seed completo: 3 talentos fictícios do pitch + dataset de demonstração com 20 talentos fictícios por estado (RN-14), com match abaixo do top 3.
  3. Consultas SQL: validar o ranking, o Skill Match e as consultas do `queries.sql`.
  4. Conferir se todos os números batem: ranking #087 95,5%, #042 86,7%, #115 86,5%, média 89,6%; 14 trilhas, 14 desafios, 20 vagas.
  5. Entregar para o Andrey um JSON com os dados do seed e da demonstração, para o front usar como mock.
  6. Criar `docs/dados.md` com os números do seed, o ranking e a regra de que todos os talentos são fictícios.
  7. Subir o banco e os dados no repositório novo, na organização verdehubskills.
  8. Testar o fluxo de dados com o Andrey no sábado, 12/12, e corrigir divergências entre banco, telas e roteiro.
- Prazo: banco conferido e JSON entregue na sexta, 11/12. Teste do fluxo de dados no sábado, 12/12.

## 6. GitHub — Andrey sobe todos os docs sozinho

O documento do desafio recomenda Git/GitHub, não exige upload por pessoa, e não há eliminação por GitHub incompleto. A autoria é coletiva e um único representante apresenta. **Andrey sobe sozinho toda a documentação**: README, regras de negócio, contrato de API, dados do seed, tarefas, prompts e diagrama do produto. Ronaldo e Mariana não sobem docs. O resto é feito por cada um:
- Andrey: front + toda a documentação.
- Ronaldo: só o back (código). Não sobe docs nem o diagrama.
- Mariana: só o banco, o seed e as consultas. Ela cria o conteúdo de `docs/dados.md` e entrega para o Andrey, que sobe.

Prazo: cada parte subida até sexta, 11/12, até o fim do dia, para a integração de sábado não travar.

## 7. Cronograma até a apresentação

- Quinta, 10/12 à noite: Andrey sobe sozinho toda a documentação e manda o diagrama completo. Ronaldo e Mariana não sobem nada nesta noite.
- Sexta, 11/12: Ronaldo testa o back e sobe o back; Andrey começa o front e sobe o front; Mariana confere o banco e sobe o banco e os dados.
- Sábado, 12/12: Andrey e Mariana integram e testam o fluxo completo e sobem o site na Vercel. Ronaldo sem tarefa (ocupado o dia todo).
- Domingo, 13/12: correção do que quebrou no sábado; ensaio do pitch do Ronaldo; MVP pronto domingo à noite se a sexta passar no teste do back.
- Segunda, 14/12: ensaio geral e ajuste final do demo.
- Terça, 15/12: apresentação. Ronaldo apresenta sozinho; Andrey e Mariana assistem e apoiam, prontos para responder se a banca perguntar.

## 8. Regra em caso de dúvida

Se surgir qualquer dúvida sobre o que fazer, o que dizer no pitch, o que mostrar nas telas ou o que implementar, a resposta deve ser baseada, nesta ordem:
1. Regras de negócio acima (seção 2)
2. Contrato de API (seção 4)
3. Dados do seed (seção 3)
4. Documento do desafio Fullstack Challenge (apresentação de até 10 minutos, um representante, autoria coletiva, todos devem compreender o funcionamento geral e a integração)

Não invente dados, parcerias, funcionalidades ou números. Se algo não existe ainda, diga que é o próximo passo, não que já existe. Se a informação não estiver nestas fontes, diga que não está confirmada e pergunte à equipe antes de afirmar.

## 9. O que NÃO fazer

- Não afirmar que o back compila ou que o demo funciona antes do teste da sexta passar.
- Não afirmar parceria com Petrobras ou Instituto Eldorado.
- Não usar Canoas e Esteio como limite de mercado.
- Não mostrar nome, foto ou gênero na triagem às cegas.
- Não afirmar que o Skill Match é ponderado por peso, nem que a validação é automática.
- Não usar kanban no GitHub como prioridade — só no final, se sobrar tempo.
