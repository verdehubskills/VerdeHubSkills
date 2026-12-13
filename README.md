# VerdeHubSkills — MVP

Plataforma de empregabilidade verde e digital, para **qualquer empresa, em qualquer cidade**.

O talento aprende em trilhas curtas, faz um micro-desafio prático, tem a entrega validada e vira competência comprovada. A empresa publica a vaga e recebe um ranking por Skill Match, com triagem inicial às cegas.

Canoas e Esteio (RS) são apenas a origem dos dados de demonstração, não o limite do mercado.

## Testar em 2 minutos (sem instalar nada)

```bat
testar.bat
```

Isso abre `http://localhost:8081` com o front completo (o `testar.bat` define a porta 8081; rodando `python server/mock_api.py` direto, a porta padrão é 8080) e uma API de demonstração em Python (só biblioteca padrão). Não precisa de Maven, Java ou PostgreSQL.

Fluxo para testar: Início → Arena de Desafios (enviar uma entrega) → Vagas → Ranking (triagem às cegas, top 3: #087 95,5%, #042 86,7%, #115 86,5%) → Solicitar entrevista (desbloqueia o nome) → Entrevistas (Kanban).

## Testar com o back Java real

1. Instale JDK 17+ e Maven, e o PostgreSQL.
2. Crie o banco `verdehubskills` e rode, nesta ordem: `database/schema.sql` e `database/seed.sql` (seed completo: 100 talentos fictícios, 20 vagas, 14 trilhas, 14 desafios).
3. Defina a senha do banco na variável `DB_PASSWORD` (e, se quiser a pré-validação com Gemini, também `GEMINI_API_KEY`). Em `backend/`, rode `mvn spring-boot:run`.
4. Teste: `GET http://localhost:8080/actuator/health` deve responder `{"status": "UP"}`.
5. Abra `frontend/index.html` — o front detecta a API online e usa ela, em vez dos dados de demonstração.

Ver o passo a passo completo em `TESTAR.md`.

## Autenticação e papéis

Login real com JWT e três papéis (ADR 0004, em `docs/adr/0004-identidade-e-papeis.md`):

- **Talento** — cadastro público pelo site, entra na hora. Vê trilhas, desafios, vagas e as próprias entregas.
- **Recrutador** — não existe cadastro público: o admin cria o login da empresa com senha temporária e o recrutador troca no primeiro acesso. Vê só as vagas da própria empresa.
- **Admin** — cria, ativa e desativa contas.

O papel nunca vem do cliente: o cadastro público grava sempre `TALENTO` e as rotas leem o papel do token assinado.
Contas de demonstração e roteiro de teste em `TESTAR-AUTH.md`.

Back Java exige a variável `JWT_SECRET` (32+ caracteres) para subir.

## Estrutura

- `frontend/` — front completo: `index.html`, `app.js`, `styles.css` (visual Cyber-Eco glass, temas escuro e claro)
- `backend/` — API Java 17 + Spring Boot 3.3.5, pacote `com.verdehubskills.api`: vagas, desafios, ranking, perfil, submissão, solicitação de entrevista e IA (pré-validação, explicação do match, entrevista simulada)
- `database/` — `schema.sql`, `seed.sql` (completo, alinhado à demonstração), `queries.sql` (9 tabelas)
- `data/seed.json` — 100 talentos fictícios de demonstração, 20 vagas diferentes e 14 trilhas com vídeo de apoio e desafio
- `server/mock_api.py` — API de demonstração em Python, mesmos endpoints do contrato
- `docs/` — regras de negócio, contrato de API, dados, tarefas, prompts, design system e diagrama do produto

## Contrato de API (5 endpoints)

- `GET /actuator/health` → `{"status": "UP"}`
- `GET /api/talentos/{id}`
- `GET /api/desafios`
- `GET /api/vagas`
- `GET /api/ranking?vaga={id}` — nunca devolve nome, foto, gênero ou CEP

Extras, já implementados: `POST /api/submissoes`, `POST /api/recrutamento/solicitar-entrevista`, `GET /api/vagas/{id}/candidatos`.

Skill Match = média das proficiências validadas. Validação é manual, por mentor.

## Dados de demonstração

Todos os talentos são fictícios, personas de demonstração. Ninguém é usuário real.

## Agentes de IA neste repo

O projeto é preparado para trabalho com agentes: `AGENTS.md` traz as regras que nenhum agente pode quebrar, `.agents/skills/` traz os procedimentos de revisão, teste, diagnóstico e conferência da demo, `GLOSSARY.md` define os termos do domínio e `docs/adr/` registra as decisões de arquitetura.
