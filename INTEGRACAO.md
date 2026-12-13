# Integração local: front + back Java + PostgreSQL

Este passo a passo sobe o VerdeHubSkills completo na sua máquina: o PostgreSQL guarda os
dados, o back-end Java (Spring Boot) responde na porta 8080 e o front no navegador
consome essa API. Tudo roda local, só na sua máquina. Nada fica exposto para a internet.

A demonstração rápida continua existindo e não muda: `testar.bat` sobe a API de
demonstração em Python na porta 8081, sem instalar nada.

## 1. Instalar (uma vez só)

1. **JDK 17** — Eclipse Temurin 17 (LTS), instalador para Windows em https://adoptium.net
   Durante a instalação, marque as opções de definir `JAVA_HOME` e adicionar ao `PATH`.
2. **Maven** — baixe o binário zip em https://maven.apache.org/download.cgi, extraia em
   `C:\maven` e adicione `C:\maven\bin` ao `PATH` do Windows.
3. **PostgreSQL** — instalador para Windows em https://www.postgresql.org/download/windows/
   Guarde a senha do usuário `postgres` que você definir na instalação, ela será usada
   no passo 3. Porta padrão 5432. Se o comando `psql` não for reconhecido depois,
   adicione `C:\Program Files\PostgreSQL\16\bin` ao `PATH` (ajuste o número da versão).

Feche e reabra o terminal depois de instalar e confira:

```bat
java -version
mvn -version
psql --version
```

Os três precisam responder com a versão. Se algum der "não é reconhecido", o problema é
`PATH`: corrija e reabra o terminal antes de continuar.

## 2. Criar o banco e carregar os dados

Na pasta do projeto:

```bat
psql -U postgres -c "CREATE DATABASE verdehubskills;"
psql -U postgres -d verdehubskills -f database\schema.sql
psql -U postgres -d verdehubskills -f database\seed.sql
```

O `psql` pede a senha do `postgres` em cada comando. O seed é completo e alinhado à
demonstração: 100 talentos fictícios, 20 vagas, 14 trilhas e 14 desafios.

Confira as contagens:

```bat
psql -U postgres -d verdehubskills -c "SELECT count(*) FROM talentos;"
```

Precisa responder 100.

## 3. Subir o back-end Java

```bat
cd backend
set DB_PASSWORD=senha-que-voce-definiu-na-instalacao
mvn spring-boot:run
```

Na primeira vez o Maven baixa as dependências e demora alguns minutos. O back está no
ar quando aparecer `Started VerdeHubSkillsApplication` e `Tomcat started on port 8080`.

Opcional, para a pré-validação com Gemini de verdade, antes do `mvn`:

```bat
set GEMINI_API_KEY=sua-chave
```

A chave fica só no terminal: nunca cole em arquivo do projeto, nunca suba para o
GitHub e nunca tire print dela. Sem a chave, a IA usa a regra por critérios, com os
mesmos tetos de segurança.

## 4. Conferir a integração

Com o back no ar, abra no navegador:

- `http://localhost:8080/actuator/health` → `{"status":"UP"}`
- `http://localhost:8080/api/vagas` → lista com 20 vagas
- `http://localhost:8080/api/ranking?vaga=10` → 100 talentos, topo #087 95,5%, #042 86,7%, #115 86,5%

Depois abra `frontend\index.html`. O front detecta a API em `http://localhost:8080` e
mostra "API conectada · 20 vagas · 14 trilhas". Faça o fluxo completo: login
`talento`/`talento`, entregue um desafio e pré-valide com IA; login
`recrutador`/`recrutador`, veja a triagem às cegas, solicite entrevista e confira o
nome sendo desbloqueado a partir do banco.

Para parar o back: `Ctrl+C` no terminal do Maven.

## Problemas comuns

- **Porta 8080 em uso:** feche o outro programa que está nela (outra API, outro servidor)
  e rode de novo.
- **`password authentication failed`:** o `DB_PASSWORD` não é a senha definida na
  instalação do PostgreSQL. Corrija a variável no mesmo terminal do `mvn`.
- **`relation "talentos" does not exist`:** o schema não foi carregado nesse banco.
  Refaça o passo 2 na ordem: `schema.sql` primeiro, `seed.sql` depois.
- **`mvn` ou `java` não reconhecido:** `PATH` não atualizado. Reabra o terminal; se
  persistir, confira as variáveis de ambiente do Windows.
- **Front mostra API desconectada:** o back não está no ar ou subiu em outra porta.
  Confira o `/actuator/health` antes de abrir o front.
