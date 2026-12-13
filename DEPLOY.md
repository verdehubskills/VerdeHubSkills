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
4. Ele pede a `GEMINI_API_KEY`: cole a chave para a pré-validação com Gemini, ou deixe
   vazio para usar a regra por critérios. A chave fica só no Render.
5. **Apply / Deploy** e aguarde o primeiro build (5 a 10 minutos na primeira vez).

Na primeira subida, o back cria as tabelas e carrega a demonstração sozinho
(100 talentos fictícios, 20 vagas, 14 trilhas, 14 desafios). Nas subidas seguintes,
não duplica nem apaga nada.

## Passo 3: testar o link

O link fica algo como `https://verdehubskills.onrender.com`:

- Abre a landing e mostra "API conectada · 20 vagas · 14 trilhas".
- Login `talento`/`talento`: entregar desafio e pré-validar com IA.
- Login `recrutador`/`recrutador`: triagem às cegas, solicitar entrevista, nome
  desbloqueado vindo do banco.
- `https://verdehubskills.onrender.com/api/ranking?vaga=10` devolve 100 talentos com
  #087 95,5% no topo.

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
- **Login público:** os dados são fictícios de demonstração e o login é o de
  demonstração; qualquer pessoa com o link entra. Não publique dado real nesse
  ambiente.

## Alternativa: front na Vercel

O `vercel.json` na raiz permite publicar só o front na Vercel, redirecionando `/api`
para o back no Render (troque `SEU-BACKEND.onrender.com` pelo endereço real). A
landing abre instantânea mesmo com o back dormindo, mas a primeira chamada de API
ainda espera o Render acordar. Para um link só, o caminho principal acima é o
recomendado.
