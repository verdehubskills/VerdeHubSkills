# Contrato de API & Especificacao — VerdeHubSkills MVP

> Este arquivo é uma especificação legada. Para os endpoints, autenticação e payloads atuais, consulte [docs/contrato-api.md](./docs/contrato-api.md).

Este documento centraliza os endpoints REST, payloads JSON e regras de comunicacao entre o Front-end e o Back-end (`verdehubskills-api`) para o Challenge Final.

---

## 0. Healthcheck

### `GET /api/health`

Verifica se a aplicacao esta ativa e conectada ao banco PostgreSQL.

- **Response (200 OK):**
```json
{
  "status": "UP",
  "service": "verdehubskills-api",
  "database": "CONNECTED",
  "timestamp": "2026-12-09T18:00:00-03:00"
}
```

---

## 1. Modulo: Talentos & Perfil

### `GET /api/talentos/{id}`

Retorna os dados cadastrais e o consolidado de competencias de um talento especifico.

- **Response (200 OK):**
```json
{
  "id": 1,
  "codigoAnonimo": "TALENTO-#042",
  "municipio": "Canoas - RS",
  "nivelXp": 350,
  "competencias": [
    {
      "id": 1,
      "nome": "Eficiencia Energetica",
      "categoria": "VERDE",
      "proficiencia": 88
    },
    {
      "id": 2,
      "nome": "Analise de Dados",
      "categoria": "TECNICA",
      "proficiencia": 82
    },
    {
      "id": 3,
      "nome": "Resolucao de Problemas",
      "categoria": "SOCIOEMOCIONAL",
      "proficiencia": 90
    }
  ]
}
```

---

## 2. Modulo: Arena de Desafios Praticos

### `GET /api/desafios`

Lista todos os micro-desafios disponiveis divididos por trilha e categoria.

- **Response (200 OK):**
```json
[
  {
    "id": 101,
    "trilhaId": 2,
    "titulo": "Auditoria Basica de Consumo Solar",
    "categoria": "VERDE",
    "nivelDificuldade": 2,
    "xpRecompensa": 25,
    "descricao": "Analise o consumo de um predio comercial e proponha melhorias solares.",
    "statusSubmissao": "APROVADO"
  }
]
```

### `POST /api/submissoes`

Submete a resolucao de um desafio pratico pelo talento para validacao.

- **Request Body:**
```json
{
  "talentoId": 1,
  "desafioId": 101,
  "urlEntrega": "https://github.com/talento/desafio-solar"
}
```

- **Response (201 Created):**
```json
{
  "submissaoId": 504,
  "talentoId": 1,
  "desafioId": 101,
  "urlEntrega": "https://github.com/talento/desafio-solar",
  "status": "PENDENTE",
  "dataSubmissao": "2026-12-09T18:00:00Z",
  "mensagem": "Submissao enviada com sucesso para validacao."
}
```

---

## 3. Modulo: Vagas e Blind Recruitment

### `GET /api/vagas/{vagaId}/candidatos`

Retorna o ranking de talentos para uma vaga utilizando o calculo de Skill Match e anonimizacao (Blind Recruitment).

- **Response (200 OK):**
```json
{
  "vagaId": 10,
  "tituloCargo": "Tecnico em Eficiencia Energetica & Solar",
  "municipio": "Canoas - RS",
  "modalidade": "Hibrido",
  "totalCandidatos": 3,
  "equidadeTerritorial": "100.0% Canoas / Esteio",
  "ranking": [
    {
      "posicao": 1,
      "codigoAnonimo": "TALENTO-#115",
      "municipio": "Esteio - RS",
      "percentualMatch": 86.5,
      "statusBadge": "Alta Aderencia",
      "dadosPessoaisLiberados": false
    }
  ]
}
```

### `POST /api/recrutamento/solicitar-entrevista`

Solicita a revelacao dos dados de contato de um talento anonimo pelo recrutador e registra a solicitacao.

- **Request Body:**
```json
{
  "vagaId": 10,
  "talentoCodigo": "TALENTO-#042",
  "recrutadorId": 1,
  "recrutadorEmpresa": "Nexo Tecnologia & Sustentabilidade"
}
```

- **Response (200 OK):**
```json
{
  "sucesso": true,
  "solicitacaoId": 2,
  "vagaId": 10,
  "talentoCodigo": "TALENTO-#042",
  "nomeCompleto": "Andrey Gomes Goulart",
  "email": "andrey@email.com",
  "municipio": "Canoas - RS",
  "mensagem": "Dados de contato liberados com sucesso para agendamento."
}
```
