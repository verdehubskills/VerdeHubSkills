# VerdeHubSkills — MVP

Plataforma de empregabilidade verde e digital, para **qualquer empresa, em qualquer cidade**.

O talento aprende em trilhas curtas, faz um micro-desafio prático, tem a entrega validada e vira competência comprovada. A empresa publica a vaga e recebe um ranking por Skill Match, com triagem inicial às cegas.

Canoas e Esteio (RS) são apenas a origem dos dados de demonstração, não o limite do mercado.

## Testar em 2 minutos (sem instalar nada)

```bat
testar.bat
```

Isso abre `http://localhost:8081` com o front completo (o `testar.bat` define a porta 8081; rodando o mock diretamente, a porta padrão é 8080) e uma API de demonstração em Python (só biblioteca padrão). O mock é limitado a `127.0.0.1` e exibe um código de teste local para os fluxos de e-mail. Não precisa de Maven, Java ou PostgreSQL.

Para iniciar o mock manualmente no PowerShell:

```powershell
$env:VERDEHUB_MOCK_SHOW_CODES="true"; python server\mock_api.py
```

No Render, configure `RESEND_API_KEY` e `EMAIL_FROM` com uma chave e um remetente verificado no Resend. A API Java nunca retorna códigos de verificação em suas respostas ou logs.

Fluxo para testar: Início → Arena de Desafios (enviar uma entrega) → Vagas → Ranking (triagem às cegas, top 3: #087 95,5%, #042 86,7%, #115 86,5%) → Solicitar entrevista (desbloqueia o nome) → Entrevistas (Kanban).

## Testar com o back Java real

1. Instale JDK 17+, Maven e PostgreSQL; crie um banco vazio chamado `verdehubskills`.
2. Defina `DB_PASSWORD` e `JWT_SECRET` (mínimo 32 caracteres). O perfil local `demo` cria o schema e carrega o seed de demonstração na primeira subida; não rode `database/seed.sql` manualmente.
3. Para testar os códigos por e-mail no back Java, configure `RESEND_API_KEY` e `EMAIL_FROM` com um remetente verificado no Resend; sem eles, os pedidos respondem `503`. Em `backend/`, rode `mvn spring-boot:run`. Para pré-validação Gemini, configure também `GEMINI_API_KEY`.
4. Abra `http://localhost:8080`; `GET /actuator/health` deve responder `{"status":"UP"}`.

Ver o passo a passo completo em `TESTAR.md`.

## Publicação em produção

O Render ativa o perfil `prod` e cria um banco separado. Esse perfil inicializa somente trilhas e desafios e cria apenas o primeiro administrador: não cria talentos, recrutadores, vagas, candidaturas, entrevistas ou entregas fictícias. Configure `ADMIN_EMAIL` no serviço; `ADMIN_PASSWORD` e `JWT_SECRET` são gerados pelo Render. A senha do admin não deve ser compartilhada nem adicionada ao repositório. Após entrar, altere a senha pela opção **Alterar senha**. O primeiro admin cria os recrutadores, que recebem senha temporária e são obrigados a trocá-la no primeiro acesso. Veja [DEPLOY.md](./DEPLOY.md).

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

## Endpoints principais da API

- `GET /actuator/health` → `{"status": "UP"}`
- `GET /api/talentos/{id}`
- `GET /api/desafios`
- `GET /api/trilhas`
- `GET /api/vagas`
- `GET /api/ranking?vaga={id}` — nunca devolve nome, foto, gênero ou CEP

Autenticação e fluxo adicionais: `POST /api/auth/login`, `POST /api/auth/cadastro`, `POST /api/auth/trocar-senha`, `POST /api/vagas`, `POST /api/submissoes`, `GET /api/validacao/submissoes` e ações de aprovar/reprovar.

Skill Match = média das proficiências validadas. Validação é manual, por mentor.

## Dados de demonstração

Todos os talentos são fictícios, personas de demonstração. Ninguém é usuário real.

## Agentes de IA neste repo

O projeto é preparado para trabalho com agentes: `AGENTS.md` traz as regras que nenhum agente pode quebrar, `.agents/skills/` traz os procedimentos de revisão, teste, diagnóstico e conferência da demo, `GLOSSARY.md` define os termos do domínio e `docs/adr/` registra as decisões de arquitetura.
