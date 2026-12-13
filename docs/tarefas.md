# Tarefas — VerdeHubSkills

Trabalho completo, dividido entre os 3. Cada um entrega a sua parte inteira, com código no GitHub, e todos entendem o todo.

## Andrey — Front-end (completo)

1. Landing, Painel do Talento, Arena de Desafios, Vagas e Ranking, em React.js (para o MVP, o protótipo HTML adaptado é aceito, desde que chame a API).
2. Consumo da API: health, talentos, desafios, vagas e ranking, por HTTP/JSON.
3. Plano B com JSON do seed entregue pela Mariana, se a API não responder.
4. Triagem às cegas no front: não mostrar nome, foto ou gênero no ranking.
5. Deploy do site na Vercel e teste de todas as telas no navegador.
6. Subir o front, o README e o HTML no repositório novo, na organização verdehubskills.

Prazo: front chamando a API na sexta, 11/12. Integração e deploy na Vercel no sábado, 12/12. Ajuste final no domingo, 13/12.

## Ronaldo — Back-end (completo)

1. Instalar Maven e JDK 17 ou superior.
2. Rodar `mvn spring-boot:run` na pasta `backend` e corrigir erros de compilação.
3. Implementar e testar os 5 endpoints do contrato: health, talentos, desafios, vagas e ranking.
4. Implementar o Skill Match como média das proficiências validadas (RN-05).
5. Ligar o PostgreSQL, carregar o seed e testar a integração back-banco.
6. Subir o back no repositório novo, na organização verdehubskills.
7. Subir o diagrama do produto em `docs/`.

Prazo: back rodando e respondendo na sexta, 11/12. Sábado, 12/12, está ocupado o dia todo — sem tarefa no sábado.

**Apresenta o pitch sozinho na terça, 15/12**, na Universidade La Salle, Esteio, Auditório Azul, prédio 1, 5º andar, até 10 minutos, alvo de ensaio 9:30. Ensaios: domingo, 13/12, e segunda, 14/12 (ensaio geral). Deve saber explicar também o front e os dados, não só o back.

## Mariana — Dados (completo)

1. Revisar as 9 tabelas do banco.
2. Seed completo: 3 talentos fictícios do pitch + dataset de demonstração com 20 talentos fictícios por estado, com match abaixo do top 3.
3. Consultas SQL: validar o ranking, o Skill Match e as consultas do `queries.sql`.
4. Conferir se todos os números batem: ranking #087 95,5%, #042 86,7%, #115 86,5%, média 89,6%; 14 trilhas, 14 desafios, 20 vagas.
5. Entregar para o Andrey um JSON com os dados do seed e da demonstração, para o front usar como mock.
6. Criar `docs/dados.md` com os números do seed, o ranking e a regra de que todos os talentos são fictícios.
7. Subir o banco e os dados no repositório novo, na organização verdehubskills.
8. Testar o fluxo de dados com o Andrey no sábado, 12/12, e corrigir divergências entre banco, telas e roteiro.

Prazo: banco conferido e JSON entregue na sexta, 11/12. Teste do fluxo de dados no sábado, 12/12.

## Cronograma

- Quinta, 10/12 à noite: Andrey sobe a documentação e o diagrama
- Sexta, 11/12: cada um sobe a sua parte e testa; decisão do nome final até sexta de manhã
- Sábado, 12/12: Andrey e Mariana integram e testam o fluxo completo e sobem o site na Vercel; Ronaldo sem tarefa
- Domingo, 13/12: correção do que quebrou no sábado; ensaio do pitch do Ronaldo; MVP pronto domingo à noite se a sexta passar no teste do back
- Segunda, 14/12: ensaio geral e ajuste final do demo
- Terça, 15/12: apresentação. Ronaldo apresenta sozinho; Andrey e Mariana assistem e apoiam.
