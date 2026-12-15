# Contrato de API — VerdeHubSkills

As rotas e formatos abaixo são o contrato atual; mudanças devem ser documentadas e manter a autorização por papel.

## Base e formato

- Back-end Java com Spring Boot, porta 8080
- REST, JSON, UTF-8
- Respostas de sucesso: `200 OK`
- Erros: `400` entrada inválida, `401` sem autenticação, `403` sem permissão, `404` recurso inexistente, `409` conflito e `500` erro interno. Respostas em JSON, sem stack trace.
- Pacote Java da versão 2: `com.verdehubskills.api`
- Banco: PostgreSQL, `localhost:5432/verdehubskills`

## Endpoints principais

### 1. `GET /actuator/health` — saúde da API
Resposta 200:
```json
{"status": "UP"}
```
Primeiro teste de integração. Se não responder UP, o back não está no ar.

### 1.1. `POST /api/auth/cadastro/codigo` — verificar e-mail do cadastro
Público. Recebe `{"email":"..."}` e envia um código de 6 dígitos válido por 10 minutos.
O endpoint responde com a mesma mensagem genérica para não revelar se o e-mail já tem conta.
Reenvio limitado a 1 por minuto por finalidade e 5 por hora por endereço. A API Java nunca
retorna o código. Somente o mock local, restrito a `127.0.0.1` e iniciado com
`VERDEHUB_MOCK_SHOW_CODES=true`, retorna `codigoDemo` para facilitar testes.

### 1.2. `POST /api/auth/cadastro` — criar conta de talento
Cadastro público cria sempre o papel `TALENTO`. Exige `codigoEmail` válido, enviado para o
mesmo e-mail do cadastro. O campo `cpf` é obrigatório, aceita
11 dígitos ou a máscara `000.000.000-00`, valida os dígitos verificadores e deve ser
único. Responde `201` com token de acesso; CPF inválido retorna `400` e CPF/e-mail
duplicado retorna `409`.

### 1.3. `POST /api/auth/login` — entrar
Aceita `identificador` com e-mail ou CPF. Para compatibilidade, os campos `email` e
`cpf` também são aceitos como identificador. Senha ou identificador inválido retorna
`401`.

### 2. `GET /api/talentos/{id}` — perfil e competências validadas
Parâmetro: `id` é o id numérico do talento no banco (ex.: `1`, `2`, `3`), não o código `#087`.

Resposta 200, exemplo do talento #087:
```json
{
  "id": 1,
  "codigo": "TALENTO-#087",
  "nome": "Mariana Machado",
  "municipio": "Canoas",
  "xp": 290,
  "nivel": 3,
  "competencias": [
    {"nome": "Organização", "proficiencia": 95, "validada": true},
    {"nome": "Comunicação", "proficiencia": 96, "validada": true}
  ]
}
```
Só devolve competências com `validada = true`. 404 se o id não existir.

### 3. `GET /api/desafios` — lista de micro-desafios
Público, somente catálogo. O status é genérico e não representa entregas de outros talentos.
Resposta 200:
```json
[
  {"id": 101, "trilhaId": 2, "titulo": "Auditoria Básica de Consumo Solar", "nivel": 1, "xpRecompensa": 25},
  {"id": 102, "trilhaId": 1, "titulo": "Mapeie o impacto ambiental", "nivel": 2, "xpRecompensa": 35},
  {"id": 103, "trilhaId": 1, "titulo": "Crie um painel de indicadores ESG", "nivel": 3, "xpRecompensa": 50}
]
```
Campos obrigatórios: `id`, `trilhaId`, `titulo`, `xpRecompensa`. Não invente desafio novo.

### 4. `GET /api/trilhas` — catálogo de trilhas

Público, somente catálogo, sem perfis, candidaturas ou dados de submissões. Resposta 200:
```json
[
  {"id": 1, "titulo": "Tecnologia para um Futuro Sustentável", "area": "Tech & Dados"}
]
```
O endpoint expõe somente o catálogo, sem perfis, candidaturas ou dados de submissões.

