# VerdeHubSkills — roteiro de demonstração para a banca

Tempo sugerido: 6 a 8 minutos. Tudo roda com `testar.bat` (front + API de demonstração) ou com o
back Java + PostgreSQL (`TESTAR.md`).

## 1. O problema (30 s)

Currículo tradicional não prova competência. A plataforma troca "eu sei fazer" por **entrega validada**:
o talento faz trilhas curtas, entrega um micro-desafio e só ganha XP e competência quando um admin
aprova. A empresa recebe um ranking por Skill Match e faz a primeira triagem **às cegas**.

## 2. Talento (2 min)

1. Cadastro público em **Entrar → Criar conta** (nome, e-mail, cidade, aceite dos Termos).
   → Mostrar que o servidor grava sempre `TALENTO` (o papel nunca vem do cliente).
2. **Meus dados**: completar telefone, CEP (preenche endereço pelo ViaCEP), currículo e foto (upload,
   redimensionada no navegador para 512 px e guardada como arquivo no servidor).
3. **Minhas trilhas → Arena**: enviar uma entrega de desafio. A tela mostra "entrega em análise".
4. **Vagas → Candidatar-se**: a candidatura fica registrada no servidor e aparece em **Candidaturas**.

## 3. Admin (2 min)

1. Entrar como `admin@verdehubskills.com.br` / `admin123`.
2. **Usuários da plataforma**: criar um recrutador (empresa, CNPJ, contato) — a senha temporária
   aparece uma única vez e o recrutador é obrigado a trocá-la no primeiro acesso.
3. **Conferência de perfis**: abrir o perfil do talento (👁 ou "Ver perfil completo"), conferir foto e
   currículo, **Aprovar**. O perfil sai da fila e vai para **Perfis aprovados**.
4. **Validação da entrega**: aprovar o desafio. O XP é creditado **uma única vez** e a competência é
   gravada no perfil do talento (idempotente).
5. **Notificações** (sino): mostra entregas aprovadas e pedidos de exclusão pendentes.

## 4. Recrutador (2 min)

1. Entrar como `recrutador@nexotecnologia.com.br` / `recrutador123`.
2. **Triagem às cegas**: ranking da vaga 10 — só código, cidade, XP, trilhas e Skill Match.
   Quem se candidatou de verdade aparece primeiro, marcado como candidato.
3. **Solicitar entrevista**: é o único momento em que o nome é revelado.
4. **Kanban de entrevistas**: acompanhar o funil.

## 5. LGPD (1 min)

- Consentimentos com versão, data e aceite explícito; **novidades por e-mail** pode ser aceita ou
  recusada a qualquer momento, e a tela mostra a escolha atual.
- **Meus dados** devolve tudo o que a plataforma guarda, com botão de correção.
- **Exclusão em duas etapas**: o titular pede (dados anonimizados, acesso encerrado), o admin conclui
  com "Eliminar definitivamente" (apaga conta, perfil, trilhas, competências, candidaturas e entregas).
- DPO: `dpo@verdehubskills.com.br`. ADR em `docs/adr/0005-lgpd-e-exclusao.md`.

## 6. O que responder se perguntarem

| Pergunta | Resposta curta |
| --- | --- |
| Como garantem que o XP é confiável? | Só a aprovação do admin credita XP, uma vez por entrega, e grava a competência no perfil. |
| A IA decide algo? | Não. A IA (Gemini, opcional) só dá parecer de apoio; quem aprova é o admin. |
| Como evitam viés? | Triagem às cegas: nome, foto, gênero e CEP não saem no ranking; nome só após autorização de entrevista. |
| E se o talento editar o perfil depois de aprovado? | A aprovação continua; moderação é decisão do admin. |
| O admin pode mexer nos dados de um candidato? | Não. A API recusa (403): admin consulta, o titular edita. |
| Como testam? | `python server/smoke_test.py` cobre 18 verificações de API (papéis, LGPD, entregas, ranking). |

## Antes de apresentar

```bat
python server/mock_api.py      :: ou testar.bat
python server/smoke_test.py    :: todas as linhas devem sair "OK"
```

Atalhos de login: `admin`/`admin`, `recrutador`/`recrutador`, `talento`/`talento`.
