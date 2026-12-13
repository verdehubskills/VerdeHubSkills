# Subir o VerdeHubSkills para o GitHub

O repositório local já está pronto em `D:/gaymes/Nova pasta/VerdeHubSkills`:
branch `main`, histórico iniciado, `.gitignore` conferido e nenhuma senha ou chave
nos arquivos. Falta só criar o repositório remoto e enviar.

## Opção A — pelo site do GitHub (mais simples)

1. Abra https://github.com/new
2. Nome: `verdehubskills` · Visibilidade: **Public** (o Render lê repositório público no plano free)
3. **Não** marque "Add a README", `.gitignore` nem licença — o projeto já tem os seus.
4. Clique em **Create repository** e copie o endereço HTTPS que aparece.
5. No terminal, dentro de `D:/gaymes/Nova pasta/VerdeHubSkills`:

```bat
git remote add origin https://github.com/SEU-USUARIO/verdehubskills.git
git push -u origin main
```

Na primeira vez o GitHub pede login. Use o navegador (Git Credential Manager abre
sozinho no Windows) ou um Personal Access Token no lugar da senha
(GitHub > Settings > Developer settings > Personal access tokens > Tokens (classic) > `repo`).

## Opção B — pelo GitHub CLI

```bat
winget install --id GitHub.cli
gh auth login
cd /d "D:/gaymes/Nova pasta/VerdeHubSkills"
gh repo create verdehubskills --public --source=. --remote=origin --push
```

## Depois de subir

- Confira em https://github.com/SEU-USUARIO/verdehubskills se aparecem 90 arquivos e as pastas
  `backend`, `frontend`, `database`, `docs`, `data`, `server`.
- Deploy: siga o `DEPLOY.md` (Render Blueprint lê o `render.yaml` da raiz).
- Nada de `.env`, chave Gemini ou senha real no repositório: as variáveis ficam no Render.

## Comandos do dia a dia

```bat
git status
git add -A
git commit -m "assunto curto no imperativo"
git push
```
