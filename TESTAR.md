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

## Opção B — Back Java real + PostgreSQL de demonstração

1. Instale JDK 17 ou superior, Maven e PostgreSQL; crie um banco vazio chamado
   `verdehubskills`.
2. No PowerShell, defina os valores somente na janela atual (não os grave em arquivos
   do projeto):
   ```powershell
   $env:DB_USER = "postgres"
   $secure = Read-Host "Senha do PostgreSQL" -AsSecureString
   $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
   try { $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
   finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
   $bytes = New-Object byte[] 48
   $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
   $rng.GetBytes($bytes)
   $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
   $rng.Dispose()
   $env:SPRING_PROFILES_ACTIVE = "demo"
   ```
3. Na pasta `backend`, rode `mvn spring-boot:run`. O schema e os dados fictícios da
   demo são inicializados pelo próprio back; não execute manualmente os seeds SQL.
4. Verifique `http://localhost:8080/actuator/health`. Para um banco de produção vazio,
   siga a seção abaixo em vez deste perfil demo.

## Testar a configuração de produção sem dados fictícios

Use um banco local novo/vazio; não reutilize nem limpe uma base que contenha dados que
queira preservar. O perfil `prod` inicializa somente o catálogo e cria o primeiro
administrador informado nas variáveis de ambiente:

```powershell
$env:DB_USER = "postgres"
$secure = Read-Host "Senha do PostgreSQL" -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
$bytes = New-Object byte[] 48
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
$env:ADMIN_EMAIL = Read-Host "E-mail de login do admin"
$secure = Read-Host "Senha inicial do admin (mínimo 16 caracteres)" -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:ADMIN_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
$env:SPRING_PROFILES_ACTIVE = "prod"
Set-Location backend
mvn spring-boot:run
```

Após iniciar, valide `/actuator/health`, entre com o e-mail e senha configurados e
confirme que a lista de usuários contém somente o ADMIN. A senha é segredo: não a
cole em arquivos, commits, prints ou mensagens. O perfil `prod` não apaga contas nem
dados já existentes; se uma base local antiga tiver dados demo, use uma base nova ou
faça a limpeza manual depois de conferir o alvo e ter backup.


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
