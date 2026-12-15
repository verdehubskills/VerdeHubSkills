# Publicar o VerdeHubSkills com um link público integrado

Caminho principal, um link só: o back Java serve o front e a API no mesmo endereço,
com PostgreSQL ligado. Front, back e banco integrados, sem configurar endereço de API.

## Passo 1: subir para o GitHub

Crie o repositório (público) e envie a pasta do projeto. Pelo terminal, dentro da pasta:

```bat
git init
git add .
git commit -m "VerdeHubSkills: front, back Java e banco integrados"
git branch -M main
git remote add origin https://github.com/SUA-ORGANIZACAO/verdehubskills.git
git push -u origin main
```

Evite o upload pela página do GitHub: ele tem limite de arquivos por envio e o projeto
passa dele. Nenhuma senha ou chave vai no repositório.

## Passo 2: publicar no Render (Blueprint)

1. Crie conta em https://render.com conectando o GitHub.
2. **New > Blueprint**, escolha o repositório do VerdeHubSkills.
3. O Render lê o `render.yaml` da raiz e cria sozinho o serviço web e o banco
   PostgreSQL, já ligados pelas variáveis de ambiente.
4. Configure `ADMIN_EMAIL` com o e-mail que será o login do administrador. `ADMIN_PASSWORD` e `JWT_SECRET` são gerados pelo Render; guarde a senha de admin em um gerenciador seguro. `GEMINI_API_KEY` é opcional e pode ficar vazia para usar a regra por critérios.
5. **Apply / Deploy** e aguarde o primeiro build (5 a 10 minutos na primeira vez).

O CORS fica fechado por padrão, suficiente quando o front e a API usam este mesmo
endereço. Se hospedar um front separado, configure `CORS_ORIGENS` no serviço com as
origens exatas, separadas por vírgula (por exemplo, `https://app.exemplo.com`); não use
`*`.

O Blueprint ativa o perfil `prod` e cria um banco separado chamado
`verdehubskills-live-db`. Na primeira subida, o back cria o schema e carrega somente
o catálogo de trilhas e desafios. Não são criados perfis, logins, vagas, candidaturas,
entrevistas ou submissões fictícias. Nas subidas seguintes, o schema e o catálogo são
inicializados sem apagar dados cadastrados.

Não reutilize uma base antiga que já contenha seed de demonstração como banco de
produção. O Blueprint usa um banco novo e não apaga a base anterior. O admin inicial
entra com `ADMIN_EMAIL` e a senha gerada em `ADMIN_PASSWORD`; depois, cria os
recrutadores e entrega a senha temporária por canal privado.

O perfil de produção começa com somente a conta ADMIN criada pelo bootstrap. Não são
criados logins TALENTO ou RECRUTADOR fictícios. O cadastro público continua disponível
para talentos reais após a publicação. O banco antigo/local não é apagado pelo deploy.

### Trocar credenciais do administrador

- **Login (e-mail):** defina `ADMIN_EMAIL` antes do primeiro deploy. Depois que o admin
  for criado, mudar essa variável não renomeia a conta. Para trocar o e-mail depois,
  altere o e-mail do registro `ADMIN` na tabela `usuarios` com um cliente PostgreSQL,
  garantindo que o novo e-mail ainda não esteja cadastrado; atualize também `ADMIN_EMAIL`
  no Render para manter a configuração alinhada. O bootstrap reconhece um ADMIN já
  existente e não cria outro só porque o e-mail configurado mudou.

  Exemplo para executar no banco correto, substituindo os dois e-mails:
  ```sql
  UPDATE usuarios u
  SET email = lower('novo-email@exemplo.com')
  WHERE u.papel = 'ADMIN'
    AND lower(u.email) = lower('email-atual@exemplo.com')
    AND NOT EXISTS (
      SELECT 1 FROM usuarios outro
      WHERE lower(outro.email) = lower('novo-email@exemplo.com')
        AND outro.id <> u.id
    );
  ```
  Confirme que o resultado foi `UPDATE 1`; `UPDATE 0` significa que o admin atual não
  foi encontrado ou o novo e-mail já está em uso. Depois, atualize `ADMIN_EMAIL` no
  provedor e faça login com o novo e-mail.
- **Senha:** faça login e use **Alterar senha** na barra superior. A senha é armazenada
  no banco somente como hash BCrypt. Alterar `ADMIN_PASSWORD` no Render após o primeiro
  bootstrap não substitui a senha já salva.
- **Segredos:** edite variáveis em Render > serviço > Environment. Nunca coloque
  `ADMIN_PASSWORD`, `JWT_SECRET`, `DB_PASSWORD` ou chaves no código, em arquivos
  versionados, no front-end ou em prints/logs. O `.gitignore` já exclui `.env` e
  `.env.*`; não force esses arquivos com `git add -f`.

## Passo 3: testar o link

O link fica algo como `https://verdehubskills.onrender.com`:

- Abre a landing e confirma a conexão da API em `/actuator/health`.
- Entre como admin usando as credenciais configuradas no Render; crie um recrutador.
- Faça login do recrutador com o e-mail cadastrado e a senha temporária; troque-a no
  primeiro acesso e publique uma vaga para testar o fluxo.
- Cadastre um talento de teste, candidate-o à vaga, envie uma entrega e valide a fila
  às cegas com a conta recrutadora.

## Obstáculos conhecidos

- **Primeira abertura lenta:** no plano gratuito o Render desliga o serviço sem uso e
  a primeira chamada depois disso demora cerca de 1 minuto para acordar. Abra o link
  alguns minutos antes de mostrar para alguém. Para apresentação ao vivo, a
  demonstração local continua sendo o plano principal.
- **Build demorado:** o primeiro deploy baixa dependências e compila; os seguintes são
  mais rápidos. Erro de build aparece no log do serviço no painel do Render.
- **Banco gratuito expira:** o PostgreSQL gratuito do Render tem prazo de validade
  (30 dias). Para manter o link depois disso, migre o banco para o Neon (gratuito,
  sem expiração) e troque as variáveis `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e
  `DB_PASSWORD` no serviço, ou defina `DB_URL` completa no formato
  `jdbc:postgresql://host/banco?sslmode=require`.
- **Parar e testar de novo:** no painel do Render, o serviço pode ser suspenso e
  retomado, e cada novo push no GitHub gera um novo deploy automático.
- **Configuração inicial:** o serviço não sobe se `ADMIN_EMAIL` ou a senha segura
  gerada estiverem ausentes. Não use contas/senhas de demonstração em produção.

## Alternativa: front na Vercel

O `vercel.json` na raiz permite publicar só o front na Vercel, redirecionando `/api`
para o back no Render (troque `SEU-BACKEND.onrender.com` pelo endereço real). A
landing abre instantânea mesmo com o back dormindo, mas a primeira chamada de API
ainda espera o Render acordar. Para um link só, o caminho principal acima é o
recomendado.
