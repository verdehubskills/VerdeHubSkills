# Regras de negócio — VerdeHubSkills

Regras RN-01 a RN-15. Se uma sugestão contrariar uma regra abaixo, a regra vence.

## RN-01 — Prova prática, não currículo
Nenhum talento entra no ranking só por currículo. Só entra competência validada por entrega aprovada em um micro-desafio. Currículo, foto e texto livre não geram proficiência.

## RN-02 — Validação manual
Uma submissão nasce com status `Pendente`. Um mentor valida e muda para `Aprovado` ou mantém pendente. Não existe validação automática por IA no MVP.

## RN-03 — Submissão aprovada vira competência comprovada
Quando a submissão é aprovada, a competência do desafio vira `TalentoCompetencia` com `validada = true` e `proficiencia` de 0 a 100. Submissão pendente não gera competência validada e não conta no match.

## RN-04 — XP por desafio
Cada desafio tem XP fixo, dado na conclusão aprovada: 101 = +25 XP, 102 = +35 XP, 103 = +50 XP. XP é soma das entregas aprovadas, não é nota. Não invente XP de outros desafios.

## RN-05 — Skill Match é a média das proficiências validadas
`Skill Match = média das proficiências validadas do talento` (0 a 100, em %). Exemplo: Organização 95 e Comunicação 96, média 95,5%. A ponderação por `peso_exigido` da tabela `vagas_competencias` é um próximo passo, não o estado atual.

## RN-06 — Ranking
O ranking de uma vaga ordena os talentos por Skill Match, do maior para o menor. Empate não está definido — não invente regra de desempate. Top 3 da vaga 10: #087 95,5%, #042 86,7%, #115 86,5%. Média do top 3: 89,6%.

## RN-07 — Triagem às cegas
Na primeira triagem, o recrutador vê apenas: código do talento (ex.: `TALENTO-#087`), cidade, XP, competências validadas com proficiência e entregas dos desafios (com URL). Ele **não** vê: nome, foto, gênero, CEP, idade, escola ou endereço. Nenhum endpoint de ranking pode devolver nome, foto ou gênero.

## RN-08 — Desbloqueio do nome
O nome só é desbloqueado quando a entrevista é solicitada (`SolicitacaoEntrevista`). Antes disso, só o código. Depois da solicitação, o status vai para o Kanban: Aguardando agendamento → Confirmada → Concluída / Contratada.

## RN-09 — Transparência de status
O talento sempre sabe o status da submissão: `Pendente` ou `Aprovado`. O recrutador sempre vê o match em % e as evidências. Nunca esconda o status ou mostre um match sem evidência.

## RN-10 — Trilhas e desafios
Uma trilha tem vários desafios (1-N). Um desafio pertence a uma única trilha. Um talento pode fazer vários desafios, um por submissão. Trilhas: 1. Tecnologia para um Futuro Sustentável; 2. Eficiência Energética & Solar; 3. Comunicação e Resolução de Problemas.

## RN-11 — Vagas
Uma vaga tem título, empresa, cidade, modalidade (presencial, híbrido ou remoto) e status (ativa ou não). Uma vaga exige várias competências (`vagas_competencias`, com `peso_exigido`). Vagas: 10 e 11, ambas ativas.

## RN-12 — Escopo genérico
A plataforma é para qualquer empresa, em qualquer cidade. Canoas e Esteio (RS) são apenas a origem dos dados de demonstração, **não** são o limite do mercado. Não use Canoas e Esteio como foco, slogan ou filtro padrão. Filtro padrão de cidade: "Todas as cidades".

## RN-13 — Sem parceria inventada
Não existe parceria formal com Petrobras, Instituto Eldorado ou qualquer outra empresa. Não cite nenhuma parceria. Empresas de exemplo: Nexo Tecnologia & Sustentabilidade (vaga 10) e Raiz Circular (vaga 11).

## RN-14 — Catálogo público e envio autenticado
Vagas, trilhas e desafios podem ser consultados sem cadastro. Enviar uma entrega ou registrar progresso exige uma sessão de TALENTO; o servidor associa a entrega ao talento do token e nunca aceita identidade escolhida pelo cliente.

## RN-15 — CNPJ de recrutador
O ADMIN informa CNPJ numérico válido de 14 dígitos, com dígitos verificadores oficiais. A interface exibe a máscara brasileira; sequências repetidas e números inválidos são rejeitados no front-end e no servidor.

## RN-16 — Detalhes da candidatura e triagem às cegas
O recrutador dono da vaga (ou o ADMIN) pode consultar competências, trilhas, XP, entregas e recomendação de IA vinculadas a uma candidatura. Antes da solicitação de entrevista, o detalhe não inclui nome, foto, gênero, e-mail, telefone, CEP ou endereço. Candidaturas são deduplicadas pela chave talento + vaga; perfis sem candidatura não são repetidos na lista de candidaturas recebidas.

## RN-14 — Todos os talentos são fictícios
Os talentos do seed e do dataset de demonstração são personas fictícias de demonstração. Ninguém é usuário real. O dataset de demonstração tem 20 talentos fictícios por estado, gerados para demonstração, e devem ser rotulados como demonstração em todas as telas e no README. Nunca afirme que são usuários reais. Os 3 do seed continuam no topo do ranking: #087 95,5%, #042 86,7%, #115 86,5%. Os outros 17 por estado têm match abaixo do top 3. Não invente vaga ou empresa nova para esses talentos: use as vagas 10 e 11.

## RN-15 — O que é "pronto"
"Pronto" significa: fluxo completo e funcional (trilha → desafio → validação → match → triagem às cegas → entrevista), com front chamando a API e back falando com o banco. "Pronto" não significa todas as funções imagináveis, nem 100% dos testes.

## RN-16 — Produção sem dados fictícios
O perfil `prod` não carrega talentos, contas, vagas, candidaturas, entrevistas ou submissões de demonstração. Ele inicializa somente o catálogo de trilhas e desafios. O perfil `demo` preserva o seed completo para testes e apresentações. Ao apontar produção para um banco antigo, os dados já existentes não são apagados automaticamente.


## Vagas, trilhas e destaque no match

O dataset de demonstração tem 20 vagas diferentes e 14 trilhas. Cada vaga indica as trilhas relacionadas e as competências exigidas, com pesos. Cada trilha concluída gera competência validada e XP para o talento. Conforme a RN-05, o Skill Match é a média das proficiências validadas; por isso, quem concluiu mais trilhas relacionadas à vaga tem mais competências validadas, maior destaque no match e, em caso de empate no match, aparece antes no ranking. Na triagem às cegas, o recrutador vê código, cidade, XP, trilhas concluídas e Skill Match, sem nome, foto ou gênero. O nome só é liberado após a solicitação de entrevista.
