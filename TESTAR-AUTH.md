# Testar autenticação e papéis (ADR 0004)

Duas formas de testar: **mock Python** (sem instalar nada) e **back Java real**.
As duas implementam as mesmas regras; a única diferença é que o mock guarda as contas
em memória e o Java grava no PostgreSQL.

## Contas de demonstração (somente mock local)

As credenciais abaixo são públicas e descartáveis, exclusivas do mock local. Não
funcionam no perfil de produção e nunca devem ser reutilizadas como credenciais reais.
Em produção, o único login inicial é o admin configurado por variáveis de ambiente.

| Papel | E-mail | Senha | O que pode |
|---|---|---|---|
| Admin (você) | `admin@verdehubskills.com.br` | `admin123` | Criar/desativar recrutador, ver todos os usuários |
| Talento | `talento@verdehubskills.com.br` | `talento123` | Trilhas, desafios, vagas, próprias entregas |
| Recrutador | `recrutador@nexotecnologia.com.br` | `recrutador123` | Ranking às cegas e entrevistas **das vagas da Nexo** |

No modal de login, os atalhos `talento`, `recrutador` e `admin` com a senha igual ao
usuário também funcionam: o front traduz para o e-mail e a senha reais acima. Contas
de talento também podem entrar usando o CPF cadastrado.

## 1. Mock Python (2 minutos, sem Java nem banco)

```bat
testar.bat
```

Abre `http://localhost:8081`. O mock já tem os endpoints de login, cadastro,
admin e troca de senha, com token assinado igual ao do Java.

## 2. Back Java real (perfil demo local)

```bat
set JWT_SECRET=uma-frase-longa-com-mais-de-32-caracteres-para-assinar-o-token
set DB_PASSWORD=sua_senha_do_postgres
cd backend
mvn spring-boot:run
```

Depois abra `http://localhost:8080`. Sem `JWT_SECRET` o back não sobe: é de propósito,
para nunca rodar com segredo vazio. Gere um com `openssl rand -base64 48`.

Para produção, use `SPRING_PROFILES_ACTIVE=prod`, configure `ADMIN_EMAIL`,
`ADMIN_PASSWORD` (mínimo 16 caracteres), `DB_*` e `JWT_SECRET` no painel do provedor
de hospedagem; não inclua esses valores no repositório.

## 3. Roteiro de teste (vale para os dois)

1. **Cadastro de talento:** "Criar conta" → nome, e-mail novo, CPF válido e único,
   cidade, senha com 8+ caracteres. Entra direto no painel do talento.
2. **Papel forçado pelo cliente:** com o cadastro acima, tente mandar `"papel":"RECRUTADOR"`
   ou `"role":"ADMIN"` no corpo (Postman/curl). A resposta continua `TALENTO`:
   o servidor ignora o papel enviado.
3. **Talento sem acesso ao ranking:** logado como talento, abrir
   `/api/ranking?vaga=10` → **403**.
4. **Recrutador no ranking:** o recrutador padrão pode consultar as vagas seedadas
   que pertencem ao ID dele. Um recrutador recém-criado só consulta vagas publicadas
   pela própria conta; solicitar vaga de outro dono retorna **403**.
5. **Admin cria recrutador:** entrar como admin → aba **Admin** → criar empresa,
   responsável e e-mail. A senha temporária aparece uma vez. Entrar com ela:
   o sistema **obriga a trocar a senha** antes de liberar o portal.
6. **Desativar conta:** no painel do admin, "Desativar" um recrutador. A senha certa
   passa a devolver **401**: conta inativa não autentica.
7. **Token ausente ou adulterado:** qualquer endpoint protegido sem
   `Authorization: Bearer` → **401**.
8. **Trocar senha do admin:** após login, use **Alterar senha** na barra superior.
   O valor configurado em `ADMIN_PASSWORD` serve para o primeiro bootstrap; alterar a
   variável depois não substitui a senha já armazenada.

## Teste por linha de comando (mock)

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@verdehubskills.com.br","senha":"admin123"}'
```

Guarde o `accessToken` e use:

```bash
curl -s http://localhost:8080/api/admin/usuarios -H "Authorization: Bearer SEU_TOKEN"
```

## O que ainda não está pronto

- Convite por e-mail com link: hoje é senha temporária + troca obrigatória (versão simples).
- Confirmação de e-mail do talento (fica para depois, não trava o cadastro).
- Refresh token: o token dura `JWT_EXPIRACAO_MINUTOS` (padrão 120 min) e depois o
  usuário faz login de novo.