### 5. `GET /api/vagas` — vagas abertas com requisitos
Público, somente vagas ativas.
Resposta 200:
```json
[
  {
    "id": 10,
    "titulo": "Técnico em Eficiência Energética & Solar",
    "empresa": "Nexo Tecnologia & Sustentabilidade",
    "municipio": "Canoas",
    "modalidade": "híbrido",
    "status": "ATIVA",
    "descricao": "Descrição e responsabilidades cadastradas pela empresa.",
    "competenciasExigidas": [{"nome": "Eficiência energética", "peso": 50}],
    "faixaSalarial": null,
    "tipoContrato": null,
    "jornada": null,
    "beneficios": null,
    "prazoCandidatura": null
  }
]
```
Só devolve vagas ativas.
O cadastro de vaga requer título, município, modalidade, descrição e ao menos uma competência exigida com peso entre 1 e 100. Faixa salarial, tipo de contrato, jornada, benefícios e prazo são opcionais. `POST /api/vagas` exige papel `RECRUTADOR`; a empresa vem da conta autenticada. Os pesos descrevem os requisitos e não alteram o Skill Match, que permanece a média das proficiências validadas.

### 5.1 `POST /api/submissoes` — enviar entrega de desafio
Requer token de papel `TALENTO`. O `talentoId` é sempre obtido do token; o servidor ignora qualquer id de talento enviado pelo cliente. Sem autenticação responde `401`; outros papéis recebem `403`.

Resposta `201` inclui `analiseIA` (nota e feedback da pré-validação), além do estado pendente. A análise não aprova a entrega nem concede XP.

### 6. `GET /api/ranking?vaga={id}` — ranking por Skill Match, sem dados pessoais
Parâmetro obrigatório: `vaga` é o id da vaga (ex.: `?vaga=10`).

Resposta 200, exemplo da vaga 10:
```json
[
  {"posicao": 1, "codigo": "TALENTO-#087", "municipio": "Canoas", "xp": 290, "match": 95.5},
  {"posicao": 2, "codigo": "TALENTO-#042", "municipio": "Canoas", "xp": 350, "match": 86.7},
  {"posicao": 3, "codigo": "TALENTO-#115", "municipio": "Esteio", "xp": 410, "match": 86.5}
]
```
Este endpoint **nunca** devolve `nome`, `foto`, `genero` ou `cep`. Só `codigo`, `municipio`, `xp` e `match`.
Cálculo do `match`: média das proficiências validadas (RN-05). Ordenado do maior para o menor.

### 7. `GET /api/candidaturas` — candidaturas do próprio talento
Requer token `TALENTO` e devolve somente as candidaturas da conta autenticada. Cada item inclui `vaga`, `empresa`, `municipio`, `modalidade`, `status` e `entrevista` (data/hora quando confirmada).

### 7.1. `POST /api/candidaturas` — candidatar-se a uma vaga
Requer token `TALENTO`; o servidor usa o talento do token e aceita `vagaId` no corpo.
Uma nova candidatura responde `201`; repetir a candidatura do mesmo talento para a
mesma vaga responde `409`.

### 7.2. Triagem e entrevista da candidatura
`GET /api/candidaturas/vaga?vaga={id}` requer `RECRUTADOR` ou `ADMIN`; o recrutador só
consulta vagas próprias. Retorna dados anônimos antes da entrevista. `nomeDesbloqueado`
só é incluído depois que a entrevista é solicitada; o e-mail também só é retornado
após essa solicitação.

`POST /api/candidaturas/entrevista` também exige `RECRUTADOR` ou `ADMIN`, recebe
`vagaId` e `talentoId` e retorna nome e e-mail após registrar a solicitação.

### 8. `GET /api/candidaturas/detalhes?vagaId={id}&talentoId={id}`
Requer papel `RECRUTADOR` ou `ADMIN`; o recrutador só consulta candidatura de vaga própria. Resposta inclui competências validadas e faltantes para a vaga, trilhas iniciadas/concluídas, XP, entregas e pré-validação de IA. Antes da entrevista não inclui nome, foto, gênero, e-mail, telefone, CEP ou endereço. Uma candidatura inexistente retorna `404`.

