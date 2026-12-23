package frontend;

import backend.Administrador;
import backend.Colonia;
import backend.EstadoMissao;
import backend.GestorColonia;
import backend.Habitante;
import backend.Missao;
import backend.Sistema;
import java.util.List;

/**
 * Menu de interação em modo texto para o perfil Administrador.
 * Permite gerir habitantes, gestores, administradores, colónias e monitorizar missões.
 */
public class MenuAdministrador {

    private final Sistema sistema;
    private final Consola consola;
    private final Administrador adminAutenticado;

    public MenuAdministrador(Sistema sistema, Consola consola, Administrador adminAutenticado) {
        this.sistema = sistema;
        this.consola = consola;
        this.adminAutenticado = adminAutenticado;
    }

    public void executar() {
        int opcao;
        do {
            sistema.sincronizarContadoresMissoes();
            consola.imprimirCabecalho("MENU DO ADMINISTRADOR - " + adminAutenticado.getNome());
            consola.escreverLinha("  1. Adicionar / Remover Habitantes e Gestores");
            consola.escreverLinha("  2. Criar e Gerir Colónias");
            consola.escreverLinha("  3. Monitorizar Progresso das Missões");
            consola.escreverLinha("  4. Consultar Estatísticas");
            consola.escreverLinha("  5. Consultar contas registadas no sistema");
            consola.escreverLinha("  0. Terminar sessão");
            consola.imprimirSeparador();

            opcao = consola.lerInteiro("Escolha uma opção: ", 0, 5);

            switch (opcao) {
                case 1:
                    menuHabitantesEGestores();
                    break;
                case 2:
                    menuColonias();
                    break;
                case 3:
                    monitorizarMissoes();
                    break;
                case 4:
                    consultarEstatisticas();
                    break;
                case 5:
                    consultarContasRegistadas();
                    break;
                case 0:
                    consola.escreverLinha("Sessão de administrador terminada.");
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
    }

    private void menuHabitantesEGestores() {
        int op;
        do {
            consola.imprimirSubcabecalho("GESTÃO DE HABITANTES, GESTORES E ADMINISTRADORES");
            consola.escreverLinha("  1. Adicionar novo Habitante (Cientista / Engenheiro / Explorador)");
            consola.escreverLinha("  2. Remover Habitante");
            consola.escreverLinha("  3. Listar todos os Habitantes");
            consola.escreverLinha("  4. Adicionar novo Gestor de Colónia");
            consola.escreverLinha("  5. Remover Gestor de Colónia");
            consola.escreverLinha("  6. Listar todos os Gestores de Colónia");
            consola.escreverLinha("  7. Adicionar novo Administrador");
            consola.escreverLinha("  0. Voltar");
            consola.imprimirSeparador();

            op = consola.lerInteiro("Escolha uma opção: ", 0, 7);

            switch (op) {
                case 1:
                    adicionarHabitante();
                    break;
                case 2:
                    removerHabitante();
                    break;
                case 3:
                    listarTodosHabitantes();
                    break;
                case 4:
                    adicionarGestor();
                    break;
                case 5:
                    removerGestor();
                    break;
                case 6:
                    listarTodosGestores();
                    break;
                case 7:
                    adicionarAdministrador();
                    break;
                default:
                    break;
            }
        } while (op != 0);
    }

    private void adicionarHabitante() {
        consola.imprimirSubcabecalho("ADICIONAR NOVO HABITANTE");
        List<Colonia> colonias = sistema.listarColonias();
        if (colonias.isEmpty()) {
            consola.escreverErro("Não existem colónias registadas. Crie primeiro uma colónia.");
            consola.pausar();
            return;
        }

        consola.escreverLinha("Colónias disponíveis:");
        for (Colonia c : colonias) {
            consola.escreverLinha("  " + c.toString());
        }
        int idColonia = consola.lerInteiro("ID da Colónia de destino: ");
        if (sistema.obterColonia(idColonia) == null) {
            consola.escreverErro("Colónia não encontrada.");
            consola.pausar();
            return;
        }

        String nome = consola.lerStringNaoVazia("Nome completo: ");
        String email = consola.lerEmail("Email institucional: ");
        if (sistema.emailJaRegistado(email)) {
            consola.escreverErro("Já existe um utilizador registado com esse email.");
            consola.pausar();
            return;
        }
        String password = consola.lerStringNaoVazia("Password de acesso: ");

        consola.escreverLinha("Profissão principal:");
        consola.escreverLinha("  1. Cientista");
        consola.escreverLinha("  2. Engenheiro");
        consola.escreverLinha("  3. Explorador");
        int tipo = consola.lerInteiro("Selecione o tipo (1-3): ", 1, 3);

        Habitante novo;
        if (tipo == 1) {
            String area = consola.lerStringNaoVazia("Área científica principal: ");
            novo = sistema.registarCientista(nome, email, password, idColonia, area);
        } else if (tipo == 2) {
            String esp = consola.lerStringNaoVazia("Especialidade técnica: ");
            novo = sistema.registarEngenheiro(nome, email, password, idColonia, esp);
        } else {
            novo = sistema.registarExplorador(nome, email, password, idColonia);
        }

        if (novo != null) {
            consola.escreverSucesso("Habitante registado com ID " + novo.getId() + ".");
        } else {
            consola.escreverErro("Não foi possível registar o habitante.");
        }
        consola.pausar();
    }

    private void removerHabitante() {
        consola.imprimirSubcabecalho("REMOVER HABITANTE");
        List<Habitante> lista = sistema.listarHabitantes();
        if (lista.isEmpty()) {
            consola.escreverLinha("Não existem habitantes registados.");
            consola.pausar();
            return;
        }
        for (Habitante h : lista) {
            consola.escreverLinha("  " + h.toString());
        }
        int idHab = consola.lerInteiro("ID do Habitante a remover (0 para cancelar): ");
        if (idHab == 0) {
            return;
        }
        if (sistema.removerHabitante(idHab)) {
            consola.escreverSucesso("Habitante removido com sucesso.");
        } else {
            consola.escreverErro("Habitante não encontrado com esse ID.");
        }
        consola.pausar();
    }

    private void listarTodosHabitantes() {
        consola.imprimirSubcabecalho("LISTA DE HABITANTES");
        List<Habitante> lista = sistema.listarHabitantes();
        if (lista.isEmpty()) {
            consola.escreverLinha("Não existem habitantes registados.");
        } else {
            for (Habitante h : lista) {
                consola.escreverLinha("  " + h.toString());
            }
        }
        consola.pausar();
    }

    private void adicionarGestor() {
        consola.imprimirSubcabecalho("ADICIONAR NOVO GESTOR DE COLÓNIA");
        String nome = consola.lerStringNaoVazia("Nome completo: ");
        String email = consola.lerEmail("Email: ");
        if (sistema.emailJaRegistado(email)) {
            consola.escreverErro("Já existe um utilizador registado com esse email.");
            consola.pausar();
            return;
        }
        String password = consola.lerStringNaoVazia("Password de acesso: ");

        GestorColonia novo = sistema.registarGestor(nome, email, password);
        if (novo != null) {
            consola.escreverSucesso("Gestor registado com ID " + novo.getId() + ".");
        } else {
            consola.escreverErro("Não foi possível registar o gestor.");
        }
        consola.pausar();
    }

    private void removerGestor() {
        consola.imprimirSubcabecalho("REMOVER GESTOR DE COLÓNIA");
        List<GestorColonia> lista = sistema.listarGestores();
        if (lista.isEmpty()) {
            consola.escreverLinha("Não existem gestores registados.");
            consola.pausar();
            return;
        }
        for (GestorColonia g : lista) {
            consola.escreverLinha("  " + g.toString());
        }
        int idGestor = consola.lerInteiro("ID do Gestor a remover (0 para cancelar): ");
        if (idGestor == 0) {
            return;
        }
        if (sistema.removerGestor(idGestor)) {
            consola.escreverSucesso("Gestor removido com sucesso.");
        } else {
            consola.escreverErro("Não é possível remover (gestor inexistente ou com missões associadas).");
        }
        consola.pausar();
    }

    private void listarTodosGestores() {
        consola.imprimirSubcabecalho("LISTA DE GESTORES DE COLÓNIA");
        List<GestorColonia> lista = sistema.listarGestores();
        if (lista.isEmpty()) {
            consola.escreverLinha("Não existem gestores registados.");
        } else {
            for (GestorColonia g : lista) {
                consola.escreverLinha("  " + g.toString());
            }
        }
        consola.pausar();
    }

    private void adicionarAdministrador() {
        consola.imprimirSubcabecalho("ADICIONAR NOVO ADMINISTRADOR");
        String nome = consola.lerStringNaoVazia("Nome completo: ");
        String email = consola.lerEmail("Email: ");
        if (sistema.emailJaRegistado(email)) {
            consola.escreverErro("Já existe um utilizador registado com esse email.");
            consola.pausar();
            return;
        }
        String password = consola.lerStringNaoVazia("Password de acesso: ");

        Administrador novo = sistema.registarAdministrador(nome, email, password);
        if (novo != null) {
            consola.escreverSucesso("Administrador registado com ID " + novo.getId() + ".");
        } else {
            consola.escreverErro("Não foi possível registar o administrador.");
        }
        consola.pausar();
    }

    private void menuColonias() {
        int op;
        do {
            consola.imprimirSubcabecalho("CRIAR E GERIR COLÓNIAS");
            consola.escreverLinha("  1. Criar nova Colónia");
            consola.escreverLinha("  2. Listar todas as Colónias");
            consola.escreverLinha("  3. Consultar detalhes de uma Colónia");
            consola.escreverLinha("  4. Editar dados de uma Colónia");
            consola.escreverLinha("  5. Remover Colónia");
            consola.escreverLinha("  0. Voltar");
            consola.imprimirSeparador();

            op = consola.lerInteiro("Escolha uma opção: ", 0, 5);

            switch (op) {
                case 1:
                    criarColonia();
                    break;
                case 2:
                    listarColonias();
                    break;
                case 3:
                    consultarDetalhesColonia();
                    break;
                case 4:
                    editarColonia();
                    break;
                case 5:
                    removerColonia();
                    break;
                default:
                    break;
            }
        } while (op != 0);
    }

    private void criarColonia() {
        consola.imprimirSubcabecalho("CRIAR NOVA COLÓNIA");
        String nome = consola.lerStringNaoVazia("Nome da colónia: ");
        if (sistema.existeColoniaComNome(nome)) {
            consola.escreverErro("Já existe uma colónia com o nome '" + nome + "'.");
            consola.pausar();
            return;
        }
        String planeta = consola.lerStringNaoVazia("Planeta: ");

        Colonia nova = sistema.criarColonia(nome, planeta);
        if (nova != null) {
            consola.escreverSucesso("Colónia criada com ID " + nova.getId() + ".");
        } else {
            consola.escreverErro("Não foi possível criar a colónia.");
        }
        consola.pausar();
    }

    private void listarColonias() {
        consola.imprimirSubcabecalho("LISTA DE COLÓNIAS");
        List<Colonia> lista = sistema.listarColonias();
        if (lista.isEmpty()) {
            consola.escreverLinha("Não existem colónias registadas.");
        } else {
            for (Colonia c : lista) {
                consola.escreverLinha("  " + c.toString());
            }
        }
        consola.pausar();
    }

    private void consultarDetalhesColonia() {
        List<Colonia> lista = sistema.listarColonias();
        if (lista.isEmpty()) {
            consola.escreverErro("Não existem colónias registadas.");
            consola.pausar();
            return;
        }
        for (Colonia c : lista) {
            consola.escreverLinha("  " + c.toString());
        }
        int idColonia = consola.lerInteiro("ID da Colónia a consultar: ");
        Colonia colonia = sistema.obterColonia(idColonia);
        if (colonia == null) {
            consola.escreverErro("Colónia não encontrada.");
            consola.pausar();
            return;
        }

        consola.imprimirSubcabecalho("DETALHES DA COLÓNIA: " + colonia.getNome() + " (" + colonia.getPlaneta() + ")");
        consola.escreverLinha("ID da Colónia            : " + colonia.getId());
        consola.escreverLinha("Planeta                  : " + colonia.getPlaneta());
        consola.escreverLinha("Total de Habitantes      : " + colonia.getTotalHabitantes());
        consola.escreverLinha("Nº de Missões Concluídas : " + colonia.getNumeroMissoesConcluidas());
        consola.imprimirSeparador();

        List<Habitante> habitantes = colonia.getHabitantes();
        consola.escreverLinha("Habitantes (" + habitantes.size() + "):");
        for (Habitante h : habitantes) {
            consola.escreverLinha("  - " + h.toString());
        }
        consola.imprimirSeparador();

        List<Missao> missoes = sistema.listarMissoesPorColonia(idColonia);
        consola.escreverLinha("Missões (" + missoes.size() + "):");
        for (Missao m : missoes) {
            consola.escreverLinha("  - " + m.toString());
        }
        consola.pausar();
    }

    private void editarColonia() {
        List<Colonia> lista = sistema.listarColonias();
        if (lista.isEmpty()) {
            consola.escreverErro("Não existem colónias registadas.");
            consola.pausar();
            return;
        }
        for (Colonia c : lista) {
            consola.escreverLinha("  " + c.toString());
        }
        int idColonia = consola.lerInteiro("ID da Colónia a editar: ");
        Colonia colonia = sistema.obterColonia(idColonia);
        if (colonia == null) {
            consola.escreverErro("Colónia não encontrada.");
            consola.pausar();
            return;
        }

        boolean nomeAlterado = false;
        boolean nomeRecusado = false;
        boolean planetaAlterado = false;

        String novoNome = consola.lerStringOpcional("Novo Nome [" + colonia.getNome() + "]: ");
        if (!novoNome.isEmpty()) {
            if (!novoNome.equalsIgnoreCase(colonia.getNome()) && sistema.existeColoniaComNome(novoNome)) {
                consola.escreverErro("Já existe outra colónia com esse nome. Nome recusado.");
                nomeRecusado = true;
            } else if (!novoNome.equals(colonia.getNome())) {
                colonia.setNome(novoNome);
                nomeAlterado = true;
            }
        }

        String novoPlaneta = consola.lerStringOpcional("Novo Planeta [" + colonia.getPlaneta() + "]: ");
        if (!novoPlaneta.isEmpty() && !novoPlaneta.equals(colonia.getPlaneta())) {
            colonia.setPlaneta(novoPlaneta);
            planetaAlterado = true;
        }

        if (nomeRecusado && planetaAlterado) {
            consola.escreverSucesso("Planeta atualizado. O nome foi recusado por já estar em uso.");
        } else if (nomeAlterado && planetaAlterado) {
            consola.escreverSucesso("Nome e planeta da colónia atualizados.");
        } else if (nomeAlterado) {
            consola.escreverSucesso("Nome da colónia atualizado.");
        } else if (planetaAlterado) {
            consola.escreverSucesso("Planeta da colónia atualizado.");
        } else if (nomeRecusado) {
            consola.escreverLinha("Os dados da colónia mantiveram-se inalterados.");
        } else {
            consola.escreverLinha("Nenhuma alteração efetuada. Os dados mantiveram-se.");
        }
        consola.pausar();
    }

    private void removerColonia() {
        List<Colonia> lista = sistema.listarColonias();
        if (lista.isEmpty()) {
            consola.escreverErro("Não existem colónias registadas.");
            consola.pausar();
            return;
        }
        for (Colonia c : lista) {
            consola.escreverLinha("  " + c.toString());
        }
        int idColonia = consola.lerInteiro("ID da Colónia a remover (0 para cancelar): ");
        if (idColonia == 0) {
            return;
        }
        if (sistema.removerColonia(idColonia)) {
            consola.escreverSucesso("Colónia removida com sucesso.");
        } else {
            consola.escreverErro("Não é possível remover (colónia inexistente ou com habitantes/missões associados).");
        }
        consola.pausar();
    }

    private void consultarEstatisticas() {
        sistema.sincronizarContadoresMissoes();
        consola.imprimirSubcabecalho("ESTATÍSTICAS DO SISTEMA");
        consola.escreverLinha("HABITANTES:");
        for (Habitante h : sistema.listarHabitantes()) {
            consola.escreverLinha(String.format("  - %s | Missões Realizadas: %d | Descobertas: %d",
                    h.getNome(), h.getNumeroMissoesRealizadas(), h.getNumeroDescobertas()));
        }
        consola.imprimirSeparador();
        consola.escreverLinha("COLÓNIAS:");
        for (Colonia c : sistema.listarColonias()) {
            consola.escreverLinha(String.format("  - %s | Missões Concluídas: %d",
                    c.getNome(), c.getNumeroMissoesConcluidas()));
        }
        consola.imprimirSeparador();
        consola.escreverLinha("GESTORES DE COLÓNIA:");
        for (GestorColonia g : sistema.listarGestores()) {
            consola.escreverLinha(String.format("  - %s | Missões Supervisionadas: %d",
                    g.getNome(), g.getNumeroMissoesSupervisionadas()));
        }
        consola.imprimirSeparador();
        consola.escreverLinha("Total de Descobertas registadas: " + sistema.listarDescobertas().size());
        consola.pausar();
    }

    private void monitorizarMissoes() {
        consola.imprimirSubcabecalho("PROGRESSO DAS MISSÕES DO SISTEMA");
        int planeadas = sistema.contarMissoesPorEstado(EstadoMissao.PLANEADA);
        int emCurso = sistema.contarMissoesPorEstado(EstadoMissao.EM_CURSO);
        int concluidas = sistema.contarMissoesPorEstado(EstadoMissao.CONCLUIDA);

        consola.escreverLinha(String.format("Resumo: Planeadas = %d | Em curso = %d | Concluídas = %d",
                planeadas, emCurso, concluidas));
        consola.imprimirSeparador();

        List<Missao> missoes = sistema.listarMissoes();
        if (missoes.isEmpty()) {
            consola.escreverLinha("Não existem missões registadas.");
        } else {
            for (Missao m : missoes) {
                consola.escreverLinha("  " + m.toString());
            }
        }
        consola.pausar();
    }

    private void consultarContasRegistadas() {
        consola.imprimirSubcabecalho("CONTAS REGISTADAS NO SISTEMA");
        consola.escreverLinha("ADMINISTRADORES:");
        for (Administrador a : sistema.listarAdministradores()) {
            consola.escreverLinha(String.format("  - ID: %d | Email: %-28s | Nome: %s",
                    a.getId(), a.getEmail(), a.getNome()));
        }

        consola.imprimirSeparador();
        consola.escreverLinha("GESTORES DE COLÓNIA:");
        for (GestorColonia g : sistema.listarGestores()) {
            consola.escreverLinha(String.format("  - ID: %d | Email: %-28s | Nome: %s",
                    g.getId(), g.getEmail(), g.getNome()));
        }

        consola.imprimirSeparador();
        consola.escreverLinha("HABITANTES:");
        for (Habitante h : sistema.listarHabitantes()) {
            consola.escreverLinha(String.format("  - ID: %d | Email: %-28s | %-10s | Nome: %s",
                    h.getId(), h.getEmail(), h.getProfissao(), h.getNome()));
        }
        consola.pausar();
    }
}
