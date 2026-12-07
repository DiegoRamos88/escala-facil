# Diretrizes
Leia docs.md antes de alterar funcionalidades. Preserve as regras de negócio e a arquitetura ali definidas. Use nomes de domínio e métodos em português; convenções técnicas de frameworks podem ficar em inglês.
Não autorize mutações ao contratante. Escopo de organização deve ser derivado da identidade autenticada, nunca confiado ao cliente. Toda mutação relevante deve gerar auditoria transacional; nunca sobrescrever o histórico. Não inclua senhas, tokens, dados de pacientes ou escalas reais no Git.
Escreva testes para recusas, reconfirmações, conflitos e autorização. Use commits semânticos e PRs para revisão. Não declare testes executados ou validações realizadas sem evidência.
