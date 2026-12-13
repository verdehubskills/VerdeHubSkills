# ADR 0005 — LGPD: consentimento explícito e exclusão em duas etapas

- **Status:** aceito
- **Data:** 2025-12
- **Contexto:** a plataforma guarda dados pessoais sensíveis ao processo seletivo (nome, contato,
  endereço, foto, currículo). A banca e o público exigem conformidade com a Lei 13.709/2018.

## Decisão

1. **Consentimento é registro, não caixa de seleção.** Cada finalidade (`TERMOS_E_PRIVACIDADE`,
   `MARKETING`) grava uma linha com versão do documento, data, IP e aceite `true`/`false`.
   A escolha de marketing é registrada **sempre** — aceitar ou recusar é uma manifestação
   explícita do titular (art. 8º), e a ausência de escolha não é o mesmo que recusa.
2. **Uma linha por finalidade.** Registrar de novo substitui a anterior; o histórico de
   auditoria fica em `auditoria_tratamento`, não em consentimentos duplicados.
3. **Exclusão em duas etapas.** O titular pede a exclusão: os dados pessoais são anonimizados,
   a senha é apagada e o acesso é encerrado, mas a conta continua na lista do admin. O admin
   conclui com `PATCH /api/admin/usuarios/{id}/eliminar`, que apaga usuário, talento, trilhas,
   competências e entregas. Isso mantém rastreabilidade para quem ainda tem obrigação legal
   de guardar registro (art. 16) sem manter dado pessoal ativo.
4. **Direitos do titular em tela.** `GET /api/lgpd/meus-dados` devolve tudo o que a plataforma
   guarda (perfil, currículo, consentimentos, situação de moderação), com botão de correção.
5. **Editar o perfil não derruba a aprovação.** Moderação é decisão do admin; o titular corrigir
   um telefone não devolve o perfil para a fila.

## Consequências

- O admin precisa de uma tela para concluir exclusões (feito: botão "Eliminar definitivamente").
- O consentimento de marketing pode ser revisto a qualquer momento, com botão Aceitar/Recusar
  refletindo o estado atual.
- DPO divulgado em `dpo@verdehubskills.com.br`, Termos e Política publicados no próprio site.
