# Como testar o MVP — VerdeHubSkills

## Opção A — Teste imediato, sem instalar nada (recomendado primeiro)

1. Descompacte o zip.
2. No Windows, clique duas vezes em `testar.bat`. No Linux/Mac, rode `sh testar.sh`.
3. Abra `http://localhost:8081` no navegador (porta definida pelo `testar.bat`; rodando o Python direto, sem o .bat, é `http://localhost:8080`).
4. Teste o fluxo completo:
   - Landing: visual Cyber-Eco glass nos temas escuro e claro, contadores 100 talentos / 14 trilhas / 95,5% / 20 vagas.
   - Entrar como Talento: Painel do Talento (#087, 290 XP, 95,5%), radar, vagas que combinam, minhas trilhas e candidaturas.
   - Área do Recrutador: publicar vaga, ranking às cegas e Kanban de entrevistas.
   - Início: trilhas e Painel do Talento (#087, 290 XP, 95,5%).
   - Arena de Desafios: digite uma URL e clique em "Enviar entrega" — status fica Pendente.
   - Vagas: 20 vagas (ids 10 a 29); a história do pitch usa a vaga 10.
   - Ranking: top 3 tem que ser #087 95,5%, #042 86,7%, #115 86,5%. Só código, cidade, XP e match.
   - Clique em "Solicitar entrevista" em um talento — o nome é desbloqueado e vai para o Kanban.
   - Entrevistas: Kanban Aguardando / Confirmada / Concluída.
   - Clique em "Modo escuro" no topo para testar o tema escuro.

Se a porta 8081 já estiver em uso, feche o outro programa ou edite a porta em `server/mock_api.py`.

## Opção B — Back Java real + PostgreSQL

1. Instale JDK 17 ou superior, Maven e PostgreSQL.
2. Crie o banco:
   ```sql
   CREATE DATABASE verdehubskills;
   ```
3. Rode, nesta ordem, no PostgreSQL:
   - `database/schema.sql`
   - `database/seed.sql` (completo: 100 talentos fictícios, 20 vagas, 14 trilhas, 14 desafios)
4. Em `backend/`, rode:
   ```bat
   mvn spring-boot:run
   ```
   Antes de subir, defina a senha do banco: `set DB_PASSWORD=sua-senha-do-postgres`. Opcional, para a pré-validação com Gemini: `set GEMINI_API_KEY=sua-chave`. Sem a chave, a IA usa a regra por critérios.
5. Teste os endpoints:
   - `GET http://localhost:8080/actuator/health` → `{"status": "UP"}`
   - `GET http://localhost:8080/api/desafios`
   - `GET http://localhost:8080/api/vagas`
   - `GET http://localhost:8080/api/ranking?vaga=10`
   - `GET http://localhost:8080/api/talentos/2`
6. Com o back no ar, abra `frontend/index.html` no navegador. O front detecta a API em `http://localhost:8080` e mostra "API conectada · 20 vagas · 14 trilhas".


## Subir para um repositório local (git)

```bat
git init
git add .
git commit -m "MVP VerdeHubSkills: front, back, banco e dados de demonstração"
```

Depois é só adicionar o remoto do GitHub e dar `git push`, quando o repositório novo estiver criado.

## IA de verdade (Gemini) na pré-validação

A chave nunca entra no repositório. No Windows, antes de rodar o testar.bat, abra o terminal na pasta do projeto e rode:

    set GEMINI_API_KEY=sua_chave_aqui
    testar.bat

Com a chave, o botão "Pré-validar com IA" chama o Gemini e mostra "Pré-validação por IA (Gemini)". Sem a chave, mostra "(critérios)" e usa a pontuação local, sem quebrar a demonstração.