### 8.1. Revisão de entregas
`GET /api/validacao/submissoes` e `POST /api/validacao/submissoes/{id}/aprovar` ou `/reprovar` exigem `RECRUTADOR` ou `ADMIN`. O recrutador só revisa entregas de talentos que se candidataram a uma vaga própria; o servidor repete essa checagem em cada ação. Aprovar credita o XP do desafio e registra a competência; o progresso da trilha é derivado das entregas aprovadas. Reprovar não credita XP e permite nova entrega.

### 8.2. Códigos de segurança por e-mail
`POST /api/auth/trocar-senha/codigo` e `POST /api/auth/excluir-conta/codigo` exigem autenticação
de `TALENTO` ou `RECRUTADOR` e enviam um código ao e-mail da conta. ADMIN não usa esses fluxos.
Os códigos expiram em 10 minutos, são de uso único, armazenados como hash e limitados a 5
tentativas; reenvios têm limite de 1 por minuto e 5 por hora por endereço. Códigos expirados são
removidos periodicamente.

### 8.3. `POST /api/auth/trocar-senha`
Requer autenticação e recebe `senhaAtual`, `novaSenha` (mínimo de 8 caracteres) e `codigo`.
Disponível para contas de talento e recrutador; senha temporária continua bloqueando as demais
rotas até ser trocada, mas permite solicitar o código e concluir a troca.

### 8.4. `DELETE /api/lgpd/conta`
Requer autenticação de talento ou recrutador e recebe `senha` e `codigo` de exclusão enviados
ao e-mail da conta. ADMIN não pode excluir a conta por esse fluxo.

### 8.5. Configuração do Resend
Configure `RESEND_API_KEY` e `EMAIL_FROM` como variáveis de ambiente no Render. `EMAIL_FROM`
deve ser um remetente/domínio verificado no Resend. A aplicação não tem chave ou remetente
fallback; sem configuração, os pedidos de código respondem com `503`.

### 9. `POST /api/admin/recrutadores` — criar recrutador
Somente `ADMIN`. `cnpj` é obrigatório e aceita 14 dígitos numéricos, com ou sem máscara `00.000.000/0000-00`. Sequências repetidas e dígitos verificadores inválidos retornam `400`.

## Banco de dados — estruturas principais

`talentos`, `competencias`, `talento_competencias`, `trilhas`, `desafios`, `vagas`, `vagas_competencias`, `submissoes`, `solicitacoes_entrevista`.

- `talentos`: id, codigo, nome, municipio, xp, nivel
- `email_verification_codes`: e-mail destinatário, finalidade, hash do código, validade, tentativas e consumo.
- `competencias`: id, nome, categoria (Tecnica / Verde / Socio-emocional)
- `talento_competencias`: talento_id, competencia_id, proficiencia (0-100), validada (boolean)
- `trilhas`: id, titulo, area
- `desafios`: id, trilha_id, titulo, nivel, xp_recompensa, descricao
- `vagas`: id, titulo, empresa, municipio, modalidade, status
- `vagas_competencias`: vaga_id, competencia_id, peso_exigido (usado só no próximo passo, não no cálculo atual)
- `submissoes`: id, talento_id, desafio_id, url_entrega, status, resumo, `nota_ia`, `feedback_ia`, data_submissao e xp_creditado
- `solicitacoes_entrevista`: id, vaga_id, talento_id, status, desbloqueado_em

## Arquitetura

Front (React.js) chama a API REST por HTTP/JSON. O front **nunca** fala direto com o banco. Back (Java / Spring Boot, JPA) fala com o PostgreSQL.

Fluxo completo, em 6 passos: 1. Trilha → 2. Desafio → 3. Validação → 4. Skill Match → 5. Triagem às cegas → 6. Entrevista (Kanban: Aguardando, Confirmada, Concluída / Contratada).

## Implementação

- Back-end: Java 17 / Spring Boot 3.3.5, pacote `com.verdehubskills.api`.
- Front-end: HTML, CSS e JavaScript; o Maven copia os arquivos de `frontend/` para os recursos estáticos do build.
- O mock Python mantém os mesmos controles de catálogo público, submissão restrita a talentos e acesso do recrutador por vaga.
