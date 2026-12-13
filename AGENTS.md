# VerdeHubSkills — instruções para agentes de IA

Plataforma de empregabilidade verde e digital para qualquer empresa e qualquer cidade. O talento aprende em trilhas curtas, faz um micro-desafio prático, tem a entrega validada e vira competência comprovada. A empresa publica a vaga e recebe ranking por Skill Match, com triagem inicial às cegas.

Canoas e Esteio (RS) são apenas piloto e origem dos dados de demonstração. Não limite o produto a essas cidades. Não afirme parceria com Petrobras ou qualquer instituição sem confirmação. Todos os talentos são fictícios; não existem usuários reais cadastrados.

## Estrutura
- `frontend/` — `index.html`, `app.js`, `styles.css`. Login isolado: talento/talento e recrutador/recrutador. Talento não vê telas do recrutador nem candidaturas de outros talentos. Recrutador não vê telas individuais do talento.
- `backend/` — Java 17 + Spring Boot, pacote `com.verdehubskills.api`, porta 8080. Serve também o front em `src/main/resources/static/` (cópia de `frontend/` + `data/seed.json`): ao mudar o front, atualize a cópia. Na primeira subida, cria schema e seed sozinho a partir de `src/main/resources/db/` (idempotente, não apaga dados).
- `database/` — PostgreSQL, 9 tabelas: talentos, talento_competencias, trilhas, desafios, recrutadores, vagas, vagas_competencias, submissoes_desafios, solicitacoes_entrevista.
- `data/seed.json` — base de demonstração: 100 talentos fictícios, 20 vagas, 14 trilhas, 14 desafios.
- `server/mock_api.py` — API de demonstração em Python, mesmos endpoints do contrato.
- `docs/` — regras de negócio, contrato de API, dados, design system, tarefas e ADRs.

## Autenticação e papéis (ADR 0004, `docs/adr/0004-identidade-e-papeis.md`)
- Papéis: `TALENTO` (cadastro público, entra na hora), `RECRUTADOR` (só o admin cria, com senha temporária e troca obrigatória), `ADMIN` (bootstrap).
- O cadastro público (`POST /api/auth/cadastro`) NUNCA aceita papel escolhido pelo cliente: o servidor grava `TALENTO`.
- O papel vem sempre do token JWT assinado, nunca de um campo do corpo da requisição.
- Ranking e candidatos: só o recrutador dono da vaga (ou o admin) — 403 para os demais.
- Senha só como hash BCrypt; `JWT_SECRET` (32+ caracteres) é obrigatório e vive em variável de ambiente, nunca no repositório.
- Ao mudar o front, copie para `backend/src/main/resources/static/`. Roteiro de teste em `TESTAR-AUTH.md`.

## Regras que nenhum agente pode quebrar
1. Skill Match (RN-05) é a média das proficiências validadas. Aderência à vaga é um número separado, que considera competências exigidas, trilhas relacionadas concluídas e cidade/modalidade.
2. Triagem às cegas: ranking mostra código, cidade, XP, trilhas concluídas e match. Nunca nome, foto, gênero ou CEP. Nome só após o recrutador solicitar entrevista.
3. Talento só vê as próprias candidaturas. Só o recrutador vê todas, e no Kanban só depois de solicitar entrevista.
4. Quem concluiu mais trilhas relacionadas tem mais competências validadas e maior destaque no match. Em empate, mais trilhas concluídas vem antes.
5. Top 3 do seed não muda: TALENTO-#087 95,5% (6 trilhas), TALENTO-#042 86,7% (5 trilhas), TALENTO-#115 86,5% (4 trilhas).
6. Dados da API nunca apagam a base de demonstração: mescle por id. Se a API retornar só 2 vagas, as 20 vagas continuam aparecendo.

## Como trabalhar neste repo
- Antes de mudar código, leia `docs/regras-de-negocio.md`, `docs/contrato-api.md` e `docs/dados.md`.
- Dúvida de regra: responda pelas regras de negócio, depois pelo contrato, depois pelo seed. Não invente dado, parceria, número ou funcionalidade.
- Mudança pequena e testada vale mais que reescrita. Rode `node --check frontend/app.js` depois de mexer no front.
- Teste o fluxo inteiro antes de entregar: login talento, candidatura isolada, login recrutador, ranking às cegas, solicitar entrevista, Kanban com nome só depois da solicitação.
- Não suba segredo, senha real ou dado pessoal. As senhas talento/recrutador são só de demonstração.
- Commits curtos e descritivos, um assunto por commit. Pull request descreve o que mudou, como testou e o que não foi testado.

## Comandos
- Demo sem instalar nada: `testar.bat` (Windows) ou `python3 server/mock_api.py`, depois `http://localhost:8080`.
- Back Java: JDK 17+, Maven e PostgreSQL; em `backend/`, `mvn spring-boot:run`; saúde em `GET /actuator/health`.
