# Identidade e papéis — VerdeHubSkills

**Status:** proposta (base para o próximo commit de código)
**Contexto:** o front hoje tem login de demonstração em `frontend/app.js` (usuário `talento`/`talento` e `recrutador`/`recrutador`, guardados no próprio JS). Não existe autenticação real no back: nenhum endpoint valida quem está chamando. Este documento fixa o modelo de identidade antes de implementar Spring Security + JWT.

## 1. Papéis (RBAC)

| Papel | Como nasce | O que pode fazer |
|---|---|---|
| `TALENTO` | Cadastro público no site. Entra na hora. | Ver trilhas, desafios, vagas; enviar submissões; ver **apenas** as próprias candidaturas; editar o próprio perfil. |
| `RECRUTADOR` | **Não existe cadastro público.** Só o admin cria ou convida, vinculado a uma empresa. | Criar e gerenciar as próprias vagas; ver ranking em triagem às cegas; solicitar entrevista (desbloqueia o nome); gerenciar entrevistas das vagas dele. |
| `ADMIN` | Criado por script de bootstrap. Também não nasce de cadastro público. | Criar, desativar e remover recrutadores; aprovar/desativar contas; administrar a plataforma. |

Regras que a implementação precisa garantir:

1. **O cadastro público nunca aceita papel escolhido pelo cliente.** Se vier `"role": "RECRUTADOR"` no corpo, o servidor ignora e grava `TALENTO`. Papel privilegiado só o admin concede.
2. **Conta criada como talento ou recrutador fica pendente até aprovação do admin** — exceto o talento, que já entra livremente (decisão do dono do produto: talento sem fricção, empresa verificada).
3. **Recrutador convidado define a própria senha por link de convite.** Numa primeira versão simples: admin cria a conta com senha temporária e o sistema obriga a troca no primeiro acesso. Nunca senha definitiva escolhida pelo admin e enviada por mensagem.
4. **Conta desativada** (`ativo = false`) não autentica, mesmo com senha correta.
5. **Rota privada no front não é segurança.** Toda regra acima é validada no servidor; o front só esconde telas.

## 2. Modelo de dados

O schema atual (`database/schema.sql`) tem `talentos` e `recrutadores` como tabelas de domínio, sem senha. A autenticação fica numa tabela separada, ligada por papel:

```sql
CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    email VARCHAR(150) UNIQUE NOT NULL,
    senha_hash VARCHAR(100) NOT NULL,       -- BCrypt
    papel VARCHAR(20) NOT NULL,             -- TALENTO | RECRUTADOR | ADMIN
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    pendente BOOLEAN NOT NULL DEFAULT FALSE,
    trocar_senha BOOLEAN NOT NULL DEFAULT FALSE,
    talento_id INTEGER REFERENCES talentos(id) ON DELETE CASCADE,
    recrutador_id INTEGER REFERENCES recrutadores(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT um_vinculo_por_papel CHECK (
        (papel = 'TALENTO'     AND talento_id IS NOT NULL AND recrutador_id IS NULL) OR
        (papel = 'RECRUTADOR'  AND recrutador_id IS NOT NULL AND talento_id IS NULL) OR
        (papel = 'ADMIN'       AND talento_id IS NULL AND recrutador_id IS NULL)
    )
);
```

- A senha sai das tabelas de domínio: `talentos` e `recrutadores` continuam com os dados de perfil, `usuarios` guarda credencial e papel.
- `recrutadores` ganha `ativo BOOLEAN` e `convite_token` para o fluxo de convite.
- Nada de senha em texto: só `senha_hash` com BCrypt.

## 3. JWT e sessão

- `POST /api/auth/login` → `{ accessToken, tokenType: "Bearer", expiraEm }`. Sem estado no servidor (stateless).
- Token curto (ex.: 30 min) + refresh simples na primeira versão; sem refresh, o usuário refaz login.
- Claims: `sub` (id do usuário), `email`, `papel`, `exp`. O papel **nunca** vem do cliente na requisição, só do token assinado.
- `SecurityFilterChain` com `requestMatchers`, `jakarta.servlet`, `BCryptPasswordEncoder`. Nada de `WebSecurityConfigurerAdapter`, `antMatchers` ou `javax.servlet` (material antigo).
- `JwtAuthenticationFilter` lê o header `Authorization: Bearer <token>` e popula o `SecurityContext` com a authority `ROLE_TALENTO` / `ROLE_RECRUTADOR` / `ROLE_ADMIN`.

## 4. Rotas por papel (rascunho)

| Método | Rota | Acesso |
|---|---|---|
| POST | `/api/auth/cadastro` | público — **sempre** cria `TALENTO` |
| POST | `/api/auth/login` | público |
| GET | `/api/talentos/{id}` | `TALENTO` dono do perfil ou `ADMIN` |
| POST | `/api/submissoes` | `TALENTO` |
| GET | `/api/vagas`, `/api/desafios` | autenticado |
| GET | `/api/ranking?vaga={id}` | `RECRUTADOR` dono da vaga ou `ADMIN` |
| POST | `/api/recrutamento/solicitar-entrevista` | `RECRUTADOR` dono da vaga |
| GET | `/api/vagas/{id}/candidatos` | `RECRUTADOR` dono da vaga ou `ADMIN` |
| POST | `/api/admin/recrutadores` | `ADMIN` |
| PATCH | `/api/admin/usuarios/{id}` (ativar/desativar) | `ADMIN` |

Regra de ouro herdada do `AGENTS.md`: o ranking continua sem nome, foto, gênero ou CEP — autenticação não muda a triagem às cegas.

## 5. Ordem de implementação

1. Migration `V1__usuarios.sql` (ou adição idempotente em `schema.sql`) + script de bootstrap do admin.
2. Dependências no `pom.xml`: `spring-boot-starter-security`, `jjwt-api/impl/jackson`.
3. `SecurityConfig` + `JwtAuthenticationFilter` + `TokenService`; liberar `/actuator/health` e a pasta estática.
4. `AuthController` (cadastro, login, convite, troca de senha obrigatória).
5. `@PreAuthorize` / `requestMatchers` nas rotas da tabela acima.
6. Adaptar o front: tela de cadastro de talento, login real, guardar o token e mandar `Authorization` em toda chamada; tratar 401 (token expirado → volta ao login) e 403 (sem permissão → mensagem clara).
7. Trocar o mock `talento/talento` por contas reais no seed de demonstração.
8. Testes: cadastro forçando `role: RECRUTADOR` deve sair como `TALENTO`; talento não acessa ranking; recrutador não vê vaga de outro recrutador.

## 6. Estudo de apoio (na ordem)

1. *Como Implementar Autenticação JWT e Controle de Acesso por Papéis com Spring Security* — mais próximo do caso (JWT, papéis, Spring Boot 3, Java 21).
2. Vídeo *Spring Boot JWT Authentication and Authorization* — fluxo classe por classe, filtro, `SecurityFilterChain`, stateless, BCrypt.
3. *Spring Boot 3 JWT: Role-Based Access Control Made Easy* — entidade de papel, muitos-para-muitos, autoridades, rotas administrativas.
4. *Login funciona, mas a API bloqueia com 403?* — token no header do front, 401/403, rota privada no front não é segurança.

O que **nenhum** deles entrega e é nosso: a aprovação de conta pelo admin e o recrutador só por convite.
