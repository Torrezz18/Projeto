# Relatório de Funcionalidades — Gestão de Colónias e Missões Planetárias

Resumo do levantamento funcional e dos testes executados na branch `melhorias-finais` (compilação e execução em pasta temporária, sem alterar `dados_colonias.dat`).

## Tabela de Funcionalidades

| Funcionalidade | Perfil | Implementada | Observações |
| :--- | :--- | :---: | :--- |
| Autenticar-se no sistema | Habitante | sim | Testado login por email/password em `Main` (`helena@colonias.pt`). |
| Ver e editar dados pessoais | Habitante | sim | Testada consulta e alteração de nome, bem como rejeição de email inválido ou duplicado (`MenuHabitante`). Apenas nome, email e password são editáveis na consola. |
| Ver as missões em que participa | Habitante | sim | Testada listagem de missões associadas ao habitante (`Mapeamento Sul II`). |
| Consultar estatísticas pessoais | Habitante | sim | Testada contagem de missões realizadas (`1`), descobertas (`1`) e respetiva lista. |
| Autenticar-se no sistema | Gestor | sim | Testado login por email/password (`sofia.gestor@colonias.pt`). |
| Criar e gerir missões (adicionar/remover participantes) | Gestor | sim | Testada criação, edição de designação/objetivo (com mensagens diferenciadas), adição de participantes da mesma colónia, rejeição de outra colónia e remoção de participantes. |
| Registar descobertas | Gestor | sim | Testado bloqueio em missão `Planeada`, validação estrita de datas (`dd/mm/aaaa`, rejeitando datas inválidas e futuras) e registo/consulta de descobertas. |
| Acompanhar progresso e estado das missões | Gestor | sim | Testada listagem detalhada, transição `Planeada` ↔ `Em curso` → `Concluída`, bloqueio de regresso a `Planeada` quando há descobertas e bloqueio de alteração após `Concluída`. |
| Autenticar-se no sistema | Administrador | sim | Testado login por email/password (`admin@colonias.pt`) e rejeição de credenciais inválidas. |
| Adicionar/remover habitantes e gestores | Administrador | sim | Testado registo dos 3 tipos (`Cientista`, `Engenheiro`, `Explorador`), remoção de habitante, registo/remoção de gestores (com proteção se tiverem missões), registo de administrador e listagem de contas sem passwords (opção `5`). |
| Criar e gerir colónias | Administrador | sim | Testada criação, listagem, consulta de detalhes, edição (com mensagens precisas para aceitação/recusa) e remoção (bloqueada se houver habitantes/missões). |
| Monitorizar estatísticas e progresso das missões | Administrador | sim | Testada monitorização por estado (`Planeadas`, `Em curso`, `Concluídas`) e estatísticas globais de habitantes, colónias, gestores e descobertas. |
| Back-end e front-end em pacotes distintos | Requisito técnico | sim | Pacotes `backend` e `frontend` separados; `backend` sem `Scanner` nem `System.out`. |
| Interface em modo de texto | Requisito técnico | sim | Menus interativos em consola (`Consola`, `Main`, `MenuAdministrador`, `MenuGestor`, `MenuHabitante`). |
| Persistência em ficheiros | Requisito técnico | sim | Testada gravação (opção `4` e ao terminar), reabertura a partir de `dados_colonias.dat` e reposição dos contadores estáticos de IDs (`Colonia` ID `4`, `Habitante` ID `8`, `Missao` ID `5`). |
| Robustez e não duplicação | Requisito técnico | sim | Confirmado tratamento de letras em campos numéricos, emails/nomes/designações duplicadas, datas inválidas/futuras e IDs inexistentes. Nota: `Ctrl+C` (shutdown hook) e arranque com ficheiro corrompido não foram testados. |
