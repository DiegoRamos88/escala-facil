# EscalaFácil
Aplicação web para substituir escalas manuscritas compartilhadas por WhatsApp. ODS 3: contribuição indireta à continuidade da assistência, sem promessa clínica.

## Arquitetura
Monólito modular em camadas: Angular 21 (apresentação), API REST Spring Boot 3.5 / Java 21 (comunicação), serviços de domínio (negócio), JPA e PostgreSQL com Flyway (persistência). Testes JUnit 5.
## Regras
- Organização delimita todos os acessos. Cuidador responsável organiza, atribui, modifica e publica escalas; também realiza plantões. Pode haver vários responsáveis.
- Cuidador consulta calendário e confirma ou recusa apenas seus plantões; recusa exige motivo. Contratante consulta calendário publicado e histórico, exclusivamente em leitura.
- Calendário mensal completo para todos: nome e sobrenome, cor individual consistente, horário inicial, estado textual e legenda.
- Alteração relevante (profissional ou horário) exige nova confirmação e preserva a decisão anterior. Atribuições, recusas, confirmações, substituições e publicação são auditadas com autor, instante e valores anteriores/novos, na mesma transação. Histórico somente de acréscimo.
- Impedir sobreposição de plantões da mesma profissional. Validar no servidor e autorizar cada operação.
## Qualidade
Senhas com hash robusto via Spring Security; HTTPS em hospedagem, consultas parametrizadas, validação e escape de saída. Não publicar dados reais ou segredos. Interface responsiva, controles de 44px, contraste e estados também textuais. Meta de carregamento inferior a 3 segundos em conexão móvel, a verificar.
## Status
Desenvolvimento incremental; testes de campo ainda não realizados. Dados de demonstração exclusivamente fictícios.
